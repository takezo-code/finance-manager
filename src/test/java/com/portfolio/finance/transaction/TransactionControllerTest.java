package com.portfolio.finance.transaction;

import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.transaction.dto.TransactionFilter;
import com.portfolio.finance.transaction.dto.TransactionRequest;
import com.portfolio.finance.transaction.dto.TransactionResponse;
import com.portfolio.finance.transaction.dto.TransactionResponse.Reference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService service;

    @Test
    @DisplayName("valid POST returns 201 with account and category references")
    void createsSuccessfully() throws Exception {
        when(service.create(any(TransactionRequest.class))).thenReturn(new TransactionResponse(
                7L, "Supermarket", new BigDecimal("99.90"), LocalDate.of(2026, 11, 20), CategoryType.EXPENSE,
                new Reference(1L, "Main Checking"), new Reference(3L, "Groceries"), Instant.now()));

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "Supermarket", "amount": 99.90, "date": "2026-11-20",
                                  "accountId": 1, "categoryId": 3 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2026-11-20"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.account.name").value("Main Checking"))
                .andExpect(jsonPath("$.category.id").value(3));
    }

    @Test
    @DisplayName("rejects zero amount and missing references")
    void validatesFields() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "Test", "amount": 0, "date": "2026-11-20" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("must be greater than zero"))
                .andExpect(jsonPath("$.errors.accountId").value("is required"))
                .andExpect(jsonPath("$.errors.categoryId").value("is required"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("rejects a negative amount: the type comes from the category, not the sign")
    void rejectsNegativeAmount() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "Test", "amount": -50, "date": "2026-11-20",
                                  "accountId": 1, "categoryId": 3 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("must be greater than zero"));
    }

    @Test
    @DisplayName("reads the filters from the query string")
    void bindsFilters() throws Exception {
        when(service.list(any(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/api/transactions")
                        .param("accountId", "1")
                        .param("type", "EXPENSE")
                        .param("from", "2026-11-01")
                        .param("to", "2026-11-30"))
                .andExpect(status().isOk());

        ArgumentCaptor<TransactionFilter> filter = ArgumentCaptor.forClass(TransactionFilter.class);
        verify(service).list(filter.capture(), any(Pageable.class));
        assertThat(filter.getValue()).isEqualTo(new TransactionFilter(
                1L, null, CategoryType.EXPENSE, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));
    }

    @Test
    @DisplayName("rejects a date that is not yyyy-MM-dd")
    void rejectsBadDateFormat() throws Exception {
        mockMvc.perform(get("/api/transactions").param("from", "01/11/2026"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
