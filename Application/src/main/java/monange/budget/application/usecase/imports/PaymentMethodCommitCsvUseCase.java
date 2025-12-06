package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.model.PaymentMethodType;
import monange.budget.domain.model.ImportPreview;
import monange.budget.domain.model.ImportRowPreview;
import monange.budget.domain.repository.PaymentMethodRepository;
import monange.budget.infrastructure.imports.SimpleCsvParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentMethodCommitCsvUseCase {

    private final SimpleCsvParser csvParser;
    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional
    public ImportPreview execute(byte[] fileContent,
                                 String filename,
                                 UUID groupId,
                                 UUID requestedBy,
                                 String charset,
                                 boolean allOrNothing) {

        try {
            List<Map<String, String>> rows = csvParser.parse(fileContent, charset);
            List<ImportRowPreview> previewRows = new ArrayList<>();
            int rowNo = 0;
            int valid = 0, invalid = 0, duplicates = 0;
            Set<String> seenNames = new HashSet<>();

            for (Map<String, String> row : rows) {
                rowNo++;
                List<String> errors = new ArrayList<>();
                String name = row.getOrDefault("name", "").trim();
                String typeStr = row.getOrDefault("type", "").trim();
                String currency = row.getOrDefault("currency", "").trim();
                String closing = row.getOrDefault("closing_day", "").trim();
                String due = row.getOrDefault("due_day", "").trim();

                if (name.isBlank()) errors.add("name is required");
                if (typeStr.isBlank()) errors.add("type is required");
                if (currency.isBlank()) errors.add("currency is required");

                String key = name.toLowerCase(Locale.ROOT);
                boolean duplicateInCsv = false;
                if (seenNames.contains(key)) {
                    duplicateInCsv = true;
                    errors.add("duplicate name in CSV");
                } else {
                    seenNames.add(key);
                }

                PaymentMethodType type = null;
                try {
                    type = PaymentMethodType.valueOf(typeStr.toUpperCase(Locale.ROOT));
                } catch (Exception ex) {
                    errors.add("invalid payment method type: " + typeStr);
                }

                Integer closingDay = null;
                Integer dueDay = null;
                if (type == PaymentMethodType.CREDIT_CARD) {
                    try {
                        closingDay = closing.isBlank() ? null : (int) Double.parseDouble(closing);
                        dueDay = due.isBlank() ? null : (int) Double.parseDouble(due);
                        if (closingDay == null || closingDay < 1 || closingDay > 31)
                            errors.add("closing_day must be between 1 and 31 for credit cards");
                        if (dueDay == null || dueDay < 1 || dueDay > 31)
                            errors.add("due_day must be between 1 and 31 for credit cards");
                    } catch (NumberFormatException ex) {
                        errors.add("closing_day/due_day must be numbers");
                    }
                }

                if (!errors.isEmpty()) {
                    invalid++;
                    ImportRowPreview rp = ImportRowPreview.builder()
                            .rowNumber(rowNo)
                            .rawLine(row.toString())
                            .valid(false)
                            .duplicate(duplicateInCsv)
                            .errors(errors)
                            .parsed(Map.of("name", name, "type", typeStr, "currency", currency))
                            .build();
                    previewRows.add(rp);
                    if (allOrNothing) throw new RuntimeException("Validation error at row " + rowNo + ": " + errors);
                    continue;
                }

                // create or update
                final PaymentMethodType finalType = type;
                final String finalCurrency = currency;
                final Integer finalClosingDay = closingDay;
                final Integer finalDueDay = dueDay;

                PaymentMethod pm = paymentMethodRepository.findByNameIgnoreCaseAndGroupId(name, groupId)
                        .map(existing -> existing.toBuilder()
                                .type(finalType)
                                .currency(finalCurrency)
                                .closingDay(finalClosingDay)
                                .dueDay(finalDueDay)
                                .updatedAt(Instant.now())
                                .build())
                        .orElseGet(() -> PaymentMethod.builder()
                                .id(UUID.randomUUID())
                                .groupId(groupId)
                                .ownerUserId(requestedBy)
                                .type(finalType)
                                .name(name)
                                .currency(finalCurrency)
                                .closingDay(finalClosingDay)
                                .dueDay(finalDueDay)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build());

                paymentMethodRepository.save(pm);
                valid++;

                ImportRowPreview rp = ImportRowPreview.builder()
                        .rowNumber(rowNo)
                        .rawLine(row.toString())
                        .valid(true)
                        .duplicate(duplicateInCsv)
                        .errors(List.of())
                        .parsed(Map.of("name", name, "type", typeStr, "currency", currency))
                        .build();
                previewRows.add(rp);
                if (duplicateInCsv) duplicates++;
            }

            return ImportPreview.builder()
                    .previewId(UUID.randomUUID())
                    .groupId(groupId)
                    .requestedBy(requestedBy)
                    .filename(filename)
                    .totalRows(previewRows.size())
                    .validRows(valid)
                    .invalidRows(invalid)
                    .duplicateRows(duplicates)
                    .rows(previewRows)
                    .createdAt(Instant.now())
                    .build();

        } catch (RuntimeException ex) {
            log.error("Commit payment methods failed", ex);
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to commit payment methods CSV", ex);
            throw new RuntimeException("Failed to commit CSV", ex);
        }
    }
}
