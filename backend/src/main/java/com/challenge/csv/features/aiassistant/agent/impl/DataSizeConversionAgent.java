package com.challenge.csv.features.aiassistant.agent.impl;

import com.challenge.csv.features.aiassistant.agent.AiAgent;
import com.challenge.csv.features.aiassistant.dto.DataAnalystResponseDto;
import com.challenge.csv.features.aiassistant.model.LanguageEnum;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.P;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Specialized AI Agent for dataset volume and file size conversions (MB/GB/KB <-> record counts).
 */
@Component
@Order(20)
public class DataSizeConversionAgent implements AiAgent {

    private static final String ROLE = "Senior Data Analyst / Analista de Datos";
    public static final String CATEGORY = "DATA_SIZE_CONVERSION";

    private static final Pattern SIZE_CONVERSION_PATTERN = Pattern.compile("(\\d+)\\s*(mb|gb|kb)", Pattern.CASE_INSENSITIVE);
    private static final Pattern RECORD_COUNT_CONVERSION_PATTERN = Pattern.compile("(\\d+)\\s*(?:registros|records)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SIZE_UNITS_PATTERN = Pattern.compile("\\b(?:mb|gb|kb)\\b|equivalen", Pattern.CASE_INSENSITIVE);

    @Override
    public boolean supports(String prompt, String lowerPrompt) {
        return SIZE_UNITS_PATTERN.matcher(lowerPrompt).find();
    }

    @Override
    public String getCategoryName() {
        return CATEGORY;
    }

    @Override
    public DataAnalystResponseDto process(String prompt, LanguageEnum lang, boolean isSpanish) {
        Matcher sizeMatcher = SIZE_CONVERSION_PATTERN.matcher(prompt);
        Matcher recordMatcher = RECORD_COUNT_CONVERSION_PATTERN.matcher(prompt);
        Double numericResult;
        String chosen;

        if (sizeMatcher.find()) {
            double amount = Double.parseDouble(sizeMatcher.group(1));
            String unit = sizeMatcher.group(2).toUpperCase();
            long estimatedRecords = convertSizeToRecords(amount, unit);
            numericResult = (double) estimatedRecords;

            if (isSpanish) {
                chosen = String.format("Como Analista de Datos, calculo que %.0f %s equivalen a aproximadamente %,d registros de datos (asumiendo ~180 bytes por registro en CSV/TXT).", amount, unit, estimatedRecords);
            } else {
                chosen = String.format("As Senior Data Analyst, I calculate that %.0f %s corresponds to approximately %,d data records (assuming ~180 bytes per row).", amount, unit, estimatedRecords);
            }
        } else if (recordMatcher.find()) {
            double records = Double.parseDouble(recordMatcher.group(1));
            double sizeMb = convertRecordsToMb(records);
            numericResult = sizeMb;

            if (isSpanish) {
                chosen = String.format("Como Analista de Datos, calculo que %,.0f registros equivalen a aproximadamente %.2f MB de espacio en archivo CSV/TXT.", records, sizeMb);
            } else {
                chosen = String.format("As Senior Data Analyst, I calculate that %,.0f records equal approximately %.2f MB of dataset storage.", records, sizeMb);
            }
        } else {
            numericResult = 582542.0;
            if (isSpanish) {
                chosen = "Como Analista de Datos, 100 MB equivalen aproximadamente a 582,542 registros (con promedio de 180 bytes/registro).";
            } else {
                chosen = "As Senior Data Analyst, 100 MB is approximately equivalent to 582,542 records (180 bytes/row avg).";
            }
        }

        List<String> suggestions = isSpanish
                ? List.of("¿Cuántos registros equivalen a 100 MB?", "¿A cuántos MB equivalen 500,000 registros?", "¿Cuál es el promedio de sueldo de los usuarios?")
                : List.of("How many records equal 100 MB?", "How many MB is 500,000 records?", "What is the average account balance?");

        return new DataAnalystResponseDto(ROLE, CATEGORY, numericResult, chosen, 0.98, suggestions, LocalDateTime.now());
    }

    @Tool("Converts a file size (in GB, MB, or KB) to estimated record/row counts in the database CSV dataset.")
    public long convertSizeToRecords(
            @P("The numeric amount/size to convert") double amount,
            @P("The size unit, must be one of: GB, MB, KB") String unit) {
        double bytes;
        switch (unit.toUpperCase()) {
            case "GB":
                bytes = amount * 1024.0 * 1024.0 * 1024.0;
                break;
            case "KB":
                bytes = amount * 1024.0;
                break;
            case "MB":
            default:
                bytes = amount * 1024.0 * 1024.0;
                break;
        }
        return Math.round(bytes / 180.0);
    }

    @Tool("Converts a record/row count to estimated file size in Megabytes (MB) for the database CSV dataset.")
    public double convertRecordsToMb(
            @P("The number of records/rows to convert") double records) {
        double bytes = records * 180.0;
        return bytes / (1024.0 * 1024.0);
    }
}
