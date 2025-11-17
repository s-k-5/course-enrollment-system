package com.sandeep.courseenrollment.dto.auth.enrollment_status;

import com.sandeep.courseenrollment.enums.EnrollmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
 * Request DTO for updating the status of an enrollment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEnrollmentStatusRequestDTO
{

    /**
     * Unique identifier for the enrollment.
     */
    @Schema(description = "Unique enrollment identifier", example = "1001")
    @NotNull(message = "Enrollment ID is required")
    @Length(max = 10, message = "enrollmentId must be of 10 chars")
    private Long enrollmentId;

    /**
     * New status to be applied to the enrollment.
     */
    @Schema(description = "Updated enrollment status", example = "APPROVED")
    @NotNull(message = "Status is required")
    private EnrollmentStatus status;

}