package com.challenge.csv.features.logs.dto;

/**
 * Data Transfer Object for application log entries and stream events.
 */
public record LogEntryDto(
                String id,
                String timestamp,
                String level,
                String loggerName,
                String message) {
}
