package com.sandeep.courseenrollment.security;

import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Custom implementation of Spring Security's UserDetailsService.
 * <p>
 * This service is responsible for loading user-specific data during authentication.
 * It converts our application User entity into a Spring Security UserDetails object.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Hidden
public class CustomUserDetailsService implements UserDetailsService
{

    private final AuthUserRepository authUserRepository; // Repository to fetch users from DB

    /**
     * Locates the user by username and converts it to a UserDetails object.
     *
     * @param username the username identifying the user (studentId or instructorId)
     * @return a fully populated UserDetails object (CustomUserDetails)
     * @throws UsernameNotFoundException if the user is not found in DB
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        Objects.requireNonNull(username, "Username must not be null");

        log.debug("AUTH SERVICE: Attempting to load user by username [{}]", username);


        // Fetch user from database
        AuthUser authUser = authUserRepository.findByUserName(username)
                .orElseThrow(() -> {
                    log.warn("AUTH SERVICE: User not found with username [{}]", username);
                    return new UsernameNotFoundException("User not found: " + username);
                });

        log.info("AUTH SERVICE: Successfully loaded user [{}] with role [{}] and status [{}]",
                authUser.getUserName(), authUser.getRole().getRoleName(), authUser.getAuthUserStatus());


        // Convert User entity to Spring Security UserDetails
        return new AuthCustomUserDetails(authUser);
    }

}
