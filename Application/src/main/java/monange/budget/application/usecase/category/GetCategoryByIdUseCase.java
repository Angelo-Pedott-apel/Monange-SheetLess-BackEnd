package monange.budget.application.usecase.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.exception.category.CategoryNotFoundException;
import monange.budget.domain.model.Category;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetCategoryByIdUseCase {

    private final CategoryRepository categoryRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional(readOnly = true)
    public Category execute(UUID categoryId, UUID userId) {
        log.info("Fetching category {} by user {}", categoryId, userId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        // Validate user is member of the category's group
        groupPermissionService.validateMembership(category.getGroupId(), userId);

        return category;
    }
}