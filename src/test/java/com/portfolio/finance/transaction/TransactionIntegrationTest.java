package com.portfolio.finance.transaction;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.finance.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Whole application + real PostgreSQL. Requires Docker.
 *
 * Tests that change data create their own account, so they do not affect
 * the seeded data other tests rely on.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("filters the seeded transactions by type and period")
    void filtersSeededTransactions() throws Exception {
        // November 2026 expenses in the seed: rent, supermarket, street market, bus pass, concert
        mockMvc.perform(get("/api/transactions")
                        .param("type", "EXPENSE")
                        .param("from", "2026-11-01")
                        .param("to", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].date").value("2026-11-16")); // newest first
    }

    @Test
    @DisplayName("transactions change the account balance and protect it from deletion")
    void fullLifecycle() throws Exception {
        long accountId = createAccount("Lifecycle Test", "100.00");
        long salaryId = firstCategoryId("INCOME");
        long groceriesId = firstCategoryId("EXPENSE");

        createTransaction("Payment", "50.00", accountId, salaryId);
        long expenseId = createTransaction("Market", "30.25", accountId, groceriesId);

        // 100.00 + 50.00 - 30.25 = 119.75
        mockMvc.perform(get("/api/accounts/{id}", accountId))
                .andExpect(jsonPath("$.currentBalance").value(119.75));

        // The account has transactions: deleting it is refused
        mockMvc.perform(delete("/api/accounts/{id}", accountId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Account 'Lifecycle Test' has transactions and cannot be deleted"));

        // Deleting a transaction updates the balance: 100.00 + 50.00 = 150.00
        mockMvc.perform(delete("/api/transactions/{id}", expenseId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/accounts/{id}", accountId))
                .andExpect(jsonPath("$.currentBalance").value(150.00));
    }

    @Test
    @DisplayName("returns 404 when the account referenced by the transaction does not exist")
    void unknownAccount() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "Ghost", "amount": 10, "date": "2026-11-20",
                                  "accountId": 999999, "categoryId": 1 }
                                """))
                .andExpect(status().isNotFound());
    }

    // ---------- helpers ----------

    private long createAccount(String name, String initialBalance) throws Exception {
        String body = """
                { "name": "%s", "type": "CHECKING", "initialBalance": %s }
                """.formatted(name, initialBalance);
        return idFrom(mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
    }

    private long createTransaction(String description, String amount, long accountId, long categoryId)
            throws Exception {
        String body = """
                { "description": "%s", "amount": %s, "date": "2026-11-20",
                  "accountId": %d, "categoryId": %d }
                """.formatted(description, amount, accountId, categoryId);
        return idFrom(mockMvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
    }

    private long firstCategoryId(String type) throws Exception {
        String json = mockMvc.perform(get("/api/categories").param("type", type).param("size", "1"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.content[0].id")).longValue();
    }

    private static long idFrom(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
