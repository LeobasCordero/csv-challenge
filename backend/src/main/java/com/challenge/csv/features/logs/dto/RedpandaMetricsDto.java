package com.challenge.csv.features.logs.dto;

import java.util.List;

/**
 * Data Transfer Object for real-time Redpanda Producer and Consumer monitoring metrics.
 */
public record RedpandaMetricsDto(
        long totalProducedEvents,
        long totalConsumedEvents,
        double activeProducerRate,
        double activeConsumerRate,
        List<String> activeTopics,
        List<LogEntryDto> recentEvents
) {}
