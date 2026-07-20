package com.challenge.csv.features.explorer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for database explorer CSV record data.
 */
public record RecordDto(
        String id,
        String username,
        String firstName,
        String fatherLastName,
        String motherLastName,
        String email,
        Integer age,
        String gender,
        String phoneNumber,
        String countryCode,
        String city,
        String taxId,
        BigDecimal accountBalance,
        String status,
        LocalDateTime createdAt
) {}
