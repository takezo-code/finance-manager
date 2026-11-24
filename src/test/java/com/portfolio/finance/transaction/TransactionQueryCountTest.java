package com.portfolio.finance.transaction;

import com.portfolio.finance.TestcontainersConfiguration;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proves the transaction list does not suffer from the N+1 problem.
 *
 * Hibernate statistics count every SQL statement sent to the database. The seed has 13
 * transactions spread over 3 accounts and 7 categories. Without @EntityGraph, listing them
 * would run 1 query for the transactions + 1 per account + 1 per category (~10 queries).
 * With it, account and category come in the same query.
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TransactionQueryCountTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    @DisplayName("lists transactions with account and category in a single query")
    void listUsesOneQuery() throws Exception {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        mockMvc.perform(get("/api/transactions").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(13))
                .andExpect(jsonPath("$.content[0].account.name").exists())
                .andExpect(jsonPath("$.content[0].category.name").exists());

        // 1 select with JOINs. (A count query is skipped because all rows fit on the first page.)
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
}
