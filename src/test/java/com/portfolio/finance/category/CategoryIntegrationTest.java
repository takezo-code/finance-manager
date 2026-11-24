package com.portfolio.finance.category;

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

/**
 * Integration test: whole application + real PostgreSQL (Testcontainers) + Flyway migrations.
 * Ensures controller, service, JPA, database and migrations work together.
 * Requires Docker to be running.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CategoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("lists seeded categories filtered by type")
    void listsSeededCategories() throws Exception {
        mockMvc.perform(get("/api/categories").param("type", "INCOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("INCOME"))
                .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("rejects a duplicate category name, ignoring case")
    void rejectsDuplicateName() throws Exception {
        String json = """
                { "name": "Subscriptions", "type": "EXPENSE" }
                """;

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content(json.replace("Subscriptions", "SUBSCRIPTIONS")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business rule violated"));
    }
}
