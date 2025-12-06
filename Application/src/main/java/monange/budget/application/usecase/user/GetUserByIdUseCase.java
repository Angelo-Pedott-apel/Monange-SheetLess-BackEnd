package monange.budget.application.usecase.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.domain.model.User;
import monange.budget.domain.repository.UserRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetUserByIdUseCase {

    private final UserRepository userRepository;
    private final GroupPermissionService groupPermissionService;

    @Transactional(readOnly = true)
    public User execute(UUID userId) {
        log.info("Fetching user {}", userId);

        User userf = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("userId"));
        return userf;
    }
}