package com.portfolio.finance.report;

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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Whole application + real PostgreSQL. Requires Docker.
 *
 * Other integration tests add transactions to the seeded months, so this test uses its own
 * accounts, its own categories and a month nobody else touches (March 2099). That way the
 * expected totals are exact, and the SUM / GROUP BY query really runs on PostgreSQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("sums the month's transactions per category, by account or for all accounts")
    void monthlyReport() throws Exception {
        long checking = createAccount("Report Checking");
        long wallet = createAccount("Report Wallet");
        long pay = createCategory("Report Pay", "INCOME");
        long food = createCategory("Report Food", "EXPENSE");
        long fun = createCategory("Report Fun", "EXPENSE");

        createTransaction("Pay", "3000.00", "2099-03-05", checking, pay);
        createTransaction("Market", "450.00", "2099-03-10", checking, food);
        createTransaction("Bakery", "50.00", "2099-03-31", wallet, food);   // last day counts
        createTransaction("Movies", "100.00", "2099-03-15", wallet, fun);
        createTransaction("April", "999.00", "2099-04-01", checking, food); // next month: ignored

        // All accounts: food = 450 + 50 = 500, fun = 100, expenses = 600
        mockMvc.perform(get("/api/reports/monthly").param("month", "2099-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account").doesNotExist())
                .andExpect(jsonPath("$.totalIncome").value(3000.00))
                .andExpect(jsonPath("$.totalExpense").value(600.00))
                .andExpect(jsonPath("$.balance").value(2400.00))
                .andExpect(jsonPath("$.expenses", hasSize(2)))
                .andExpect(jsonPath("$.expenses[0].category.name").value("Report Food"))
                .andExpect(jsonPath("$.expenses[0].total").value(500.00))
                .andExpect(jsonPath("$.expenses[0].percentage").value(83))
                .andExpect(jsonPath("$.expenses[1].category.name").value("Report Fun"))
                .andExpect(jsonPath("$.expenses[1].percentage").value(17));

        // Only the wallet: no income, food = 50, fun = 100
        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "2099-03")
                        .param("accountId", String.valueOf(wallet)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account.name").value("Report Wallet"))
                .andExpect(jsonPath("$.totalIncome").value(0.00))
                .andExpect(jsonPath("$.balance").value(-150.00))
                .andExpect(jsonPath("$.income", hasSize(0)))
                .andExpect(jsonPath("$.expenses[0].category.name").value("Report Fun"));
    }

    @Test
    @DisplayName("returns 404 for an unknown account")
    void unknownAccount() throws Exception {
        mockMvc.perform(get("/api/reports/monthly").param("accountId", "999999"))
                .andExpect(status().isNotFound());
    }

    // ---------- helpers ----------

    private long createAccount(String name) throws Exception {
        return create("/api/accounts", """
                { "name": "%s", "type": "CHECKING", "initialBalance": 0 }
                """.formatted(name));
    }

    private long createCategory(String name, String type) throws Exception {
        return create("/api/categories", """
                { "name": "%s", "type": "%s" }
                """.formatted(name, type));
    }

    private void createTransaction(String description, String amount, String date, long accountId, long categoryId)
            throws Exception {
        create("/api/transactions", """
                { "description": "%s", "amount": %s, "date": "%s", "accountId": %d, "categoryId": %d }
                """.formatted(description, amount, date, accountId, categoryId));
    }

    private long create(String url, String body) throws Exception {
        String json = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
