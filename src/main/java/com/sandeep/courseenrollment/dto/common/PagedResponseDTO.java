package com.sandeep.courseenrollment.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * Generic DTO for paginated responses.
 *
 * @param <T> type of content in the page
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "PagedResponseDTO", description = "Generic DTO for paginated API responses")
public class PagedResponseDTO<T>
{

    @Schema(description = "List of elements in the current page")
    private List<T> content;

    @Schema(description = "Current page number (0-based)", example = "0")
    private int pageNumber;

    @Schema(description = "Number of elements per page", example = "10")
    private int pageSize;

    @Schema(description = "Total number of elements", example = "123")
    private long totalElements;

    @Schema(description = "Total number of pages", example = "13")
    private int totalPages;

    @Schema(description = "Flag indicating if this is the last page", example = "false")
    private boolean last;

}
