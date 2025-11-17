package com.sandeep.courseenrollment.repository;

import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link Role} entity.
 * <p>
 * Provides CRUD operations and queries for managing user roles.
 * </p>
 *
 * <h3>Production Notes:</h3>
 * <ul>
 *   <li>Repositories must only define persistence queries. Business logic belongs in service layer</li>
 *   <li>Input validation should be performed at service layer before calling repository methods</li>
 *   <li>All repository methods should handle null parameters gracefully or throw appropriate exceptions</li>
 * </ul>
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long>
{

    /**
     * Finds a role by its enum name.
     *
     * @param name the role name (e.g., ROLE_ADMIN, ROLE_STUDENT, ROLE_INSTRUCTOR) (not null)
     * @return Optional containing the Role entity if found
     * @throws IllegalArgumentException if name is null
     */
    Optional<Role> findByRoleName(RoleName name);

}
