package monange.budget.infrastructure.persistence.jpa;
import monange.budget.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaCategoryRepository extends JpaRepository<CategoryEntity, UUID> {

    List<CategoryEntity> findByGroupId(UUID groupId);

    boolean existsByGroupIdAndName(UUID groupId, String name);

    Optional<CategoryEntity> findByNameIgnoreCaseAndGroupId(String name, UUID groupId);
}
