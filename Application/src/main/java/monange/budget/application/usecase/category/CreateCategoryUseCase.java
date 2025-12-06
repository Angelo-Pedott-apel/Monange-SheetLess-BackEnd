package monange.budget.application.usecase.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.exception.category.DuplicateCategoryNameException;
import monange.budget.domain.model.Category;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional
    public Category execute(UUID groupId, String name, String description, UUID userId) {
        log.info("Creating category '{}' in group {} by user {}", name, groupId, userId);

        // Validate user can edit in this group
        groupPermissionService.validateCanEdit(groupId, userId);

        // Check for duplicate category name in the group
        if (categoryRepository.existsByGroupIdAndName(groupId, name)) {
            throw new DuplicateCategoryNameException(name, groupId);
        }

        // Create category
        Category category = Category.builder()
                .id(UUID.randomUUID())
                .groupId(groupId)
                .name(name.trim())
                .description(description != null ? description.trim() : null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        category.validate();

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created with id: {}", savedCategory.getId());

        return savedCategory;
    }
}