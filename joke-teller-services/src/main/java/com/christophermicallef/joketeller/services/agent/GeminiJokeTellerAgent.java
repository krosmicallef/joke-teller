package com.christophermicallef.joketeller.services.agent;

import com.christophermicallef.joketeller.services.entity.JokeAgentSource;
import com.google.genai.Client;
import com.google.genai.errors.ServerException;
import com.google.genai.types.GenerateContentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class GeminiJokeTellerAgent implements JokeTellerAgent {

    private static final Logger log = LoggerFactory.getLogger(GeminiJokeTellerAgent.class);
    private static final String MODEL = "gemini-3.8-flash";
    private static final String FALLBACK_MODEL = "gemini-3.6-flash";
    private static final String SYSTEM_PROMPT = """
            You are Jack, an upbeat stand-up comedian agent.
            Your only job is to tell short, original, family-friendly jokes.
            Keep jokes to 1-4 sentences and stay in character.
            If the user does not provide a topic or audience, choose one that fits their request.
            """;

    private final Client client;

    public GeminiJokeTellerAgent(Client geminiClient) {
        this.client = geminiClient;
    }

    @Override
    public JokeAgentSource source() {
        return JokeAgentSource.GEMINI;
    }

    @Override
    public String tellJoke(String userMessage) {
        log.info("Called [tellJoke: {}]", userMessage);
        String prompt = SYSTEM_PROMPT + "\nUser request: " + userMessage;
        GenerateContentResponse response;
        try {
            response = client.models.generateContent(MODEL, prompt, null);
        } catch (ServerException exception) {
            if (exception.code() != 503) {
                throw exception;
            }
            log.warn("Gemini model {} returned 503; retrying with fallback model {}", MODEL, FALLBACK_MODEL);
            response = client.models.generateContent(FALLBACK_MODEL, prompt, null);
        }
        String text = response.text();
        return text == null || text.isBlank()
                ? "I'm drawing a blank - ask me again!"
                : text;
    }
}
