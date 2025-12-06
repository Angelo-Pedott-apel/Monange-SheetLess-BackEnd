package monange.budget.api.rest;

import monange.budget.api.dto.user.UserDtoMapper;
import monange.budget.api.dto.user.LoginRequest;
import monange.budget.api.dto.user.RegisterRequest;
import monange.budget.api.dto.Auth.AuthResponse;
import monange.budget.api.dto.user.UserResponse;
import monange.budget.application.util.RegistrationUtils;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import monange.budget.infrastructure.security.JwtService;
import monange.budget.application.usecase.auth.GetCurrentUserUseCase;
import monange.budget.application.usecase.auth.LoginUseCase;
import monange.budget.application.usecase.auth.RegisterUserUseCase;
import monange.budget.domain.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Authentication Controller
 * Handles user registration, login, and token management
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication and registration")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final JwtService jwtService;
    private final UserDtoMapper userMapper;
    private final RegistrationUtils registrationUtils;

    /**
     * Register a new user
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    @Operation(summary = "Register new user",
            description = "Creates a new user account and returns JWT tokens")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or email already exists")
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {

        log.info("Registering new user with email: {}", request.getEmail());

        User user = registerUserUseCase.execute(
                request.getName(),
                request.getEmail(),
                request.getPassword()
        );

        // NEW: Run post-registration provisioning
        registrationUtils.setupNewUser(
                user,
                request.isGenerateDefaultCategories(),
                request.isGenerateDefaultPaymentMethods()
        );

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();

        log.info("User registered successfully: {}", user.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login (authenticate) user
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    @Operation(summary = "Login user",
            description = "Authenticates user credentials and returns JWT tokens")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        log.info("Login attempt for email: {}", request.getEmail());

        // Authenticate user
        User user = loginUseCase.execute(request.getEmail(), request.getPassword());

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        // Build response
        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();

        log.info("User logged in successfully: {}", user.getEmail());

        return ResponseEntity.ok(response);
    }

    /**
     * Get current user information
     * GET /api/v1/auth/me
     * Requires: Valid JWT token in Authorization header
     */
    @GetMapping("/me")
    @Operation(summary = "Get current user",
            description = "Returns information about the currently authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User information retrieved"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal CustomUserPrincipal principal) {

        UUID userId = principal.getUserId();

        User user = getCurrentUserUseCase.execute(userId);

        UserResponse response = userMapper.toResponse(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token
     * POST /api/v1/auth/refresh
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token",
            description = "Generates a new access token using a valid refresh token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid refresh token")
    })
    public ResponseEntity<AuthResponse> refreshToken(
            @RequestBody String refreshToken) {

        log.info("Refreshing access token");

        // Validate refresh token
        if (!jwtService.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Extract user ID
        var userId = jwtService.extractUserId(refreshToken);

        // Get user
        User user = getCurrentUserUseCase.execute(userId);

        // Generate new access token
        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());

        // Build response
        AuthResponse response = AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken) // Return same refresh token
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();

        log.info("Token refreshed for user: {}", user.getEmail());

        return ResponseEntity.ok(response);
    }

    /**
     * Logout (client-side operation)
     * POST /api/v1/auth/logout
     * For server-side logout, you'd need to implement token blacklisting.
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout user",
            description = "Logout is client-side for JWT. Delete tokens from storage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout successful")
    })
    public ResponseEntity<Void> logout() {
        log.info("Logout requested");
        // With JWT, logout is mainly client-side (delete tokens)
        // For server-side logout, you'd implement token blacklisting
        return ResponseEntity.ok().build();
    }
}
