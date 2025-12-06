package monange.budget.application.usecase.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.exception.category.CategoryNotFoundException;
import monange.budget.domain.exception.category.DuplicateCategoryNameException;
import monange.budget.domain.model.Category;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional
    public Category execute(UUID categoryId, String name, String description, UUID userId) {
        log.info("Updating category {} by user {}", categoryId, userId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        // Validate user can edit in this group
        groupPermissionService.validateCanEdit(category.getGroupId(), userId);

        // Check for duplicate name if name is being changed
        if (!category.getName().equals(name.trim())) {
            if (categoryRepository.existsByGroupIdAndName(category.getGroupId(), name)) {
                throw new DuplicateCategoryNameException(name, category.getGroupId());
            }
        }

        // Update category
        Category updatedCategory = Category.builder()
                .id(category.getId())
                .groupId(category.getGroupId())
                .name(name.trim())
                .description(description != null ? description.trim() : null)
                .createdAt(category.getCreatedAt())
                .build();

        updatedCategory.validate();

        Category savedCategory = categoryRepository.save(updatedCategory);
        log.info("Category {} updated successfully", categoryId);

        return savedCategory;
    }
}