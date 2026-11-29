package com.portfolio.finance.shared;

import com.portfolio.finance.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The same errors, asked for in Portuguese with the Accept-Language header.
 *
 * Requests WITHOUT the header (every other test in the project) must keep answering in English,
 * so those tests are the proof that English did not change.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LocalizationIntegrationTest {

    private static final String PORTUGUESE = "pt-BR";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("validation errors are translated, including the {max} value from the annotation")
    void validationInPortuguese() throws Exception {
        String tooLong = "x".repeat(121);

        mockMvc.perform(post("/api/transactions")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, PORTUGUESE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "description": "%s", "amount": -5 }
                                """.formatted(tooLong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.detail").value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.errors.description").value("deve ter no máximo 120 caracteres"))
                .andExpect(jsonPath("$.errors.amount").value("deve ser maior que zero"))
                .andExpect(jsonPath("$.errors.date").value("é um campo obrigatório (aaaa-MM-dd)"))
                .andExpect(jsonPath("$.errors.accountId").value("é um campo obrigatório"));
    }

    @Test
    @DisplayName("not found translates the resource name too: 'Conta', not 'Account'")
    void notFoundInPortuguese() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}", 999999).header(HttpHeaders.ACCEPT_LANGUAGE, PORTUGUESE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Conta com id 999999 não encontrada"));
    }

    @Test
    @DisplayName("business rules are translated, including the category type inside the sentence")
    void businessRuleInPortuguese() throws Exception {
        String body = """
                { "name": "I18n Duplicate", "type": "EXPENSE" }
                """;
        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/categories")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, PORTUGUESE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"))
                .andExpect(jsonPath("$.detail").value("Já existe uma categoria de despesa chamada 'I18n Duplicate'"));
    }

    @Test
    @DisplayName("Spring's own errors are translated too: invalid query parameter and invalid enum")
    void springErrorsInPortuguese() throws Exception {
        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "2026-13")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, PORTUGUESE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Parâmetro inválido"))
                .andExpect(jsonPath("$.detail").value("Valor '2026-13' inválido para 'month'"));

        mockMvc.perform(post("/api/categories")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, PORTUGUESE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Anything", "type": "FOO" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type").value("deve ser um destes: INCOME, EXPENSE"));
    }

    @Test
    @DisplayName("'pt' alone is Portuguese; an unsupported language falls back to English")
    void languageMatching() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}", 999999).header(HttpHeaders.ACCEPT_LANGUAGE, "pt"))
                .andExpect(jsonPath("$.detail").value("Conta com id 999999 não encontrada"));

        mockMvc.perform(get("/api/accounts/{id}", 999999).header(HttpHeaders.ACCEPT_LANGUAGE, "fr-FR"))
                .andExpect(jsonPath("$.detail").value("Account with id 999999 not found"));

        // Browsers send a preference list: the first supported language wins.
        mockMvc.perform(get("/api/accounts/{id}", 999999)
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "fr-FR,fr;q=0.9,pt-BR;q=0.8,en;q=0.7"))
                .andExpect(jsonPath("$.detail").value("Conta com id 999999 não encontrada"));
    }
}
