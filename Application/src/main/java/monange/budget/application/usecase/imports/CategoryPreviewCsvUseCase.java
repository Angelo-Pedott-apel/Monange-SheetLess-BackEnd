package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.ImportPreview;
import monange.budget.domain.model.ImportRowPreview;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.infrastructure.imports.SimpleCsvParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryPreviewCsvUseCase {

    private final SimpleCsvParser csvParser;
    private final CategoryRepository categoryRepository;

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
                String description = row.getOrDefault("description", "").trim();

                if (name.isBlank()) errors.add("name is required");

                // duplicate inside CSV
                boolean duplicateInCsv = false;
                String key = name.toLowerCase(Locale.ROOT);
                if (seenNames.contains(key)) {
                    duplicateInCsv = true;
                    errors.add("duplicate name in CSV");
                } else {
                    seenNames.add(key);
                }

                // existing check (db)
                Optional.ofNullable(null);
                boolean existsInDb = false;
                if (errors.isEmpty()) {
                    existsInDb = categoryRepository.findByNameIgnoreCaseAndGroupId(name, groupId).isPresent();
                }

                if (!errors.isEmpty()) invalid++; else valid++;
                if (duplicateInCsv) duplicates++;

                ImportRowPreview rp = ImportRowPreview.builder()
                        .rowNumber(rowNo)
                        .rawLine(row.toString())
                        .valid(errors.isEmpty())
                        .duplicate(duplicateInCsv)
                        .errors(errors)
                        .parsed(Map.of("name", name, "description", description, "existsInDb", existsInDb))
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
            log.error("Failed to parse category CSV for preview", ex);
            throw new RuntimeException("Failed to parse CSV", ex);
        }
    }
}

