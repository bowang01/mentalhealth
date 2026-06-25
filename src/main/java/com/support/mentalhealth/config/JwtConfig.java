package com.support.mentalhealth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Strongly-typed holder for all JWT-related settings.
 *
 * <p>Spring binds every field below to a property under the {@code jwt.*} prefix
 * defined in {@code application.yaml} (for example {@code jwt.secret}, {@code jwt.expiration}).
 * Kebab-case keys in YAML are automatically mapped to camelCase fields here
 * (e.g. {@code token-prefix} maps to {@link #tokenPrefix}).</p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** Secret key used to sign and verify the HMAC-SHA256 signature of every token. */
    private String secret;

    /** Token time-to-live in milliseconds; added to the issue time to compute the expiry. */
    private long expiration;

    /** Prefix that precedes the token inside the Authorization header (e.g. "Bearer "). */
    private String tokenPrefix;

    /** Name of the HTTP header that carries the token (e.g. "Authorization"). */
    private String headerString;

    /** Expected "iss" (issuer) claim; written when signing and checked when verifying. */
    private String issuer;
}
