package com.challenge.csv.features.explorer.controller;

import com.challenge.csv.features.explorer.dto.RecordsPageResponse;
import com.challenge.csv.features.explorer.service.RecordsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for Database Explorer CSV records search and pagination.
 */
@RestController
@RequestMapping("/api/v1/records")
public class RecordsController {

    private final RecordsService recordsService;

    public RecordsController(RecordsService recordsService) {
        this.recordsService = recordsService;
    }

    /**
     * Retrieves paginated list of records from PostgreSQL.
     *
     * @param page zero-based page index
     * @param size page size
     * @param search optional search pattern
     * @return RecordsPageResponse
     */
    @GetMapping
    public ResponseEntity<RecordsPageResponse> getRecords(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "search", required = false) String search) {
        RecordsPageResponse response = recordsService.getRecords(page, size, search);
        return ResponseEntity.ok(response);
    }
}
