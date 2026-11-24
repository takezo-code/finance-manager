package com.portfolio.finance.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadata shown at the top of the Swagger UI and in /v3/api-docs. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeManagerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Finance Manager API")
                        .version("v1")
                        .description("REST API for personal finance management: categories, accounts, "
                                + "transactions, goals and monthly reports."));
    }
}
