package com.challenge.csv.features.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileNameUtilsTest {

    @Test
    void shouldGenerateFormattedFileName() {
        String name = FileNameUtils.generateFileName("dataset_10MB", "IN_PROGRESS", "20260720_1200", "csv");
        assertEquals("dataset_10MB_IN_PROGRESS_20260720_1200.csv", name);
    }

    @Test
    void shouldExtractExtension() {
        assertEquals("csv", FileNameUtils.getExtension("file.csv"));
        assertEquals("txt", FileNameUtils.getExtension("file.txt"));
        assertEquals("csv", FileNameUtils.getExtension("file_no_extension"));
        assertEquals("csv", FileNameUtils.getExtension(null));
    }

    @Test
    void shouldRemoveExtension() {
        assertEquals("file", FileNameUtils.removeExtension("file.csv"));
        assertEquals("my_data", FileNameUtils.removeExtension("my_data.txt"));
        assertEquals("no_ext", FileNameUtils.removeExtension("no_ext"));
        assertEquals("", FileNameUtils.removeExtension(null));
    }
}
