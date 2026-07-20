package com.challenge.csv.features.explorer.service;

import com.challenge.csv.features.explorer.dto.RecordsPageResponse;

/**
 * Service interface for querying CSV records from PostgreSQL database.
 */
public interface RecordsService {

    /**
     * Retrieves a page of records matching optional search filter.
     *
     * @param page page index (0-based)
     * @param size page size
     * @param search optional search string
     * @return RecordsPageResponse
     */
    RecordsPageResponse getRecords(int page, int size, String search);
}
