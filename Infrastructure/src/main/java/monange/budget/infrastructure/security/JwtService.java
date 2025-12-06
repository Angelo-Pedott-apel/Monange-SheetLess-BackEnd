package monange.budget.infrastructure.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Complete JWT Service Implementation
 * Handles all JWT token operations: generation, validation, and extraction
 */
@Service
@Slf4j
public class JwtService {

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    /**
     * Constructor - initializes JWT service with configuration
     */
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:86400000}") long accessTokenExpiration,
            @Value("${jwt.refresh-expiration:604800000}") long refreshTokenExpiration) {

        // Validate secret length
        if (secret.length() < 32) {
            log.warn("JWT secret is too short! Minimum 32 characters recommended.");
        }

        // Create signing key from secret
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;

        log.info("JWT Service initialized");
        log.info("Access token expiration: {} ms ({} hours)",
                accessTokenExpiration, accessTokenExpiration / 3600000);
        log.info("Refresh token expiration: {} ms ({} days)",
                refreshTokenExpiration, refreshTokenExpiration / 86400000);
    }

    // ============================================================================
    // TOKEN GENERATION METHODS
    // ============================================================================

    /**
     * Generate access token (short-lived, for API access)
     *
     * @param userId The user's unique identifier
     * @param email The user's email address
     * @return JWT access token string
     */
    public String generateAccessToken(UUID userId, String email) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + accessTokenExpiration);

        String token = Jwts.builder()
                .setSubject(userId.toString())              // User ID as subject
                .claim("email", email)                      // Email as claim
                .claim("type", "access")                    // Token type
                .setIssuedAt(now)                          // When token was created
                .setExpiration(expiration)                 // When token expires
                .signWith(secretKey, SignatureAlgorithm.HS256)  // Sign with secret
                .compact();

        log.debug("Generated access token for user: {} (expires in {} hours)",
                email, accessTokenExpiration / 3600000);

        return token;
    }

    /**
     * Generate refresh token (long-lived, for getting new access tokens)
     *
     * @param userId The user's unique identifier
     * @return JWT refresh token string
     */
    public String generateRefreshToken(UUID userId) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + refreshTokenExpiration);

        String token = Jwts.builder()
                .setSubject(userId.toString())              // User ID as subject
                .claim("type", "refresh")                   // Token type
                .setIssuedAt(now)                          // When token was created
                .setExpiration(expiration)                 // When token expires
                .signWith(secretKey, SignatureAlgorithm.HS256)  // Sign with secret
                .compact();

        log.debug("Generated refresh token for user: {} (expires in {} days)",
                userId, refreshTokenExpiration / 86400000);

        return token;
    }

    // ============================================================================
    // TOKEN VALIDATION METHODS
    // ============================================================================

    /**
     * Validate if a token is valid and not expired
     *
     * @param token The JWT token to validate
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = extractClaims(token);

            // Check if token is expired
            if (claims.getExpiration().before(new Date())) {
                log.debug("Token expired at: {}", claims.getExpiration());
                return false;
            }

            log.debug("Token is valid");
            return true;

        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token format: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }

        return false;
    }

    // ============================================================================
    // TOKEN EXTRACTION METHODS
    // ============================================================================

    /**
     * Extract user ID from token
     *
     * @param token The JWT token
     * @return User's UUID
     */
    public UUID extractUserId(String token) {
        String subject = extractClaims(token).getSubject();
        return UUID.fromString(subject);
    }

    /**
     * Extract email from token
     *
     * @param token The JWT token
     * @return User's email address
     */
    public String extractEmail(String token) {
        return extractClaims(token).get("email", String.class);
    }

    /**
     * Extract token type (access or refresh)
     *
     * @param token The JWT token
     * @return Token type string
     */
    public String extractTokenType(String token) {
        return extractClaims(token).get("type", String.class);
    }

    /**
     * Extract expiration date from token
     *
     * @param token The JWT token
     * @return Expiration date
     */
    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }

    /**
     * Check if token is expired
     *
     * @param token The JWT token
     * @return true if expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    /**
     * Extract all claims from token
     *
     * @param token The JWT token
     * @return Claims object containing all token data
     */
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)  // replaces setSigningKey()
                .build()
                .parseSignedClaims(token)  // replaces parseClaimsJws()
                .getPayload();  // replaces getBody()
    }

    /**
     * Get access token expiration time in seconds
     * Useful for telling clients how long the token is valid
     *
     * @return Expiration time in seconds
     */
    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpiration / 1000;
    }

    /**
     * Get refresh token expiration time in seconds
     *
     * @return Expiration time in seconds
     */
    public long getRefreshTokenExpirationSeconds() {
        return refreshTokenExpiration / 1000;
    }

    /**
     * Get access token expiration time in milliseconds
     *
     * @return Expiration time in milliseconds
     */
    public long getAccessTokenExpirationMillis() {
        return accessTokenExpiration;
    }

    /**
     * Get refresh token expiration time in milliseconds
     *
     * @return Expiration time in milliseconds
     */
    public long getRefreshTokenExpirationMillis() {
        return refreshTokenExpiration;
    }
}