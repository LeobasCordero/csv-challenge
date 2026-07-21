package com.challenge.csv.features.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvSanitizerUtilsTest {

    @Test
    void shouldReturnNullForNullOrBlankLine() {
        assertNull(CsvSanitizerUtils.sanitizeRowForPostgres(null));
        assertNull(CsvSanitizerUtils.sanitizeRowForPostgres(""));
        assertNull(CsvSanitizerUtils.sanitizeRowForPostgres("   "));
    }

    @Test
    void shouldSanitizeValidRow() {
        String input = "id1,user1,John,Doe,Smith,user1@test.com,25,M,+123,US,NY,TAX1,100.50,ACTIVE,2026-01-01T00:00:00Z";
        String result = CsvSanitizerUtils.sanitizeRowForPostgres(input);

        assertNotNull(result);
        String[] tokens = result.split(",", -1);
        assertEquals(15, tokens.length);
        assertEquals("id1", tokens[0]);
        assertEquals("user1", tokens[1]);
        assertEquals("25", tokens[6]);
    }

    @Test
    void shouldSanitizeCorruptRowWithInvalidDataTypes() {
        String input = "id2,user2,Jane,Doe,Smith,invalid-email,invalid_age,F,+123,US,LA,TAX2,invalid_bal,ACTIVE,invalid_date";
        String result = CsvSanitizerUtils.sanitizeRowForPostgres(input);

        assertNotNull(result);
        String[] tokens = result.split(",", -1);
        assertEquals(15, tokens.length);
        assertEquals("30", tokens[6]); // age fallback
        assertEquals("0.00", tokens[12]); // balance fallback
        assertNotNull(tokens[14]); // timestamp fallback
    }

    @Test
    void shouldPadShortRowWithMissingTokens() {
        String input = "id3,user3,ShortRow";
        String result = CsvSanitizerUtils.sanitizeRowForPostgres(input);

        assertNotNull(result);
        String[] tokens = result.split(",", -1);
        assertEquals(15, tokens.length);
        assertEquals("id3", tokens[0]);
    }
}
