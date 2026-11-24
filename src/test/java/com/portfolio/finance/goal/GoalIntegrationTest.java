package com.portfolio.finance.goal;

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
 * This test uses the real clock, so it avoids asserting on things that depend on today's date
 * (daysLeft, monthly saving). The deadline is far in the future to keep the status stable.
 * Date-dependent rules are covered by GoalProgressTest and GoalServiceTest with a fixed clock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class GoalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("goal follows the account balance, and the account cannot be deleted while it has goals")
    void fullLifecycle() throws Exception {
        long accountId = idFrom(mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Goal Test", "type": "SAVINGS", "initialBalance": 300.00 }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());

        long goalId = idFrom(mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Far future", "targetAmount": 1200.00,
                                  "deadline": "2099-12-31", "accountId": %d }
                                """.formatted(accountId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progress.savedAmount").value(300.00))
                .andExpect(jsonPath("$.progress.remainingAmount").value(900.00))
                .andExpect(jsonPath("$.progress.percentage").value(25))
                .andExpect(jsonPath("$.progress.status").value("IN_PROGRESS"))
                .andReturn().getResponse().getContentAsString());

        mockMvc.perform(get("/api/goals").param("accountId", String.valueOf(accountId)))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Far future"));

        mockMvc.perform(delete("/api/accounts/{id}", accountId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Account 'Goal Test' has goals and cannot be deleted"));

        mockMvc.perform(delete("/api/goals/{id}", goalId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/accounts/{id}", accountId)).andExpect(status().isNoContent());
    }

    private static long idFrom(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
