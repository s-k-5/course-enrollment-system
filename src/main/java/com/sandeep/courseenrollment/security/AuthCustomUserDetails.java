package com.sandeep.courseenrollment.security;

import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

/**
 * Production-grade implementation of Spring Security's {@link UserDetails}.
 * <p>
 * Wraps the application's {@link AuthUser} entity to provide authentication and authorization
 * information for Spring Security. Ensures robust handling of missing or invalid data.
 * </p>
 */
@AllArgsConstructor
@Getter
@Slf4j
@Hidden
public class AuthCustomUserDetails implements UserDetails
{

    /**
     * Wrapped AuthUser entity that contains credentials, role, and status.
     */
    private final AuthUser authUser;

    /**
     * Returns granted authorities based on the user's role.
     *
     * @return a singleton collection containing the user's role
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        Role role = authUser.getRole();
        if (role == null || role.getRoleName() == null) {
            log.warn("User [{}] has no role assigned, returning empty authorities", authUser.getUserName());
            return Collections.emptyList();
        }
        log.trace("Assigning role [{}] to user [{}]", role.getRoleName().name(), authUser.getUserName());
        return Collections.singleton(new SimpleGrantedAuthority(role.getRoleName().name()));
    }

    /**
     * Returns the hashed password used for authentication.
     *
     * @return non-null password string
     */
    @Override
    public String getPassword()
    {
        return authUser.getPassword();
    }

    /**
     * Returns the unique username used for authentication.
     *
     * @return non-null username (studentId or instructorId depending on context)
     */
    @Override
    public String getUsername()
    {
        return authUser.getUserName();
    }

    /**
     * Indicates whether the user's account has expired.
     * <p>
     * Always returns {@code true} in this implementation,
     * meaning accounts never expire by default.
     * </p>
     *
     * @return {@code true}
     */
    @Override
    public boolean isAccountNonExpired()
    {
        boolean result = !AuthUserStatus.EXPIRED.equals(authUser.getAuthUserStatus());
        if (!result) {
            log.warn("User [{}] account expired", authUser.getUserName());
        }
        return result;
    }

    /**
     * Indicates whether the account is not locked (suspended).
     *
     * @return {@code true} if not suspended, otherwise {@code false}
     */
    @Override
    public boolean isAccountNonLocked()
    {
        boolean result = !AuthUserStatus.SUSPENDED.equals(authUser.getAuthUserStatus());
        if (!result) {
            log.warn("User [{}] account is suspended", authUser.getUserName());
        }
        return result;
    }

    /**
     * Indicates whether the user's credentials (password) have expired.
     * <p>
     * Always returns {@code true} in this implementation.
     * </p>
     *
     * @return {@code true}
     */
    @Override
    public boolean isCredentialsNonExpired()
    {
        return true;
    }

    /**
     * Indicates whether the account is enabled (not deleted).
     *
     * @return {@code true} if active, otherwise {@code false}
     */
    @Override
    public boolean isEnabled()
    {
        boolean result = AuthUserStatus.ACTIVE.equals(authUser.getAuthUserStatus());
        if (!result) {
            log.warn("User [{}] not enabled due to status [{}]", authUser.getUserName(), authUser.getAuthUserStatus());
        }
        return result;
    }

    /**
     * Returns the status of the current user.
     *
     * @return status of the {@link AuthUser}
     */
    public AuthUserStatus getStatus()
    {
        return authUser.getAuthUserStatus();
    }

    /**
     * Equality is based on the wrapped {@link AuthUser}'s identifier.
     *
     * @param o other object
     * @return true if same user
     */
    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof AuthCustomUserDetails that)) return false;
        return Objects.equals(authUser.getId(), that.authUser.getId());
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(authUser.getId());
    }
}
