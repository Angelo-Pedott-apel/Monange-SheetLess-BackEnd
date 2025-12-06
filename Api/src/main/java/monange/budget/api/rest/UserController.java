package monange.budget.api.rest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monange.budget.api.dto.category.CategoryResponse;
import monange.budget.api.dto.user.UserResponse;
import monange.budget.application.usecase.user.GetUserByIdUseCase;
import monange.budget.domain.model.Category;
import monange.budget.domain.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final GetUserByIdUseCase getUserByIdUseCase;


    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getCategoryById(
            @PathVariable UUID id,
            Authentication authentication) {
        User user = getUserByIdUseCase.execute(id);

        return ResponseEntity.ok(mapToResponse(user));
    }



    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}