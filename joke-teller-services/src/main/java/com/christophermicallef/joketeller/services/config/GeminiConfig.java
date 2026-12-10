package com.christophermicallef.joketeller.services.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class GeminiConfig {

    @Value("${gemini.api-key:#{null}}")
    private String configuredApiKey;

    @Value("${ai.request-timeout:3s}")
    private Duration requestTimeout;

    @Bean
    public Client geminiClient() {
        Client.Builder builder = Client.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(requestTimeout.toMillis()))
                        .build());
        if (configuredApiKey != null && !configuredApiKey.isBlank()) {
            builder.apiKey(configuredApiKey);
        }
        return builder.build();
    }
}
