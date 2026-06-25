package com.support.mentalhealth.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.support.mentalhealth.config.JwtConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtConfig jwtConfig;

    public String generateToken(String userId, String username, Integer roleType) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            Date now = new Date();
            Date expiration = new Date(now.getTime() + jwtConfig.getExpiration());
            return JWT.create()
                    .withClaim("userId", userId)
                    .withClaim("username", username)
                    .withClaim("roleType", roleType)
                    .withIssuedAt(now)
                    .withExpiresAt(expiration)
                    .withIssuer(jwtConfig.getIssuer())
                    .sign(algorithm);
        }catch (Exception e) {
            throw new RuntimeException("Error generating JWT token", e);
        }
    }
}
