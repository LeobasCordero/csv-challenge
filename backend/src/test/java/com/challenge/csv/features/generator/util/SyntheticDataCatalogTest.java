package com.challenge.csv.features.generator.util;

import com.challenge.csv.features.generator.model.Gender;
import com.challenge.csv.features.generator.model.RecordStatus;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyntheticDataCatalogTest {

    private final Random random = new Random();

    @Test
    void shouldProvideAtLeastTenNamesAndSurnames() {
        assertTrue(SyntheticDataCatalog.FIRST_NAMES.size() >= 10);
        assertTrue(SyntheticDataCatalog.LAST_NAMES.size() >= 10);
    }

    @Test
    void shouldProvideAtLeastThreeCountriesAndDomains() {
        assertTrue(SyntheticDataCatalog.COUNTRIES.size() >= 3);
        assertTrue(SyntheticDataCatalog.EMAIL_DOMAINS.size() >= 3);
    }

    @Test
    void shouldGetRandomCatalogValues() {
        assertNotNull(SyntheticDataCatalog.getRandomFirstName(random));
        assertNotNull(SyntheticDataCatalog.getRandomLastName(random));
        assertNotNull(SyntheticDataCatalog.getRandomCountry(random));
        assertNotNull(SyntheticDataCatalog.getRandomEmailDomain(random));

        Gender gender = SyntheticDataCatalog.getRandomGender(random);
        assertNotNull(gender);

        RecordStatus status = SyntheticDataCatalog.getRandomStatus(random);
        assertNotNull(status);
    }
}
