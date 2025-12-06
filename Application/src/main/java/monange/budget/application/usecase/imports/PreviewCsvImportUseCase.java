package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.*;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.infrastructure.imports.SimpleCsvParser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PreviewCsvImportUseCase {

    private final SimpleCsvParser csvParser;
    private final CategoryRepository categoryRepo;
    private final PaymentMethodRepository paymentRepo;
    private final TransactionRepository txRepo;

    public ImportPreview execute(byte[] fileContent,
                                 String filename,
                                 UUID groupId,
                                 UUID requestedBy,
                                 String charset) {

        // 1. Parse CSV into raw rows
        List<Map<String, String>> rawRows = safeParse(fileContent, charset);

        // 2. Convert raw rows into ParsedCsvRow domain objects
        List<ParsedCsvRow> parsed = parseRows(rawRows, groupId);

        // 3. Build the preview object (same as commit but without resolution/persist)
        return buildPreview(filename, groupId, requestedBy, parsed);
    }

    // -------------------------------------------------------
    // Safe CSV parsing
    // -------------------------------------------------------
    private List<Map<String, String>> safeParse(byte[] fileContent, String charset) {
        try {
            return csvParser.parse(fileContent, charset);
        } catch (Exception e) {
            throw new RuntimeException("CSV parse failed", e);
        }
    }

    // -------------------------------------------------------
    // STEP 1 — Parse rows (identical to CommitCsvImportUseCase)
    // -------------------------------------------------------
    private List<ParsedCsvRow> parseRows(List<Map<String, String>> rows, UUID groupId) {

        List<ParsedCsvRow> result = new ArrayList<>();
        int rowNo = 0;

        for (Map<String, String> r : rows) {
            rowNo++;

            String raw = r.toString();
            List<String> errors = new ArrayList<>();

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

            Integer installmentNumber = parseInstallmentField(
                    r.get("installment_number"), errors, "installment_number"
            );
            Integer installmentTotal = parseInstallmentField(
                    r.get("installment_total"), errors, "installment_total"
            );

            // Duplicate detection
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
                            .installmentNumber(installmentNumber)
                            .installmentTotal(installmentTotal)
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

    private <E extends Enum<E>> E tryParseEnum(String s, Class<E> cls, String field, List<String> errors) {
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
            String cleaned = value.replace(".0", "").trim();
            if (cleaned.isEmpty()) return null;
            return Integer.valueOf(cleaned);
        } catch (Exception e) {
            errors.add(fieldName + " must be a valid integer");
            return null;
        }
    }

    // -------------------------------------------------------
    // STEP 2 — Build Preview (same as commit)
    // -------------------------------------------------------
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

        List<ImportRowPreview> previews = parsedRows
                .stream()
                .map(this::mapToPreview)
                .toList();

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

    // -------------------------------------------------------
    // Row → Preview mapper (null-safe)
    // -------------------------------------------------------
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
