package com.portfolio.finance.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Which language each request is answered in.
 *
 * The client says it in the standard HTTP header "Accept-Language" (browsers send it on their own,
 * and the front-end sets it from the language switcher). Spring stores the result for the request
 * and every message lookup uses it.
 *
 * - "pt", "pt-BR" or "pt-PT" -> Portuguese
 * - "en", anything else, or no header -> English
 *
 * The explicit default matters: without it Spring would fall back to the SERVER's language,
 * and the same request would get a different answer on a Brazilian machine and on GitHub Actions.
 *
 * Implementing WebMvcConfigurer (even with no methods) makes @WebMvcTest load this class too.
 */
@Configuration
public class LocaleConfig implements WebMvcConfigurer {

    // Language only, no country: "pt", "pt-BR" and "pt-PT" all match it. Spring only does this
    // language-level matching for supported locales WITHOUT a country.
    public static final Locale PORTUGUESE = Locale.of("pt");

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(List.of(Locale.ENGLISH, PORTUGUESE));
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }
}
