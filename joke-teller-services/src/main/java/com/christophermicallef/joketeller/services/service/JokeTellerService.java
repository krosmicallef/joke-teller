package com.christophermicallef.joketeller.services.service;

import com.christophermicallef.joketeller.services.agent.JokeTellerAgent;
import com.christophermicallef.joketeller.services.entity.JokeHistory;
import com.christophermicallef.joketeller.services.repository.JokeHistoryRepository;
import com.openai.errors.OpenAIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

@Service
public class JokeTellerService {

    private static final Logger log = LoggerFactory.getLogger(JokeTellerService.class);

    private final JokeTellerAgent jokeTellerAgent;
    private final JokeHistoryRepository jokeHistoryRepository;

    @Autowired
    public JokeTellerService(@Qualifier("openAIJokeTellerAgent") JokeTellerAgent jokeTellerAgent,
                             JokeHistoryRepository repository) {
        this.jokeTellerAgent = jokeTellerAgent;
        this.jokeHistoryRepository = repository;
    }

    public String tellJoke(String userMessage) {
        String result;
        try {
            result = jokeTellerAgent.tellJoke(userMessage);
            saveToRepo(result);
        }
        catch (OpenAIException ex) {
            log.warn("Failed to generate joke, falling back", ex);
            result = fallbackJoke();
        }
        return result;
    }

    private void saveToRepo(String returnedJoke) {
        try {
            JokeHistory jokeHistory = new JokeHistory(returnedJoke);
            jokeHistoryRepository.save(jokeHistory);
        }
        catch (Throwable throwable) {
            log.error("Error persisting to repo. Exception swallowed. ", throwable);
        }
    }

    public Optional<JokeHistory> tellRandomJoke() {
        return jokeHistoryRepository.findRandom();
    }

    public Page<JokeHistory> findJokes(Pageable pageable) {
        return jokeHistoryRepository.findAll(pageable);
    }

    public void deleteJoke(int id) {
        JokeHistory joke = jokeHistoryRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Joke not found"));
        jokeHistoryRepository.delete(joke);
    }

    private String fallbackJoke() {
        return jokeHistoryRepository.findRandom().map(JokeHistory::getJoke).orElse("ha ha");
    }
}
