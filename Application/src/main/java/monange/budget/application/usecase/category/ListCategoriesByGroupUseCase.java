package monange.budget.application.usecase.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.Category;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListCategoriesByGroupUseCase {

    private final CategoryRepository categoryRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional(readOnly = true)
    public List<Category> execute(UUID groupId, UUID userId) {
        log.info("Fetching categories for group {} by user {}", groupId, userId);

        // Validate user is member of the group
        groupPermissionService.validateMembership(groupId, userId);

        return categoryRepository.findByGroupId(groupId);
    }
}