package monange.budget.api.rest;

import lombok.RequiredArgsConstructor;
import monange.budget.application.usecase.imports.*;
import monange.budget.domain.model.ImportPreview;
import monange.budget.api.dto.imports.ImportPreviewResponse;
import monange.budget.api.dto.imports.ImportRowResponse;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/import")
@RequiredArgsConstructor
public class EntitiesImportController {

    private final CategoryPreviewCsvUseCase categoryPreviewCsvUseCase;
    private final CategoryCommitCsvUseCase categoryCommitCsvUseCase;
    private final PaymentMethodPreviewCsvUseCase paymentMethodPreviewCsvUseCase;
    private final PaymentMethodCommitCsvUseCase paymentMethodCommitCsvUseCase;
    private final GroupPermissionService groupPermissionService;

    // Categories preview
    @PostMapping(value = "/categories/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportPreviewResponse> previewCategories(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateMembership(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();
        ImportPreview preview = categoryPreviewCsvUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name());

        return ResponseEntity.ok(mapPreview(preview));
    }

    // Categories commit
    @PostMapping(value = "/categories/commit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportPreviewResponse> commitCategories(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            @RequestParam(name = "allOrNothing", required = false, defaultValue = "false") boolean allOrNothing,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateCanEdit(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();
        ImportPreview result = categoryCommitCsvUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name(), allOrNothing);

        return ResponseEntity.ok(mapPreview(result));
    }

    // Payment methods preview
    @PostMapping(value = "/payment-methods/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportPreviewResponse> previewPaymentMethods(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateMembership(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();
        ImportPreview preview = paymentMethodPreviewCsvUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name());

        return ResponseEntity.ok(mapPreview(preview));
    }

    // Payment methods commit
    @PostMapping(value = "/payment-methods/commit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportPreviewResponse> commitPaymentMethods(
            @RequestPart("file") MultipartFile file,
            @RequestParam("groupId") UUID groupId,
            @RequestParam(name = "allOrNothing", required = false, defaultValue = "false") boolean allOrNothing,
            Authentication authentication
    ) throws Exception {
        UUID userId = extractUserId(authentication);
        groupPermissionService.validateCanEdit(groupId, userId);

        byte[] bytes = file.getBytes();
        String filename = file.getOriginalFilename();
        ImportPreview result = paymentMethodCommitCsvUseCase.execute(bytes, filename, groupId, userId, StandardCharsets.UTF_8.name(), allOrNothing);

        return ResponseEntity.ok(mapPreview(result));
    }

    private UUID extractUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserPrincipal) {
            return ((CustomUserPrincipal) principal).getUserId();
        }
        throw new RuntimeException("Unable to extract user id from authentication");
    }

    private ImportPreviewResponse mapPreview(ImportPreview p) {
        return ImportPreviewResponse.builder()
                .previewId(p.getPreviewId())
                .groupId(p.getGroupId())
                .requestedBy(p.getRequestedBy())
                .filename(p.getFilename())
                .totalRows(p.getTotalRows())
                .validRows(p.getValidRows())
                .invalidRows(p.getInvalidRows())
                .duplicateRows(p.getDuplicateRows())
                .createdAt(p.getCreatedAt())
                .rows(p.getRows().stream().map(r ->
                        ImportRowResponse.builder()
                                .rowNumber(r.getRowNumber())
                                .rawLine(r.getRawLine())
                                .valid(r.isValid())
                                .duplicate(r.isDuplicate())
                                .errors(r.getErrors())
                                .parsed(r.getParsed())
                                .build()
                ).collect(Collectors.toList()))
                .build();
    }
}
