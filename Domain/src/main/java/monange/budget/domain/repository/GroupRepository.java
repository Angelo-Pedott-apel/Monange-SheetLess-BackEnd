package monange.budget.domain.repository;

import monange.budget.domain.model.Group;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Group entity
 */
public interface GroupRepository {

    Group save(Group group);

    Optional<Group> findById(UUID id);

    List<Group> findByOwnerUserId(UUID ownerId);

    void deleteById(UUID id);

}
