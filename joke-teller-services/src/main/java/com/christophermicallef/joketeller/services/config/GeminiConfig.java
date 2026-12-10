package com.christophermicallef.joketeller.services.config;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    @Value("${gemini.api-key:#{null}}")
    private String configuredApiKey;

    @Bean
    public Client geminiClient() {
        Client.Builder builder = Client.builder();
        if (configuredApiKey != null && !configuredApiKey.isBlank()) {
            builder.apiKey(configuredApiKey);
        }
        return builder.build();
    }
}
