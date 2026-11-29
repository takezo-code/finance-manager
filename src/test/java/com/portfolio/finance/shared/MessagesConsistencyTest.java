package com.portfolio.finance.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the translation files: every key in English must exist in Portuguese and vice versa.
 *
 * Without this test, forgetting a key in messages_pt.properties would not break anything visible:
 * Spring would quietly answer that message in English, and nobody would notice.
 */
class MessagesConsistencyTest {

    @Test
    @DisplayName("English and Portuguese have exactly the same message keys")
    void sameKeys() throws IOException {
        Properties english = load("messages.properties");
        Properties portuguese = load("messages_pt.properties");

        assertThat(portuguese.stringPropertyNames())
                .as("keys in messages_pt.properties")
                .containsExactlyInAnyOrderElementsOf(english.stringPropertyNames());
    }

    @Test
    @DisplayName("no translation is left empty")
    void noEmptyValues() throws IOException {
        for (String file : new String[] {"messages.properties", "messages_pt.properties"}) {
            Properties messages = load(file);
            assertThat(messages.stringPropertyNames())
                    .as("empty keys in " + file)
                    .allSatisfy(key -> assertThat(messages.getProperty(key)).as(key).isNotBlank());
        }
    }

    private static Properties load(String file) throws IOException {
        try (InputStream in = MessagesConsistencyTest.class.getClassLoader().getResourceAsStream(file)) {
            assertThat(in).as(file + " on the classpath").isNotNull();
            Properties properties = new Properties();
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return properties;
        }
    }
}
