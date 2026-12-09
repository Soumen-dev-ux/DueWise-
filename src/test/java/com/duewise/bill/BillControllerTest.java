
package com.duewise.bill;

import com.duewise.bill.dto.BillResponse;
import com.duewise.bill.dto.CreateBillRequest;
import com.duewise.bill.dto.UpdateBillRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BillController.class)
class BillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BillService billService;

    private BillResponse sampleResponse() {
        return new BillResponse(
                1L,
                "Electricity",
                new BigDecimal("1250.50"),
                LocalDate.of(2026, 12, 20),
                "Utilities",
                false,
                Instant.parse("2026-12-01T10:00:00Z")
        );
    }

    @Test
    void createBillShouldReturn201() throws Exception {
        when(billService.create(any(CreateBillRequest.class)))
                .thenReturn(sampleResponse());

        String request = """
                {
                  "title": "Electricity",
                  "amount": 1250.50,
                  "dueDate": "2026-12-20",
                  "category": "Utilities"
                }
                """;

        mockMvc.perform(post("/api/v1/bills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Electricity"))
                .andExpect(jsonPath("$.amount").value(1250.50))
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.endsWith("/api/v1/bills/1")
                ));

        verify(billService).create(any(CreateBillRequest.class));
    }

    @Test
    void getAllBillsShouldReturn200() throws Exception {
        when(billService.findAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/bills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Electricity"))
                .andExpect(jsonPath("$[0].paid").value(false));
    }

    @Test
    void getBillShouldReturn200() throws Exception {
        when(billService.findById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/bills/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("Utilities"));
    }

    @Test
    void updateBillShouldReturn200() throws Exception {
        when(billService.update(eq(1L), any(UpdateBillRequest.class)))
                .thenReturn(sampleResponse());

        String request = """
                {
                  "title": "Electricity",
                  "amount": 1250.50,
                  "dueDate": "2026-12-20",
                  "category": "Utilities",
                  "paid": false
                }
                """;

        mockMvc.perform(put("/api/v1/bills/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Electricity"));

        verify(billService).update(eq(1L), any(UpdateBillRequest.class));
    }

    @Test
    void deleteBillShouldReturn204() throws Exception {
        doNothing().when(billService).delete(1L);

        mockMvc.perform(delete("/api/v1/bills/1"))
                .andExpect(status().isNoContent());

        verify(billService).delete(1L);
    }

    @Test
    void invalidCreateRequestShouldReturn400() throws Exception {
        String request = """
                {
                  "title": "",
                  "amount": -10,
                  "dueDate": "2026-12-20",
                  "category": ""
                }
                """;

        mockMvc.perform(post("/api/v1/bills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(billService);
    }
}
