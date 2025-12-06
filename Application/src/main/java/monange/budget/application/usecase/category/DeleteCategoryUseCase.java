package monange.budget.application.usecase.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.exception.category.CategoryHasTransactionsException;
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
public class DeleteCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional
    public void execute(UUID categoryId, UUID userId) {
        log.info("Deleting category {} by user {}", categoryId, userId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        // Validate user can edit in this group
        groupPermissionService.validateCanEdit(category.getGroupId(), userId);

        // Check if category has transactions
        if (categoryRepository.hasTransactions(categoryId)) {
            throw new CategoryHasTransactionsException(categoryId);
        }

        categoryRepository.deleteById(categoryId);
        log.info("Category {} deleted successfully", categoryId);
    }
}