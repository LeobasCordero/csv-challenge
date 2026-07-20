package com.challenge.csv.features.validator;

import com.challenge.csv.features.validator.chain.ValidationResult;
import com.challenge.csv.features.validator.service.ValidationService;
import com.challenge.csv.features.validator.service.impl.ValidationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorChainTest {

    private ValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new ValidationServiceImpl();
    }

    @Test
    void shouldValidateCorrectRow() {
        String validRow = "550e8400-e29b-41d4-a716-446655440000,user_1,John,Smith,Doe,john@example.com,30,MALE,+15551234567,USA,NY,TAX12345,1500.50,ACTIVE,2026-07-20T10:00:00Z";
        ValidationResult result = validationService.validateRow(validRow);

        assertTrue(result.valid());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "invalid-uuid,user_1,John,Smith,Doe,john@example.com,30,MALE,+15551234567,USA,NY,TAX12345,1500.50,ACTIVE,2026-07-20T10:00:00Z",
            "550e8400-e29b-41d4-a716-446655440000,user_1,John,Smith,Doe,invalid-email,30,MALE,+15551234567,USA,NY,TAX12345,1500.50,ACTIVE,2026-07-20T10:00:00Z",
            "550e8400-e29b-41d4-a716-446655440000,user_1,John,Smith,Doe,john@example.com,not-a-number,MALE,+15551234567,USA,NY,TAX12345,1500.50,ACTIVE,2026-07-20T10:00:00Z"
    })
    void shouldFailInvalidRows(String invalidRow) {
        ValidationResult result = validationService.validateRow(invalidRow);

        assertFalse(result.valid());
        assertNotNull(result.reason());
    }

    @ParameterizedTest
    @CsvSource({
            "550e8400-e29b-41d4-a716-446655440000, user_2, Alice, Wonder, Land, alice@domain.com, 25, FEMALE, +19998887777, USA, LA, TAX999, 250.00, ACTIVE, 2026-07-20T10:00:00Z",
            "123e4567-e89b-12d3-a456-426614174000, user_3, Bob, Builder, Tool, bob@builder.org, 45, MALE, +14443332222, CAN, TOR, TAX444, 9999.99, ACTIVE, 2026-07-20T10:00:00Z"
    })
    void shouldPassValidParameterizedRows(
            String id, String username, String firstName, String fatherLastName, String motherLastName,
            String email, String age, String gender, String phone, String country, String city,
            String taxId, String balance, String status, String createdAt
    ) {
        String row = String.join(",", id, username, firstName, fatherLastName, motherLastName, email,
                age, gender, phone, country, city, taxId, balance, status, createdAt);

        ValidationResult result = validationService.validateRow(row);
        assertTrue(result.valid());
    }
}
