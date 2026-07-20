package com.challenge.csv.features.explorer.service.impl;

import com.challenge.csv.features.explorer.dto.RecordDto;
import com.challenge.csv.features.explorer.dto.RecordsPageResponse;
import com.challenge.csv.features.explorer.service.RecordsService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation for fetching paginated CSV records via JdbcTemplate.
 */
@Service
public class RecordsServiceImpl implements RecordsService {

    private final JdbcTemplate jdbcTemplate;

    public RecordsServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RecordsPageResponse getRecords(int page, int size, String search) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int offset = safePage * safeSize;

        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase() + "%" : "";

        String countSql = hasSearch
                ? "SELECT COUNT(*) FROM csv_records WHERE LOWER(username) LIKE ? OR LOWER(email) LIKE ? OR LOWER(city) LIKE ? OR LOWER(status) LIKE ?"
                : "SELECT COUNT(*) FROM csv_records";

        Long totalElements;
        if (hasSearch) {
            totalElements = jdbcTemplate.queryForObject(countSql, Long.class, searchPattern, searchPattern, searchPattern, searchPattern);
        } else {
            totalElements = jdbcTemplate.queryForObject(countSql, Long.class);
        }
        totalElements = totalElements == null ? 0L : totalElements;

        int totalPages = (int) Math.ceil((double) totalElements / safeSize);

        String dataSql = hasSearch
                ? "SELECT id, username, first_name, father_last_name, mother_last_name, email, age, gender, phone_number, country_code, city, tax_id, account_balance, status, created_at FROM csv_records WHERE LOWER(username) LIKE ? OR LOWER(email) LIKE ? OR LOWER(city) LIKE ? OR LOWER(status) LIKE ? ORDER BY id DESC LIMIT ? OFFSET ?"
                : "SELECT id, username, first_name, father_last_name, mother_last_name, email, age, gender, phone_number, country_code, city, tax_id, account_balance, status, created_at FROM csv_records ORDER BY id DESC LIMIT ? OFFSET ?";

        List<RecordDto> content;
        if (hasSearch) {
            content = jdbcTemplate.query(dataSql, this::mapRow, searchPattern, searchPattern, searchPattern, searchPattern, safeSize, offset);
        } else {
            content = jdbcTemplate.query(dataSql, this::mapRow, safeSize, offset);
        }

        return new RecordsPageResponse(content, safePage, safeSize, totalElements, totalPages);
    }

    private RecordDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;

        return new RecordDto(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("first_name"),
                rs.getString("father_last_name"),
                rs.getString("mother_last_name"),
                rs.getString("email"),
                rs.getObject("age", Integer.class),
                rs.getString("gender"),
                rs.getString("phone_number"),
                rs.getString("country_code"),
                rs.getString("city"),
                rs.getString("tax_id"),
                rs.getBigDecimal("account_balance"),
                rs.getString("status"),
                createdAt
        );
    }
}
