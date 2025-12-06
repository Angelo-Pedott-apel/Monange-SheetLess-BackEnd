package monange.budget.application.usecase.imports;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.Category;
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
public class CategoryCommitCsvUseCase {

    private final SimpleCsvParser csvParser;
    private final CategoryRepository categoryRepository;

    /**
     * Commits categories from the CSV. Updates existing records by name or creates new ones.
     *
     * @param fileContent bytes
     * @param filename original filename
     * @param groupId
     * @param requestedBy
     * @param charset
     * @param allOrNothing if true, abort on first validation error
     * @return ImportPreview summary
     */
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
                String description = row.getOrDefault("description", "").trim();

                if (name.isBlank()) errors.add("name is required");

                String key = name.toLowerCase(Locale.ROOT);
                boolean duplicateInCsv = false;
                if (seenNames.contains(key)) {
                    duplicateInCsv = true;
                    errors.add("duplicate name in CSV");
                } else {
                    seenNames.add(key);
                }

                if (!errors.isEmpty()) {
                    invalid++;
                    ImportRowPreview rp = ImportRowPreview.builder()
                            .rowNumber(rowNo)
                            .rawLine(row.toString())
                            .valid(false)
                            .duplicate(duplicateInCsv)
                            .errors(errors)
                            .parsed(Map.of("name", name, "description", description))
                            .build();
                    previewRows.add(rp);
                    if (allOrNothing) throw new RuntimeException("Validation error at row " + rowNo + ": " + errors);
                    continue;
                }

                // create or update
                Category category = categoryRepository.findByNameIgnoreCaseAndGroupId(name, groupId)
                        .map(existing -> existing.toBuilder()
                                .description(description)
                                .updatedAt(Instant.now())
                                .build())
                        .orElseGet(() -> Category.builder()
                                .id(UUID.randomUUID())
                                .groupId(groupId)
                                .name(name)
                                .description(description)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build());

                categoryRepository.save(category);
                valid++;

                ImportRowPreview rp = ImportRowPreview.builder()
                        .rowNumber(rowNo)
                        .rawLine(row.toString())
                        .valid(true)
                        .duplicate(duplicateInCsv)
                        .errors(List.of())
                        .parsed(Map.of("name", name, "description", description))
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
            log.error("Commit categories failed", ex);
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to commit category CSV", ex);
            throw new RuntimeException("Failed to commit CSV", ex);
        }
    }
}
