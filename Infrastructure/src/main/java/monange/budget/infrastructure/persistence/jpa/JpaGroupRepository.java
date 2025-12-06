package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JpaGroupRepository extends JpaRepository<GroupEntity, UUID> {

    List<GroupEntity> findByOwnerUserId(UUID ownerId);

}
