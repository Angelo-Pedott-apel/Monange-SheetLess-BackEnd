package monange.budget.domain.repository;

import monange.budget.domain.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Category entity
 */
public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(UUID id);

    List<Category> findByGroupId(UUID groupId);

    void deleteById(UUID id);

    boolean existsByGroupIdAndName(UUID groupId, String name);

    // TODO: Implement when Transaction entity is ready
    boolean hasTransactions(UUID categoryId);

    Optional<Category> findByNameIgnoreCaseAndGroupId(String name, UUID groupId);
}
