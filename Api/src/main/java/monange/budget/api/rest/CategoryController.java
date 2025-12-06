package monange.budget.api.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.api.dto.category.CreateCategoryRequest;
import monange.budget.api.dto.category.UpdateCategoryRequest;
import monange.budget.api.dto.category.CategoryResponse;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import monange.budget.application.usecase.category.*;
import monange.budget.domain.model.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CreateCategoryUseCase createCategoryUseCase;
    private final GetCategoryByIdUseCase getCategoryByIdUseCase;
    private final ListCategoriesByGroupUseCase listCategoriesByGroupUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;

    /**
     * POST /api/v1/categories
     * Create a new category
     */
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CreateCategoryRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);
        log.info("POST /api/v1/categories - User: {}", userId);

        Category category = createCategoryUseCase.execute(
                request.getGroupId(),
                request.getName(),
                request.getDescription(),
                userId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(category));
    }

    /**
     * GET /api/v1/categories/{id}
     * Get category by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);
        log.info("GET /api/v1/categories/{} - User: {}", id, userId);

        Category category = getCategoryByIdUseCase.execute(id, userId);

        return ResponseEntity.ok(mapToResponse(category));
    }

    /**
     * GET /api/v1/categories?groupId={groupId}
     * List all categories for a group
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategoriesByGroup(
            @RequestParam UUID groupId,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);
        log.info("GET /api/v1/categories?groupId={} - User: {}", groupId, userId);

        List<Category> categories = listCategoriesByGroupUseCase.execute(groupId, userId);

        List<CategoryResponse> response = categories.stream()
                .map(this::mapToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/v1/categories/{id}
     * Update category
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);
        log.info("PUT /api/v1/categories/{} - User: {}", id, userId);

        Category category = updateCategoryUseCase.execute(
                id,
                request.getName(),
                request.getDescription(),
                userId
        );

        return ResponseEntity.ok(mapToResponse(category));
    }

    /**
     * DELETE /api/v1/categories/{id}
     * Delete category
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);
        log.info("DELETE /api/v1/categories/{} - User: {}", id, userId);

        deleteCategoryUseCase.execute(id, userId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Extract user ID from authentication
     */
    private UUID extractUserId(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        return principal.getUserId();
    }

    /**
     * Map Category domain model to CategoryResponse DTO
     */
    private CategoryResponse mapToResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .groupId(category.getGroupId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}