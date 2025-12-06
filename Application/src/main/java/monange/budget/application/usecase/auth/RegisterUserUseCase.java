package monange.budget.application.usecase.auth;

import monange.budget.domain.model.User;
import monange.budget.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for user registration
 */
@Service
@RequiredArgsConstructor
public class RegisterUserUseCase {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User execute(String name, String email, String password) {

        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        // Create user
        User user = User.builder()
                .id(UUID.randomUUID())
                .name(name)
                .email(email.toLowerCase())
                .passwordHash(passwordEncoder.encode(password))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Validate
        user.validate();

        // Save
        return userRepository.save(user);
    }
}