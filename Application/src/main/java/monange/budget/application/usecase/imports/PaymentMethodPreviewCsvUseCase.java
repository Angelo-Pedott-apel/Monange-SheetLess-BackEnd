package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class PaymentMethodPreviewCsvUseCase {

    private final SimpleCsvParser csvParser;
    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional(readOnly = true)
    public ImportPreview execute(byte[] fileContent,
                                 String filename,
                                 UUID groupId,
                                 UUID requestedBy,
                                 String charset) {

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
                String type = row.getOrDefault("type", "").trim();
                String currency = row.getOrDefault("currency", "").trim();
                String closing = row.getOrDefault("closing_day", "").trim();
                String due = row.getOrDefault("due_day", "").trim();

                if (name.isBlank()) errors.add("name is required");
                if (type.isBlank()) errors.add("type is required");
                if (currency.isBlank()) errors.add("currency is required");

                // duplicate in CSV
                boolean duplicateInCsv = false;
                String key = name.toLowerCase(Locale.ROOT);
                if (seenNames.contains(key)) {
                    duplicateInCsv = true;
                    errors.add("duplicate name in CSV");
                } else {
                    seenNames.add(key);
                }

                // if type is credit_card validate closing/due (only attempt numeric if present)
                if (type.equalsIgnoreCase("CREDIT_CARD") || type.equalsIgnoreCase("credit_card")) {
                    try {
                        int c = closing.isBlank() ? 0 : (int) Double.parseDouble(closing);
                        int d = due.isBlank() ? 0 : (int) Double.parseDouble(due);
                        if (c < 1 || c > 31) errors.add("closing_day must be between 1 and 31 for credit cards");
                        if (d < 1 || d > 31) errors.add("due_day must be between 1 and 31 for credit cards");
                    } catch (NumberFormatException ex) {
                        errors.add("closing_day/due_day must be numbers");
                    }
                }

                boolean existsInDb = false;
                if (errors.isEmpty()) {
                    existsInDb = paymentMethodRepository.findByNameIgnoreCaseAndGroupId(name, groupId).isPresent();
                }

                if (!errors.isEmpty()) invalid++; else valid++;
                if (duplicateInCsv) duplicates++;

                ImportRowPreview rp = ImportRowPreview.builder()
                        .rowNumber(rowNo)
                        .rawLine(row.toString())
                        .valid(errors.isEmpty())
                        .duplicate(duplicateInCsv)
                        .errors(errors)
                        .parsed(Map.of("name", name, "type", type, "currency", currency, "closing_day", closing, "due_day", due, "existsInDb", existsInDb))
                        .build();

                previewRows.add(rp);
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

        } catch (Exception ex) {
            log.error("Failed to parse payment methods CSV for preview", ex);
            throw new RuntimeException("Failed to parse CSV", ex);
        }
    }
}

