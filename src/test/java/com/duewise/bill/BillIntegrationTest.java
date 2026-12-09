package com.duewise.bill;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BillIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void billShouldCompleteFullCrudLifecycle() throws Exception {

        // 1. Create a bill in PostgreSQL through the API.
        String createRequest = """
                {
                  "title": "Integration Test Electricity",
                  "amount": 1500.50,
                  "dueDate": "2025-01-15",
                  "category": "Utilities"
                }
                """;

        MvcResult createResult = mockMvc.perform(
                        post("/api/v1/bills")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Integration Test Electricity"))
                .andReturn();

        JsonNode createdBill = objectMapper.readTree(
                createResult.getResponse().getContentAsString());

        long billId = createdBill.get("id").asLong();

        // 2. Retrieve the saved bill.
        mockMvc.perform(get("/api/v1/bills/{id}", billId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(billId))
                .andExpect(jsonPath("$.amount").value(1500.50));

        // 3. Update the existing bill.
        String updateRequest = """
                {
                  "title": "Updated Electricity Bill",
                  "amount": 1750.00,
                  "dueDate": "2025-01-20",
                  "category": "Utilities",
                  "paid": true
                }
                """;

        mockMvc.perform(put("/api/v1/bills/{id}", billId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Electricity Bill"))
                .andExpect(jsonPath("$.amount").value(1750.00))
                .andExpect(jsonPath("$.paid").value(true));

        // 4. Delete the bill.
        mockMvc.perform(delete("/api/v1/bills/{id}", billId))
                .andExpect(status().isNoContent());

        // 5. Confirm that the bill no longer exists.
        mockMvc.perform(get("/api/v1/bills/{id}", billId))
                .andExpect(status().isNotFound());
    }
}
