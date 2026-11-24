package com.portfolio.finance.account;

import com.portfolio.finance.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Whole application + real PostgreSQL. Requires Docker. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AccountIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("lists the seeded accounts")
    void listsSeededAccounts() throws Exception {
        mockMvc.perform(get("/api/accounts").param("type", "SAVINGS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Emergency Fund"))
                .andExpect(jsonPath("$.content[0].initialBalance").value(10000.00))
                .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("calculates the current balance from the seeded transactions")
    void calculatesCurrentBalance() throws Exception {
        // Wallet: 150.00 initial - 64.00 (cinema) - 45.90 (street market) = 40.10
        mockMvc.perform(get("/api/accounts").param("type", "WALLET"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Wallet"))
                .andExpect(jsonPath("$.content[0].initialBalance").value(150.00))
                .andExpect(jsonPath("$.content[0].currentBalance").value(40.10));
    }

    @Test
    @DisplayName("stores and returns the exact balance, and blocks duplicate names")
    void createsAndRejectsDuplicate() throws Exception {
        String json = """
                { "name": "Investments", "type": "SAVINGS", "initialBalance": 0.10 }
                """;

        mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.initialBalance").value(0.10));

        mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content(json.replace("Investments", "investments")))
                .andExpect(status().isConflict());
    }
}
