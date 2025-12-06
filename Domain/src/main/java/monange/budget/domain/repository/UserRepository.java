package monange.budget.domain.repository;

import monange.budget.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    void deleteById(UUID id);
}
