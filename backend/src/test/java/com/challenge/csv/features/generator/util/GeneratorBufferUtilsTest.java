package com.challenge.csv.features.generator.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeneratorBufferUtilsTest {

    @Test
    void shouldCalculateMinBufferForSmallDataset() {
        int buffer = GeneratorBufferUtils.calculateDynamicBufferSize(1);
        assertEquals(8192, buffer);
    }

    @Test
    void shouldCalculateMaxBufferForLargeDataset() {
        int buffer = GeneratorBufferUtils.calculateDynamicBufferSize(100);
        assertEquals(65536, buffer);
    }

    @Test
    void shouldCalculateProportionalBufferForMediumDataset() {
        int buffer = GeneratorBufferUtils.calculateDynamicBufferSize(16);
        assertEquals(16384, buffer);
    }
}
