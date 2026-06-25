package com.support.mentalhealth.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.support.mentalhealth.common.Result;
import com.support.mentalhealth.common.exception.BusinessException;
import com.support.mentalhealth.config.JwtConfig;
import com.support.mentalhealth.enumclass.UserType;
import com.support.mentalhealth.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Servlet filter that authenticates every request using a JWT bearer token.
 *
 * <p>Extending {@link OncePerRequestFilter} guarantees the logic runs at most once per
 * request (even with internal forwards). The filter is wired into the Spring Security chain
 * before {@code UsernamePasswordAuthenticationFilter}; if it successfully validates a token it
 * populates the {@link SecurityContextHolder}, after which downstream authorization rules
 * (and {@code @PreAuthorize} checks) can trust the authenticated principal and its roles.</p>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Provides the header name and token prefix to look for on the incoming request. */
    private final JwtConfig jwtConfig;

    /** Verifies the token signature/expiry and exposes its claims. */
    private final JwtUtil jwtUtil;

    /** Serializes the error body to JSON when a token is rejected inside this filter. */
    private final ObjectMapper objectMapper;

    /**
     * Core entry point invoked for each request.
     *
     * <p>Flow:
     * <ol>
     *   <li>If no bearer token is present, let the request continue unauthenticated — the
     *       authorization layer will permit it (whitelisted paths) or reject it (401/403).</li>
     *   <li>If a token is present, verify it and place the resulting authentication in the
     *       security context, then continue the chain.</li>
     *   <li>If verification fails, stop the chain and write a structured JSON error.</li>
     * </ol></p>
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Read the configured auth header (e.g. "Authorization") and expected prefix (e.g. "Bearer ").
        String header = request.getHeader(jwtConfig.getHeaderString());
        String prefix = jwtConfig.getTokenPrefix();

        // No (or non-bearer) token: do not authenticate here; defer the decision to the
        // authorization rules so anonymous access to whitelisted endpoints still works.
        if (header == null || !header.startsWith(prefix)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Strip the prefix to obtain the raw token string.
        String token = header.substring(prefix.length());

        try {
            // Validate signature, issuer and expiry; throws BusinessException on failure.
            DecodedJWT jwt = jwtUtil.verifyToken(token);
            // Token is trusted: build and store the Authentication for this request.
            setAuthentication(jwt, request);
            // Hand control to the next filter / the controller.
            filterChain.doFilter(request, response);
        } catch (BusinessException e) {
            // This filter runs before the DispatcherServlet, so @RestControllerAdvice
            // (GlobalExceptionHandler) cannot catch this exception. We must therefore
            // clear any partial context and write the unified error response ourselves.
            SecurityContextHolder.clearContext();
            writeErrorResponse(response, e);
        }
    }

    /**
     * Converts a verified token into a Spring Security {@code Authentication} and stores it.
     *
     * <p>The user id becomes the authentication principal, and the numeric role code is mapped
     * to a granted authority such as {@code ROLE_REGULAR} / {@code ROLE_ADMIN} so that
     * role-based access control works. Web details (remote IP, session id) are attached for
     * auditing/debugging.</p>
     *
     * @param jwt     the decoded, trusted token
     * @param request the current request, used to capture web authentication details
     */
    private void setAuthentication(DecodedJWT jwt, HttpServletRequest request) {
        // Extract the identity and role carried by the token.
        String userId = jwtUtil.getUserId(jwt);
        Integer roleType = jwtUtil.getRoleType(jwt);

        // Map the role code to Spring Security's "ROLE_*" authority convention.
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + UserType.fromCode(roleType).name())
        );

        // Build an already-authenticated token (no credentials needed once verified).
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userId, null, authorities);
        // Attach request metadata (remote address, session id) for traceability.
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // Register the authentication so the rest of the request is treated as logged in.
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * Writes a JSON error body matching the project's unified {@link Result} format.
     *
     * @param response the servlet response to write to
     * @param e        the business exception carrying the token error code and message
     * @throws IOException if the response writer cannot be obtained
     */
    private void writeErrorResponse(HttpServletResponse response, BusinessException e) throws IOException {
        // 401 Unauthorized signals an authentication problem to the client.
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        // Reuse the same envelope returned by normal endpoints for a consistent API contract.
        Result<String> body = Result.error(e.getCode(), e.getMessage(), null);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
