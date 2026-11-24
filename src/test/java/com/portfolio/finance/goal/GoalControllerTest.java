package com.portfolio.finance.goal;

import com.portfolio.finance.goal.dto.GoalRequest;
import com.portfolio.finance.goal.dto.GoalResponse;
import com.portfolio.finance.shared.dto.Reference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GoalController.class)
class GoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GoalService service;

    @Test
    @DisplayName("valid POST returns 201 with the progress object")
    void createsSuccessfully() throws Exception {
        var progress = new GoalProgress(new BigDecimal("1500.00"), new BigDecimal("4500.00"), 25, 96,
                new BigDecimal("1125.00"), GoalStatus.IN_PROGRESS);
        when(service.create(any(GoalRequest.class))).thenReturn(new GoalResponse(
                3L, "Laptop", new BigDecimal("6000.00"), LocalDate.of(2027, 2, 28),
                new Reference(1L, "Savings"), progress, Instant.now()));

        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Laptop", "targetAmount": 6000, "deadline": "2027-02-28", "accountId": 1 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.account.name").value("Savings"))
                .andExpect(jsonPath("$.progress.percentage").value(25))
                .andExpect(jsonPath("$.progress.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.progress.monthlySavingNeeded").value(1125.00));
    }

    @Test
    @DisplayName("rejects a zero target and missing fields")
    void validatesFields() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "", "targetAmount": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("is required"))
                .andExpect(jsonPath("$.errors.targetAmount").value("must be greater than zero"))
                .andExpect(jsonPath("$.errors.deadline").exists())
                .andExpect(jsonPath("$.errors.accountId").value("is required"));

        verifyNoInteractions(service);
    }
}
