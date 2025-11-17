package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link AuthUser} entities.
 * <p>
 * Extends {@link JpaRepository} to provide standard CRUD operations.
 * Additional custom queries for user lookup are also defined.
 * </p>
 */
@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Long>
{

    /**
     * Find a user by their unique username.
     *
     * @param username the username to search for (case-sensitive, not null)
     * @return an {@link Optional} containing the {@link AuthUser} if found, empty otherwise
     * @throws IllegalArgumentException if username is null
     */
    Optional<AuthUser> findByUserName(String username);


    /**
     * Find a user by username and specific role.
     *
     * @param username the username to search for (case-sensitive, not null)
     * @param role     the role to filter by (not null)
     * @return an {@link Optional} containing the {@link AuthUser} if found, empty otherwise
     * @throws IllegalArgumentException if username or role is null
     */
    Optional<AuthUser> findByUserNameAndRole(String username, Role role);


    /**
     * Check whether a user with the given username already exists.
     *
     * @param username the username to check (not null)
     * @return true if a user exists with the given username, false otherwise
     * @throws IllegalArgumentException if username is null
     */
    boolean existsByUserName(String username);

    /**
     * Retrieve all users having the specified role.
     *
     * @param role     the {@link Role} to filter users by (not null)
     * @param pageable pagination information (not null)
     * @return Page of AuthUsers matching the role
     * @throws IllegalArgumentException if status or pageable is null
     */
    Page<AuthUser> findByRole(Role role, Pageable pageable);

    /**
     * Retrieve all users having the specified role and status.
     *
     * @param role           the {@link Role} to filter users by (not null)
     * @param authUserStatus the {@link AuthUserStatus} to filter users by (not null)
     * @param pageable       pagination information (not null)
     * @return Page of AuthUsers matching the role and user status
     * @throws IllegalArgumentException if status or pageable is null
     */
    Page<AuthUser> findByRoleAndAuthUserStatus(Role role, AuthUserStatus authUserStatus, Pageable pageable);

    /**
     * Retrieves a list of all users having the specified role and status.
     * This method does not support pagination.
     *
     * @param role           The {@link Role} to filter users by. Must not be {@literal null}.
     * @param authUserStatus The {@link AuthUserStatus} to filter users by. Must not be {@literal null}.
     * @return A {@link List} of {@link AuthUser} entities matching the specified role and status.
     */
    List<AuthUser> findByRoleAndAuthUserStatus(Role role, AuthUserStatus authUserStatus);

}
