package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.*;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.infrastructure.imports.SimpleCsvParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class CommitCsvImportUseCase {

    private final SimpleCsvParser csvParser;
    private final CategoryRepository categoryRepo;
    private final PaymentMethodRepository paymentRepo;
    private final TransactionRepository txRepo;

    @Transactional
    public ImportPreview execute(byte[] fileContent,
                                 String filename,
                                 UUID groupId,
                                 UUID requestedBy,
                                 String charset,
                                 boolean allOrNothing) {

        List<Map<String, String>> rawRows = safeParse(fileContent, charset);

        // 1. Parse CSV rows into typed objects
        List<ParsedCsvRow> parsedRows = parseRows(rawRows, groupId);

        // 2. Resolve category + payment method IDs, creating them if needed
        List<ResolvedImportRow> resolvedRows = resolveRows(parsedRows, groupId, requestedBy, allOrNothing);

        // 3. Persist Transactions only for valid + non-duplicate rows
        int saved = persistTransactions(resolvedRows, groupId, requestedBy, allOrNothing);

        // 4. Build Preview response
        ImportPreview preview = buildPreview(filename, groupId, requestedBy, parsedRows);

        log.info("CSV import committed: {} rows saved", saved);
        return preview;
    }

    private List<Map<String, String>> safeParse(byte[] fileContent, String charset) {
        try {
            return csvParser.parse(fileContent, charset);
        } catch (Exception e) {
            throw new RuntimeException("CSV parse failed", e);
        }
    }

    // -----------------------------------------
    // STEP 1 — PARSE rows
    // -----------------------------------------
    private List<ParsedCsvRow> parseRows(List<Map<String, String>> rows, UUID groupId) {

        List<ParsedCsvRow> result = new ArrayList<>();
        int rowNo = 0;

        for (Map<String, String> r : rows) {
            rowNo++;

            String raw = r.toString();
            List<String> errors = new ArrayList<>();

            // ----- parse fields -----
            String dateStr = r.getOrDefault("date", "");
            String amountStr = r.getOrDefault("amount", "");
            String categoryName = r.getOrDefault("category", "");
            String paymentMethodName = r.getOrDefault("payment_method", "");
            String description = r.getOrDefault("description", "");
            String currency = r.getOrDefault("currency", "USD");
            String typeStr = r.getOrDefault("type", "EXPENSE").toUpperCase();
            String statusStr = r.getOrDefault("status", "REALIZED").toUpperCase();

            LocalDate date = tryParseDate(dateStr, errors);
            BigDecimal amount = tryParseAmount(amountStr, errors);
            TransactionType type = tryParseEnum(typeStr, TransactionType.class, "type", errors);
            TransactionStatus status = tryParseEnum(statusStr, TransactionStatus.class, "status", errors);

            if (categoryName.isBlank()) errors.add("category is required");
            if (paymentMethodName.isBlank()) errors.add("payment_method is required");

            // Parse installment fields - now handles null/empty values properly
            Integer installmentNumber = parseInstallmentField(
                    r.get("installment_number"),
                    errors,
                    "installment_number"
            );
            Integer installmentTotal = parseInstallmentField(
                    r.get("installment_total"),
                    errors,
                    "installment_total"
            );

            // duplicates
            boolean duplicate = false;
            if (errors.isEmpty()) {
                duplicate = txRepo.existsByDateAmountCategoryDescription(
                        groupId, date, amount, null, description
                );
            }

            result.add(
                    ParsedCsvRow.builder()
                            .rowNumber(rowNo)
                            .rawLine(raw)
                            .date(date)
                            .amount(amount)
                            .currency(currency)
                            .description(description)
                            .categoryName(categoryName)
                            .paymentMethodName(paymentMethodName)
                            .type(type)
                            .status(status)
                            .installmentNumber(installmentNumber)  // Can be null now
                            .installmentTotal(installmentTotal)    // Can be null now
                            .errors(errors)
                            .duplicate(duplicate)
                            .build()
            );
        }
        return result;
    }

    private LocalDate tryParseDate(String s, List<String> errors) {
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            errors.add("invalid date format: " + s);
            return null;
        }
    }

    private BigDecimal tryParseAmount(String s, List<String> errors) {
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            errors.add("invalid amount: " + s);
            return null;
        }
    }

    private <E extends Enum<E>> E tryParseEnum(
            String s, Class<E> cls, String field, List<String> errors
    ) {
        try {
            return Enum.valueOf(cls, s);
        } catch (Exception e) {
            errors.add("invalid " + field + ": " + s);
            return null;
        }
    }

    private Integer parseInstallmentField(String value, List<String> errors, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            // Remove .0 suffix if present (from Excel/CSV double format)
            String cleaned = value.replace(".0", "").trim();

            if (cleaned.isEmpty()) {
                return null;
            }

            return Integer.valueOf(cleaned);
        } catch (NumberFormatException e) {
            errors.add(fieldName + " must be a valid integer");
            return null;
        }
    }

    private Integer parseInt(String v) {
        try {
            return v == null || v.isBlank() ? null : Integer.valueOf(v);
        } catch (Exception e) {
            return null;
        }
    }

    // -----------------------------------------
    // STEP 2 — Resolve category/payment IDs
    // -----------------------------------------
    private List<ResolvedImportRow> resolveRows(
            List<ParsedCsvRow> parsed,
            UUID groupId,
            UUID requestedBy,
            boolean allOrNothing
    ) {
        List<ResolvedImportRow> out = new ArrayList<>();

        for (ParsedCsvRow row : parsed) {
            System.out.println(row.getInstallmentTotal());
            System.out.println("tree");
            if (!row.isValid() || row.isDuplicate()) {
                out.add(ResolvedImportRow.builder()
                        .parsed(row)
                        .categoryId(null)
                        .paymentMethodId(null)
                        .build());
                continue;
            }

            UUID catId = resolveCategory(row, groupId, allOrNothing);
            UUID pmId = resolvePaymentMethod(row, groupId, requestedBy, allOrNothing);

            out.add(
                    ResolvedImportRow.builder()
                            .parsed(row)
                            .categoryId(catId)
                            .paymentMethodId(pmId)
                            .build()
            );
        }
        return out;
    }

    private UUID resolveCategory(ParsedCsvRow row, UUID groupId, boolean allOrNothing) {

        return categoryRepo.findByNameIgnoreCaseAndGroupId(row.getCategoryName(), groupId)
                .map(Category::getId)
                .orElseGet(() -> {
                    try {
                        Category c = Category.builder()
                                .id(UUID.randomUUID())
                                .groupId(groupId)
                                .name(row.getCategoryName())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();
                        return categoryRepo.save(c).getId();
                    } catch (Exception ex) {
                        if (allOrNothing)
                            throw new RuntimeException("Failed to create category: " + row.getCategoryName(), ex);
                        return null;
                    }
                });
    }

    private UUID resolvePaymentMethod(
            ParsedCsvRow row, UUID groupId, UUID requestedBy, boolean allOrNothing) {

        return paymentRepo.findByNameIgnoreCaseAndGroupId(row.getPaymentMethodName(), groupId)
                .map(PaymentMethod::getId)
                .orElseGet(() -> {
                    try {
                        PaymentMethod pm = PaymentMethod.builder()
                                .id(UUID.randomUUID())
                                .groupId(groupId)
                                .ownerUserId(requestedBy)
                                .type(PaymentMethodType.CASH)
                                .name(row.getPaymentMethodName())
                                .currency(row.getCurrency())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();
                        return paymentRepo.save(pm).getId();
                    } catch (Exception ex) {
                        if (allOrNothing)
                            throw new RuntimeException("Failed to create payment method: " + row.getPaymentMethodName(), ex);
                        return null;
                    }
                });
    }

    // -----------------------------------------
    // STEP 3 — Persist transactions
    // -----------------------------------------
    private int persistTransactions(
            List<ResolvedImportRow> rows,
            UUID groupId,
            UUID requestedBy,
            boolean allOrNothing
    ) {
        int count = 0;

        for (ResolvedImportRow r : rows) {
            ParsedCsvRow row = r.getParsed();

            if (!row.isValid() || row.isDuplicate()) continue;
            if (r.getCategoryId() == null || r.getPaymentMethodId() == null) continue;

            Transaction t = Transaction.builder()
                    .id(UUID.randomUUID())
                    .groupId(groupId)
                    .paymentMethodId(r.getPaymentMethodId())
                    .createdBy(requestedBy)
                    .categoryId(r.getCategoryId())
                    .amount(row.getAmount())
                    .currency(row.getCurrency())
                    .date(row.getDate())
                    .type(row.getType())
                    .status(row.getStatus())
                    .description(row.getDescription())
                    .installmentNumber(row.getInstallmentNumber())
                    .installmentTotal(row.getInstallmentTotal())
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            log.info("Saving transaction with installments: number={}, total={}",
                    row.getInstallmentNumber(), row.getInstallmentTotal());

            try {
                txRepo.save(t);
                count++;
            } catch (Exception ex) {
                if (allOrNothing)
                    throw new RuntimeException(
                            "Failed to persist transaction row " + row.getRowNumber(), ex
                    );
            }
        }

        return count;
    }

    // -----------------------------------------
    // STEP 4 — Build preview response
    // -----------------------------------------
    private ImportPreview buildPreview(
            String filename,
            UUID groupId,
            UUID requestedBy,
            List<ParsedCsvRow> parsedRows
    ) {
        int total = parsedRows.size();
        int invalid = (int) parsedRows.stream().filter(r -> !r.isValid()).count();
        int duplicate = (int) parsedRows.stream().filter(ParsedCsvRow::isDuplicate).count();
        int valid = total - invalid - duplicate;

        List<ImportRowPreview> previews =
                parsedRows.stream().map(this::mapToPreview).collect(Collectors.toList());

        return ImportPreview.builder()
                .previewId(UUID.randomUUID())
                .groupId(groupId)
                .requestedBy(requestedBy)
                .filename(filename)
                .totalRows(total)
                .validRows(valid)
                .invalidRows(invalid)
                .duplicateRows(duplicate)
                .rows(previews)
                .createdAt(Instant.now())
                .build();
    }

    private ImportRowPreview mapToPreview(ParsedCsvRow r) {

        Map<String, Object> parsed = new HashMap<>();
        parsed.put("date", r.getDate());
        parsed.put("amount", r.getAmount());
        parsed.put("currency", r.getCurrency());
        parsed.put("category", r.getCategoryName());
        parsed.put("payment_method", r.getPaymentMethodName());
        parsed.put("description", r.getDescription());
        parsed.put("type", r.getType());
        parsed.put("status", r.getStatus());
        parsed.put("installment_number", r.getInstallmentNumber());
        parsed.put("installment_total", r.getInstallmentTotal());

        return ImportRowPreview.builder()
                .rowNumber(r.getRowNumber())
                .rawLine(r.getRawLine())
                .valid(r.isValid())
                .duplicate(r.isDuplicate())
                .errors(r.getErrors())
                .parsed(parsed)
                .build();
    }
}
