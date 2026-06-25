package com.support.mentalhealth.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.support.mentalhealth.common.ResultCode;
import com.support.mentalhealth.common.exception.BusinessException;
import com.support.mentalhealth.config.JwtConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Central helper for creating and validating JSON Web Tokens.
 *
 * <p>It wraps the auth0 {@code java-jwt} library and exposes a small, intention-revealing
 * API: one method to mint a token at login time and one method to verify an incoming token
 * on every protected request, plus typed getters for the custom claims we embed.</p>
 *
 * <p>{@code @RequiredArgsConstructor} (Lombok) generates a constructor for the single final
 * field, so Spring injects the {@link JwtConfig} bean automatically.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    /**
     * Clock-skew tolerance (in seconds) applied during verification. Allows a token to be
     * accepted slightly before its "nbf"/"iat" or slightly after its "exp" so that minor
     * time drift between machines in a clustered deployment does not cause false rejections.
     */
    private static final long CLOCK_SKEW_LEEWAY_SECONDS = 60L;

    /** Custom claim key holding the user's unique id. */
    private static final String CLAIM_USER_ID = "userId";

    /** Custom claim key holding the user's login name. */
    private static final String CLAIM_USERNAME = "username";

    /** Custom claim key holding the user's role/type code (see {@code UserType}). */
    private static final String CLAIM_ROLE_TYPE = "roleType";

    /** Configuration (secret, expiration, issuer, header names) bound from application.yaml. */
    private final JwtConfig jwtConfig;

    /**
     * Builds the signing/verification algorithm from the configured secret.
     * HMAC256 is symmetric: the very same secret both signs and verifies the token.
     *
     * @return an {@link Algorithm} instance for HMAC-SHA256
     */
    private Algorithm algorithm() {
        return Algorithm.HMAC256(jwtConfig.getSecret());
    }

    /**
     * Creates a signed JWT for an authenticated user.
     *
     * <p>The token carries three custom claims (userId, username, roleType) plus the
     * standard "iat" (issued-at), "exp" (expiry) and "iss" (issuer) claims. The signature
     * guarantees that none of these values can be tampered with by the client.</p>
     *
     * <p>The returned value is already prefixed with the configured token prefix
     * (e.g. {@code "Bearer "}), so the client can place it directly into the
     * {@code Authorization} header without any further processing.</p>
     *
     * @param userId   the user's unique identifier, placed in the {@code userId} claim
     * @param username the user's login name, placed in the {@code username} claim
     * @param roleType the user's role code, placed in the {@code roleType} claim
     * @return the configured prefix followed by a compact, URL-safe, signed JWT
     * @throws BusinessException with {@code SYSTEM_ERROR} if signing fails unexpectedly
     */
    public String generateToken(String userId, String username, Integer roleType) {
        try {
            // "now" is the issue time; "expiration" is now + the configured TTL in millis.
            Date now = new Date();
            Date expiration = new Date(now.getTime() + jwtConfig.getExpiration());

            String token = JWT.create()
                    // ---- custom claims describing the authenticated principal ----
                    .withClaim(CLAIM_USER_ID, userId)
                    .withClaim(CLAIM_USERNAME, username)
                    .withClaim(CLAIM_ROLE_TYPE, roleType)
                    // ---- registered claims used for validity / origin checks ----
                    .withIssuedAt(now)
                    .withExpiresAt(expiration)
                    .withIssuer(jwtConfig.getIssuer())
                    // ---- sign the header+payload, producing the final token ----
                    .sign(algorithm());

            // Prepend the configured prefix so the value is ready to use as an
            // Authorization header (e.g. "Bearer eyJhbGciOi...").
            String prefix = jwtConfig.getTokenPrefix() == null ? "" : jwtConfig.getTokenPrefix();
            return prefix + token;
        } catch (Exception e) {
            // Signing should never fail in normal operation; treat it as an internal error.
            log.error("Failed to generate JWT token for userId={}", userId, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(), "Error generating JWT token");
        }
    }

    /**
     * Verifies an incoming token and returns its decoded form.
     *
     * <p>Verification checks three things at once: the HMAC signature is valid (token was not
     * forged or modified), the issuer matches our configured value, and the token is not
     * expired (within the configured leeway). Any failure is translated into a domain-specific
     * {@link BusinessException} so the caller can return the correct error code to the client.</p>
     *
     * @param token the raw JWT string (already stripped of the "Bearer " prefix)
     * @return the {@link DecodedJWT} from which claims can be read
     * @throws BusinessException {@code TOKEN_EXPIRED} if the token is past its expiry,
     *                           or {@code TOKEN_INVALID} for a bad signature/format/issuer
     */
    public DecodedJWT verifyToken(String token) {
        try {
            // Build a verifier bound to our algorithm, expected issuer and clock-skew tolerance.
            JWTVerifier verifier = JWT.require(algorithm())
                    .withIssuer(jwtConfig.getIssuer())
                    .acceptLeeway(CLOCK_SKEW_LEEWAY_SECONDS)
                    .build();
            // Throws if anything is wrong; otherwise returns the decoded token.
            return verifier.verify(token);
        } catch (TokenExpiredException e) {
            // The signature was fine but the token's lifetime has passed.
            log.warn("JWT token expired: {}", e.getMessage());
            throw new BusinessException(ResultCode.TOKEN_EXPIRED.getCode(), ResultCode.TOKEN_EXPIRED.getMessage());
        } catch (JWTVerificationException e) {
            // Covers bad signature, malformed token, wrong issuer, etc. (superclass of the above).
            log.warn("JWT token invalid: {}", e.getMessage());
            throw new BusinessException(ResultCode.TOKEN_INVALID.getCode(), ResultCode.TOKEN_INVALID.getMessage());
        }
    }

    /**
     * Reads the {@code userId} claim from an already-verified token.
     *
     * @param jwt a decoded, trusted token
     * @return the user id, or {@code null} if the claim is absent
     */
    public String getUserId(DecodedJWT jwt) {
        return jwt.getClaim(CLAIM_USER_ID).asString();
    }

    /**
     * Reads the {@code username} claim from an already-verified token.
     *
     * @param jwt a decoded, trusted token
     * @return the username, or {@code null} if the claim is absent
     */
    public String getUsername(DecodedJWT jwt) {
        return jwt.getClaim(CLAIM_USERNAME).asString();
    }

    /**
     * Reads the {@code roleType} claim from an already-verified token.
     *
     * @param jwt a decoded, trusted token
     * @return the role code as an Integer, or {@code null} if the claim is absent
     */
    public Integer getRoleType(DecodedJWT jwt) {
        return jwt.getClaim(CLAIM_ROLE_TYPE).asInt();
    }
}
