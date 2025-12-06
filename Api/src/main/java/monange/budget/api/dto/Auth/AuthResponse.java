package monange.budget.api.dto.Auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for authentication (login/register)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;  // "Bearer"
    private Long expiresIn;    // Seconds until expiration

    // User info
    private UUID userId;
    private String name;
    private String email;
    private Instant createdAt;
}