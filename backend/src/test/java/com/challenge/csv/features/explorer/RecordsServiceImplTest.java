package com.challenge.csv.features.explorer;

import com.challenge.csv.features.explorer.dto.RecordDto;
import com.challenge.csv.features.explorer.dto.RecordsPageResponse;
import com.challenge.csv.features.explorer.service.impl.RecordsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class RecordsServiceImplTest {

    private JdbcTemplate jdbcTemplate;
    private RecordsServiceImpl recordsService;

    @BeforeEach
    void setUp() {
        jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        recordsService = new RecordsServiceImpl(jdbcTemplate);
    }

    @Test
    void testGetRecordsWithoutSearch() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(100L);

        RecordDto dummyDto = new RecordDto(1L, "user", "F", "L1", "L2", "e@m.com", 25, "M", "123", "MX", "CDMX", "TAX", BigDecimal.TEN, "VALID", LocalDateTime.now());
        when(jdbcTemplate.query(anyString(), ArgumentMatchers.<RowMapper<RecordDto>>any(), anyInt(), anyInt()))
                .thenReturn(List.of(dummyDto));

        RecordsPageResponse response = recordsService.getRecords(0, 20, null);

        assertNotNull(response);
        assertEquals(100L, response.totalElements());
        assertEquals(5, response.totalPages());
        assertEquals(1, response.content().size());
    }

    @Test
    void testGetRecordsWithSearch() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), anyString(), anyString(), anyString(), anyString())).thenReturn(1L);

        RecordDto dummyDto = new RecordDto(2L, "pedro", "Pedro", "G", "M", "p@m.com", 30, "M", "555", "US", "LA", "TAX2", BigDecimal.ONE, "VALID", LocalDateTime.now());
        when(jdbcTemplate.query(anyString(), ArgumentMatchers.<RowMapper<RecordDto>>any(), anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(List.of(dummyDto));

        RecordsPageResponse response = recordsService.getRecords(0, 20, "pedro");

        assertNotNull(response);
        assertEquals(1L, response.totalElements());
        assertEquals(1, response.totalPages());
        assertEquals(1, response.content().size());
    }

    @Test
    void testGetRecordsNegativePageAndHugeSize() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(null);
        when(jdbcTemplate.query(anyString(), ArgumentMatchers.<RowMapper<RecordDto>>any(), anyInt(), anyInt()))
                .thenReturn(List.of());

        RecordsPageResponse response = recordsService.getRecords(-5, 500, " ");

        assertNotNull(response);
        assertEquals(0, response.page());
        assertEquals(100, response.size());
        assertEquals(0L, response.totalElements());
    }
}
