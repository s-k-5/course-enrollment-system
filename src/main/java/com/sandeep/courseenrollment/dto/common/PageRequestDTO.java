package com.sandeep.courseenrollment.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for page request parameters.
 * Provides safe defaults and validation for pagination and sorting.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "PageRequestDTO", description = "Request object for pagination and sorting")
public class PageRequestDTO
{

    public PageRequestDTO(Integer page, Integer size)
    {
        this.page = page;
        this.size = size;
    }

    @Schema(description = "Page number (0-based)", example = "0")
    @Min(value = 0, message = "Page must be >= 0")
    private Integer page;

    @Schema(description = "Number of items per page", example = "10")
    @Min(value = 1, message = "Size must be >= 1")
    @Max(value = 100, message = "Size must be <= 100")
    private Integer size;

    @Schema(description = "Field name to sort by", example = "createdAt")
    private String sortBy;

    @Schema(description = "Sort direction: asc or desc", allowableValues = {"asc", "desc"}, example = "asc")
    @Pattern(regexp = "(?i)asc|desc", message = "sortDir must be 'asc' or 'desc'")
    private String sortDir;

    /**
     * Returns page number or default (0) if null
     */
    public int pageOrDefault()
    {
        return page != null ? page : 0;
    }

    /**
     * Returns page size or default (10) if null
     */
    public int sizeOrDefault()
    {
        return size != null ? size : 10;
    }

    /**
     * Returns sort field or fallback if null/blank
     */
    public String sortByOrDefault(String fallback)
    {
        return (sortBy == null || sortBy.isBlank()) ? fallback : sortBy;
    }

    /**
     * Returns sort direction or default "asc" if null/blank
     */
    public String sortDirOrDefault()
    {
        return (sortDir == null || sortDir.isBlank()) ? "asc" : sortDir;
    }
}
