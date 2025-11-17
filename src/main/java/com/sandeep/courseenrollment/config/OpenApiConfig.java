package com.sandeep.courseenrollment.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;

/**
 * Swagger/OpenAPI configuration.
 * Active only in 'dev' profile.
 * Adds JWT Bearer authentication scheme for API documentation.
 */

@OpenAPIDefinition(
        info = @Info(
                title = "Course Enrollment System API",
                version = "1.0",
                description = "APIs for managing Students, Courses, Instructors, and Enrollments",
                contact = @Contact(
                        name = "Sandeep",
                        email = "sandeepshekhar999@gmail.com",
                        url = "https://github.com/s-k-5"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "http://www.apache.org/licenses/LICENSE-2.0.html"
                )
        )
)
@Profile({"dev", "test"})
@Configuration
@Slf4j
public class OpenApiConfig
{

    @Bean
    public OpenAPI customOpenAPI()
    {
        final String securitySchemeName = "bearerAuth";
        log.info("Initializing OpenAPI configuration with JWT Bearer authentication (profile=dev)");

        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }
}