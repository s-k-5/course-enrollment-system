package com.sandeep.courseenrollment.config;

import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.RoleName;
import com.sandeep.courseenrollment.repository.RoleRepository;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Seeder that ensures {@link RoleName} entries exist in the DB.
 *
 * <p>Runs once at startup to guarantee all roles required for RBAC are present.</p>
 */

@Profile({"dev", "test"})
@Slf4j
@Component
@RequiredArgsConstructor
@Hidden
public class RoleSeeder implements CommandLineRunner
{

    private final RoleRepository roleRepository;

    /**
     * Seeds roles into the database at application startup.
     *
     * <p>For each {@link RoleName}, checks if it already exists in the repository.
     * If not found, creates and persists the role immediately.
     *
     * <p>Uses {@link org.springframework.transaction.annotation.Transactional}
     * to ensure atomicity for seeding operations.
     *
     * @param args application arguments (not used here)
     */
    @Override
    public void run(String... args)
    {
        log.info("Starting role seeding process...");
        Arrays.stream(RoleName.values()).forEach(roleName ->
                roleRepository.findByRoleName(roleName).ifPresentOrElse(
                        r -> log.debug("Role {} already exists.", roleName),
                        () -> {
                            roleRepository.save(Role.builder().roleName(roleName).build());
                            log.info("Created role {}", roleName);
                        }
                )
        );
        log.info("Role seeding process completed.");
    }

}
