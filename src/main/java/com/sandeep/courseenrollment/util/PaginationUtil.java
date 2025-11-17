package com.sandeep.courseenrollment.util;

import com.sandeep.courseenrollment.dto.common.PageRequestDTO;
import com.sandeep.courseenrollment.dto.common.PagedResponseDTO;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;

import java.util.Collections;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Utility class for handling pagination and mapping of Spring Data {@link Page} objects.
 *
 * <p>Provides methods to:
 * <ul>
 *     <li>Convert a custom {@link PageRequestDTO} into Spring Data {@link Pageable} with validation and sorting.</li>
 *     <li>Convert a {@link Page} of entities into a {@link PagedResponseDTO} of DTOs using a mapping function.</li>
 * </ul>
 *
 * <p>This class is final and has a private constructor to prevent instantiation.</p>
 */
@Hidden
@Slf4j
public final class PaginationUtil
{

    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 100;

    private PaginationUtil()
    {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Converts a {@link PageRequestDTO} into a Spring Data {@link Pageable}.
     *
     * <p>Validation rules:
     * <ul>
     *     <li>Page number &lt; 0 → forced to 0.</li>
     *     <li>Page size &lt; 1 → forced to 1. Page size &gt; 100 → forced to 100.</li>
     *     <li>If sortBy is missing → falls back to {@code defaultSortBy}.</li>
     *     <li>Sort direction defaults to ASC unless explicitly {@code desc}.</li>
     * </ul>
     *
     * <p>Logs adjustments to assist in debugging malformed client requests.</p>
     *
     * @param req           the page request DTO from the client (must not be null)
     * @param defaultSortBy default field to sort by if none provided (must not be null/blank)
     * @return {@link Pageable} object for Spring Data repository queries
     * @throws IllegalArgumentException if input is null
     */
    public static Pageable toPageable(PageRequestDTO req, String defaultSortBy)
    {
        Objects.requireNonNull(req, "PageRequestDTO must not be null");
        Objects.requireNonNull(defaultSortBy, "defaultSortBy must not be null");

        log.debug("Converting PageRequestDTO to Pageable: {}", req);

        int page = req.pageOrDefault();
        if (page < 0) {
            log.warn("Invalid page number: {}. Resetting to 0.", page);
            page = 0;
        }

        int size = req.sizeOrDefault();
        if (size < MIN_PAGE_SIZE || size > MAX_PAGE_SIZE) {
            log.warn("Invalid page size: {}. Clamping between {} and {}.", size, MIN_PAGE_SIZE, MAX_PAGE_SIZE);
            size = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);
        }

        String sortBy = req.sortByOrDefault(defaultSortBy);
        Sort.Direction direction = "desc".equalsIgnoreCase(req.sortDirOrDefault())
                ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        log.debug("Created Pageable: {}", pageable);
        return pageable;
    }

    /**
     * Converts a Spring Data {@link Page} of entities into a {@link PagedResponseDTO} of DTOs.
     *
     * <p>Validation rules:
     * <ul>
     *     <li>If {@code page} is null → returns an empty response with defaults.</li>
     *     <li>If {@code mapper} is null → throws {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param page   the Spring Data {@link Page} containing entities (nullable)
     * @param mapper a function to convert entities to DTOs (must not be null)
     * @param <E>    entity type
     * @param <D>    DTO type
     * @return {@link PagedResponseDTO} containing mapped DTOs and pagination info
     * @throws IllegalArgumentException if mapper is null
     */
    public static <E, D> PagedResponseDTO<D> toPagedResponse(Page<E> page, Function<E, D> mapper)
    {

        Objects.requireNonNull(mapper, "Mapper function must not be null");

        if (page == null) {
            log.warn("Received null Page object. Returning empty PagedResponseDTO.");
            return PagedResponseDTO.<D>builder()
                    .content(Collections.emptyList())
                    .pageNumber(0)
                    .pageSize(0)
                    .totalElements(0)
                    .totalPages(0)
                    .last(true)
                    .build();
        }

        log.debug("Converting Page<E> to PagedResponseDTO. Page number={}, size={}, totalElements={}",
                page.getNumber(), page.getSize(), page.getTotalElements());

        return PagedResponseDTO.<D>builder()
                .content(page.getContent().stream().map(mapper).collect(Collectors.toList()))
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
