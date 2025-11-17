package com.sandeep.courseenrollment.security;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT Authentication Filter.
 *
 * <p>This filter runs once per request and is responsible for:
 * <ul>
 *   <li>Extracting the JWT token from the {@code Authorization} header.</li>
 *   <li>Validating the token using {@link JwtUtil}.</li>
 *   <li>Checking if the token is still active using {@link JwtTokenStore}.</li>
 *   <li>Loading user details and setting {@link UsernamePasswordAuthenticationToken}
 *       in the Spring Security context if valid.</li>
 * </ul>
 *
 * <p>Requests with missing, invalid, or inactive tokens will continue
 * the filter chain without authentication.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Hidden
public class JwtAuthenticationFilter extends OncePerRequestFilter
{

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final JwtTokenStore jwtTokenStore;

    /**
     * Intercepts each HTTP request to validate JWT tokens.
     *
     * @param request     incoming {@link HttpServletRequest}
     * @param response    outgoing {@link HttpServletResponse}
     * @param filterChain {@link FilterChain} for request processing
     * @throws IOException      in case of I/O errors
     * @throws ServletException in case of servlet errors
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException, ServletException
    {

        // Extract Authorization header
        String authHeader = request.getHeader("Authorization");

        // If header is missing or doesn't start with "Bearer ", skip authentication
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No Bearer token found in Authorization header. Skipping authentication.");
            filterChain.doFilter(request, response);
            return;
        }
        try {
            // Extract token and claims
            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);

            if (username == null || username.isBlank() || role == null || role.isBlank()) {
                log.warn("Invalid JWT: username or role missing. Token={}", token);
                throw new AuthenticationException("Invalid JWT: username or role missing")
                {
                };
            }

            if (!jwtTokenStore.isTokenActive(token)) {
                log.info("Inactive or invalidated token for user={}", username);
                throw new AuthenticationException("Inactive or invalidated token")
                {
                };
            }
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtUtil.validateToken(token)) {
                log.warn("JWT validation failed for user={}", username);
                throw new AuthenticationException("JWT validation failed")
                {
                };
            }


            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            Collections.singleton(new SimpleGrantedAuthority(role))
                    );

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

            log.info("JWT authentication successful for user={} with role={}", username, role);

        } catch (Exception ex) {
            // This will trigger the AuthenticationEntryPoint
            SecurityContextHolder.clearContext();
            throw new AuthenticationServiceException("JWT authentication failed", ex);
        }

        filterChain.doFilter(request, response);
    }

}