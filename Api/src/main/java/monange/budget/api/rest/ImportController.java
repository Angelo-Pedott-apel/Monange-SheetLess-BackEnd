package monange.budget.api.rest;

import lombok.RequiredArgsConstructor;
import monange.budget.application.usecase.imports.CommitCsvImportUseCase;
import monange.budget.application.usecase.imports.PreviewCsvImportUseCase;
import monange.budget.domain.model.ImportPreview;
import monange.budget.api.dto.imports.CsvImportPreviewResponse;
import monange.budget.api.dto.imports.CsvImportRowResponse;
import monange.budget.domain.model.ImportRowPreview;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/import")
@RequiredArgsConstructor
public class ImportController {

    private final PreviewCsvImportUseCase previewCsvImportUseCase;
    private final CommitCsvImportUseCase commitCsvImportUseCase;
    private final GroupPermissionService groupPermissionService;

    @PostMapping(value = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportPreviewResponse> previewCsv(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateMembership(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();

        ImportPreview preview = previewCsvImportUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name());

        CsvImportPreviewResponse resp = mapPreview(preview);
        return ResponseEntity.ok(resp);
    }

    @PostMapping(value = "/csv/commit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportPreviewResponse> commitCsv(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            @RequestParam(name = "allOrNothing", required = false, defaultValue = "false") boolean allOrNothing,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateCanEdit(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();

        ImportPreview result = commitCsvImportUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name(), allOrNothing);

        return ResponseEntity.ok(mapPreview(result));
    }

    private UUID extractUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserPrincipal) {
            return ((CustomUserPrincipal) principal).getUserId();
        }
        throw new RuntimeException("Unable to extract user id from authentication");
    }

    private CsvImportPreviewResponse mapPreview(ImportPreview p) {
        return CsvImportPreviewResponse.builder()
                .previewId(p.getPreviewId())
                .groupId(p.getGroupId())
                .requestedBy(p.getRequestedBy())
                .filename(p.getFilename())
                .totalRows(p.getTotalRows())
                .validRows(p.getValidRows())
                .invalidRows(p.getInvalidRows())
                .duplicateRows(p.getDuplicateRows())
                .createdAt(p.getCreatedAt())
                .rows(
                        p.getRows().stream().map(this::mapRow).toList()
                )
                .build();
    }

    private CsvImportRowResponse mapRow(ImportRowPreview r) {
        Map<String, Object> p = r.getParsed(); // parsed values

        return CsvImportRowResponse.builder()
                .rowNumber(r.getRowNumber())
                .rawLine(r.getRawLine())

                // extracted fields from parsed map
                .categoryName((String) p.get("category"))
                .paymentMethodName((String) p.get("payment_method"))
                .date((LocalDate) p.get("date"))
                .amount((BigDecimal) p.get("amount"))
                .currency((String) p.get("currency"))
                .description((String) p.get("description"))

                // flags
                .valid(r.isValid())
                .duplicate(r.isDuplicate())
                .errors(r.getErrors())

                .build();
    }
}

