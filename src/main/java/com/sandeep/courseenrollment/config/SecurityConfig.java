package com.sandeep.courseenrollment.config;

import com.sandeep.courseenrollment.security.JwtAuthEntryPoint;
import com.sandeep.courseenrollment.security.JwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Central Spring Security configuration.
 * - Configures password encoder and authentication manager
 * - Defines security filter chain with JWT support
 * - Secures endpoints: public vs protected
 */

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
@Slf4j
@Hidden
public class SecurityConfig
{

    /**
     * Provides a strong password encoder bean using BCrypt.
     *
     * <p>This is used for securely storing and validating user credentials
     * when applicable (e.g., in registration/login flows).</p>
     *
     * @return a {@link BCryptPasswordEncoder} instance
     */
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        log.debug("Creating BCryptPasswordEncoder bean");
        return new BCryptPasswordEncoder();
    }

    /**
     * Provides the authentication manager, integrating with Spring Security.
     *
     * @param configuration Authentication configuration auto-provided by Spring
     * @return the {@link AuthenticationManager} instance
     * @throws Exception if authentication manager cannot be created
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception
    {
        log.debug("Initializing AuthenticationManager from AuthenticationConfiguration");
        return configuration.getAuthenticationManager();
    }

    /**
     * Configures the security filter chain for the Auth Service.
     *
     * <p>Rules:</p>
     * <ul>
     *     <li>Disables CSRF (since JWT is stateless)</li>
     *     <li>Allows public access to <code>/api/auth/**</code> endpoints</li>
     *     <li>Allows public access to Swagger/OpenAPI endpoints</li>
     *     <li>Secures all other endpoints with JWT filter</li>
     * </ul>
     *
     * @param http Spring {@link HttpSecurity} object
     * @return configured {@link SecurityFilterChain}
     * @throws Exception if security configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthFilter,
            JwtAuthEntryPoint authEntryPoint) throws Exception
    {

        log.info("Initializing SecurityFilterChain for Auth Service...");

        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/student/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/instructor/register").permitAll()

                        // Swagger & API Docs
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Actuator endpoints (consider securing these in production)
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info"
                        ).permitAll()

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPoint))
                .build();
    }

}
