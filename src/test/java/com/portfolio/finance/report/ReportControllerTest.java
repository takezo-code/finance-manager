package com.portfolio.finance.report;

import com.portfolio.finance.category.CategoryType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService service;

    @Test
    @DisplayName("converts ?month=2026-11 into a YearMonth and returns the report as JSON")
    void returnsReport() throws Exception {
        YearMonth november = YearMonth.of(2026, 11);
        when(service.monthly(november, null)).thenReturn(MonthlyReport.calculate(november, null, List.of(
                new CategoryTotal(1L, "Salary", CategoryType.INCOME, new BigDecimal("6000.00")),
                new CategoryTotal(4L, "Housing", CategoryType.EXPENSE, new BigDecimal("2200.00")))));

        mockMvc.perform(get("/api/reports/monthly").param("month", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-11"))
                .andExpect(jsonPath("$.from").value("2026-11-01"))
                .andExpect(jsonPath("$.to").value("2026-11-30"))
                .andExpect(jsonPath("$.balance").value(3800.00))
                .andExpect(jsonPath("$.income[0].category.name").value("Salary"))
                .andExpect(jsonPath("$.expenses[0].percentage").value(100));
    }

    @Test
    @DisplayName("an invalid month is a 400 and never reaches the service")
    void invalidMonth() throws Exception {
        mockMvc.perform(get("/api/reports/monthly").param("month", "2026-13"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
