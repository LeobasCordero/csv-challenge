package com.challenge.csv.features.generator.controller;

import com.challenge.csv.features.generator.dto.GenerationRequest;
import com.challenge.csv.features.generator.dto.JobResponse;
import com.challenge.csv.features.generator.service.GeneratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for dataset generation operations.
 */
@RestController
@RequestMapping("/api/v1/generator")
public class GeneratorController {

    private final GeneratorService generatorService;

    public GeneratorController(GeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    /**
     * Triggers dynamic background dataset generation.
     *
     * @param request configuration details (target size, invalid percentage, format)
     * @return Accepted 202 HTTP response with job ID
     */
    @PostMapping("/generate")
    public ResponseEntity<JobResponse> generateDataset(@Valid @RequestBody GenerationRequest request) {
        JobResponse response = generatorService.generateDataset(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    /**
     * Retrieves list of generated files available in storage.
     *
     * @return list of file names
     */
    @GetMapping("/files")
    public ResponseEntity<List<String>> getAvailableFiles() {
        return ResponseEntity.ok(generatorService.getAvailableFiles());
    }

    /**
     * Cleans up all generated CSV and TXT files from storage.
     *
     * @return summary with count of deleted files
     */
    @DeleteMapping("/files")
    public ResponseEntity<Map<String, Object>> cleanStorageFiles() {
        int deletedCount = generatorService.cleanStorageFiles();
        return ResponseEntity.ok(Map.of(
                "deletedCount", deletedCount,
                "message", "Successfully deleted " + deletedCount + " dataset files."
        ));
    }
}
