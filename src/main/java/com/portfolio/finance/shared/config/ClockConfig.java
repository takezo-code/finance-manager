package com.portfolio.finance.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * The application's notion of "now", as an injectable bean.
 *
 * Code that needs today's date receives a Clock and calls LocalDate.now(clock) instead of
 * LocalDate.now(). In production it is the real system clock; in tests we pass
 * Clock.fixed(...) and "today" becomes whatever date the test needs.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
