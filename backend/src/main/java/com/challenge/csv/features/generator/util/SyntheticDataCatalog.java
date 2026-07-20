package com.challenge.csv.features.generator.util;

import com.challenge.csv.features.generator.model.Gender;
import com.challenge.csv.features.generator.model.RecordStatus;

import java.util.List;
import java.util.Random;

/**
 * Data catalog provider for synthetic record generation containing names, countries, and domains.
 */
public final class SyntheticDataCatalog {

    public static final List<String> FIRST_NAMES = List.of(
            "Alex", "Carlos", "Elena", "Sofia", "John", "Maria",
            "David", "Ana", "Lucas", "Isabella", "Mateo", "Emma"
    );

    public static final List<String> LAST_NAMES = List.of(
            "Garcia", "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez",
            "Perez", "Sanchez", "Ramirez", "Torres", "Smith", "Johnson"
    );

    public static final List<String> COUNTRIES = List.of(
            "USA", "MEX", "CAN", "ESP", "COL"
    );

    public static final List<String> EMAIL_DOMAINS = List.of(
            "example.com", "mail.org", "test.net", "company.io"
    );

    private SyntheticDataCatalog() {
        // Private constructor for utility class
    }

    public static String getRandomFirstName(Random random) {
        return FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
    }

    public static String getRandomLastName(Random random) {
        return LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));
    }

    public static String getRandomCountry(Random random) {
        return COUNTRIES.get(random.nextInt(COUNTRIES.size()));
    }

    public static String getRandomEmailDomain(Random random) {
        return EMAIL_DOMAINS.get(random.nextInt(EMAIL_DOMAINS.size()));
    }

    public static Gender getRandomGender(Random random) {
        Gender[] values = Gender.values();
        return values[random.nextInt(values.length)];
    }

    public static RecordStatus getRandomStatus(Random random) {
        RecordStatus[] values = RecordStatus.values();
        return values[random.nextInt(values.length)];
    }
}
