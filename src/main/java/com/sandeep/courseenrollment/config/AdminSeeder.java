package com.sandeep.courseenrollment.config;

import com.sandeep.courseenrollment.entity.AuthUser;
import com.sandeep.courseenrollment.entity.Role;
import com.sandeep.courseenrollment.enums.AuthUserStatus;
import com.sandeep.courseenrollment.enums.RoleName;
import com.sandeep.courseenrollment.repository.RoleRepository;
import com.sandeep.courseenrollment.repository.AuthUserRepository;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/**
 * {@code AdminSeeder} ensures that a default administrator user exists at startup.
 *
 * <p><b>Production Note:</b> This seeder is intended for <strong>development/testing only</strong>.
 * Never keep default credentials enabled in production; disable this class or change logic accordingly.</p>
 */

@Profile({"dev", "test"})
@Configuration
@RequiredArgsConstructor
@Slf4j
@Hidden
public class AdminSeeder implements CommandLineRunner
{

    private final AuthUserRepository authUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Executes on application startup.
     * Ensures at least one ADMIN user exists.
     *
     * @param args command-line arguments
     */
    @Override
    public void run(String... args)
    {
        log.debug("Starting AdminSeeder check for default admin user...");

        authUserRepository.findByUserName("admin").ifPresentOrElse(
                u -> log.info("Admin user already exists."),
                () -> {
                    log.info("No admin user found. Creating default admin user...");

                    Role adminRole = roleRepository.findByRoleName(RoleName.ROLE_ADMIN)
                            .orElseGet(() -> {
                                log.error("ROLE_ADMIN not found. Creating ROLE_ADMIN ...");
                                Role role = Role.builder()
                                        .roleName(RoleName.ROLE_ADMIN)
                                        .build();

                                return roleRepository.save(role);

                            });

                    List<AuthUser> activeAdmins = authUserRepository.findByRoleAndAuthUserStatus(adminRole, AuthUserStatus.ACTIVE);
                    // Build the default admin user
                    if (activeAdmins.isEmpty()) {
                        AuthUser admin = AuthUser.builder()
                                .userName("admin")
                                .password(passwordEncoder.encode("admin123"))
                                .authUserStatus(AuthUserStatus.ACTIVE)
                                .role(adminRole)
                                .build();

                        // Persist to DB
                        authUserRepository.save(admin);
                        log.warn("Default admin user created. [username=admin, password=admin]. " +
                                "Change this password immediately in production!");
                    } else {
                        log.info("Admin user already exists");
                    }
                }
        );
        log.debug("AdminSeeder execution completed.");
    }
}
