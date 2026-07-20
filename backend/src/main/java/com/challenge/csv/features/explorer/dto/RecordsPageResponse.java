package com.challenge.csv.features.explorer.dto;

import java.util.List;

/**
 * Paginated response DTO for database explorer records query.
 */
public record RecordsPageResponse(
        List<RecordDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
