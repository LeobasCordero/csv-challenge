package com.challenge.csv.features.explorer;

import com.challenge.csv.features.explorer.controller.RecordsController;
import com.challenge.csv.features.explorer.dto.RecordDto;
import com.challenge.csv.features.explorer.dto.RecordsPageResponse;
import com.challenge.csv.features.explorer.service.RecordsService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

class RecordsControllerTest {

    @Test
    void testGetRecords() {
        RecordsService service = Mockito.mock(RecordsService.class);
        RecordDto dto = new RecordDto(1L, "user1", "John", "Doe", "Smith", "john@example.com", 30, "M", "123456", "US", "New York", "TAX1", new BigDecimal("100.00"), "VALID", LocalDateTime.now());
        RecordsPageResponse pageResponse = new RecordsPageResponse(List.of(dto), 0, 20, 1L, 1);

        Mockito.when(service.getRecords(anyInt(), anyInt(), Mockito.nullable(String.class))).thenReturn(pageResponse);

        RecordsController controller = new RecordsController(service);
        ResponseEntity<RecordsPageResponse> response = controller.getRecords(0, 20, null);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().content().size());
    }
}
