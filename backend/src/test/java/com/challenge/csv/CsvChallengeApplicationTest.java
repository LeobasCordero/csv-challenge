package com.challenge.csv;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit test for CsvChallengeApplication.
 */
class CsvChallengeApplicationTest {

    @Test
    void testApplicationInstantiation() {
        CsvChallengeApplication app = new CsvChallengeApplication();
        assertNotNull(app);
    }
}
