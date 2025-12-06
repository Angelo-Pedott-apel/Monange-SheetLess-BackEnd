package monange.budget.api.dto.user;

import monange.budget.api.dto.user.UserResponse;
import monange.budget.domain.model.User;
import org.springframework.stereotype.Component;

/**
 * Mapper for User DTOs
 */
@Component
public class UserDtoMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}