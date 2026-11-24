package com.portfolio.finance.account;

import com.portfolio.finance.account.dto.AccountRequest;
import com.portfolio.finance.account.dto.AccountResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService service;

    @Test
    @DisplayName("valid POST returns 201 with the balance as a JSON number")
    void createsSuccessfully() throws Exception {
        when(service.create(any(AccountRequest.class))).thenReturn(new AccountResponse(
                5L, "Nubank", AccountType.CHECKING, new BigDecimal("1234.56"), new BigDecimal("1234.56"),
                Instant.now()));

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Nubank", "type": "CHECKING", "initialBalance": 1234.56 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/accounts/5"))
                .andExpect(jsonPath("$.initialBalance").value(1234.56));
    }

    @Test
    @DisplayName("rejects a balance with more than 2 decimal places")
    void rejectsTooManyDecimals() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Nubank", "type": "CHECKING", "initialBalance": 10.555 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.initialBalance").value("must have at most 2 decimal places"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("invalid POST returns 400 with the error for each field")
    void validatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.type").exists())
                .andExpect(jsonPath("$.errors.initialBalance").exists());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("unknown account type returns the accepted values")
    void rejectsInvalidType() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Nubank", "type": "CREDIT", "initialBalance": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type").value("must be one of: CHECKING, SAVINGS, WALLET"));
    }
}
