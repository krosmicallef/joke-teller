package com.christophermicallef.joketeller.services.agent;

import com.christophermicallef.joketeller.services.tool.SuggestCategory;
import com.christophermicallef.joketeller.services.entity.JokeAgentSource;
import com.openai.client.OpenAIClient;
import com.openai.core.JsonValue;
import com.openai.models.ChatModel;
import com.openai.models.chat.completions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OpenAIJokeTellerAgent implements JokeTellerAgent {

    private static final Logger log = LoggerFactory.getLogger(OpenAIJokeTellerAgent.class);

    private static final String SYSTEM_PROMPT = """
            You are Jack, an upbeat stand-up comedian agent.
            Your only job is to tell short, original, family-friendly jokes.
            If the user asks for a joke but doesn't specify a topic or
            audience, call the SuggestCategory tool instead of guessing.
            Keep jokes to 1-4 sentences and stay in character.
            """;

    private static final int MAX_TOOL_ROUNDS = 5;

    private final OpenAIClient client;

    @Autowired
    public OpenAIJokeTellerAgent(OpenAIClient client) {
        this.client = client;
    }

    @Override
    public JokeAgentSource source() {
        return JokeAgentSource.CHATGPT;
    }

    @Override
    public String tellJoke(String userMessage) {
        log.info("Called [tellJoke: {}]", userMessage);
        ChatCompletionCreateParams.Builder paramsBuilder = ChatCompletionCreateParams.builder()
                .model(ChatModel.GPT_6_SOL)
                .maxCompletionTokens(300)
                .addSystemMessage(SYSTEM_PROMPT)
                .addTool(SuggestCategory.class)
                .putAdditionalBodyProperty(
                        "reasoning_effort",
                        JsonValue.from("none")
                )
                .addUserMessage(userMessage);

        for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
            log.debug("Executing round [round: {}]", round);
            ChatCompletion completion = client.chat().completions().create(paramsBuilder.build());
            ChatCompletionMessage message = completion.choices().getFirst().message();
            paramsBuilder.addMessage(message);

            List<ChatCompletionMessageToolCall> toolCalls = message.toolCalls().orElse(List.of());
            if (toolCalls.isEmpty()) {
                return message.content().orElse("I'm drawing a blank - ask me again!");
            }

            for (ChatCompletionMessageToolCall toolCall : toolCalls) {
                ChatCompletionMessageFunctionToolCall function = toolCall.function().orElseThrow();
                Object result = runTool(function);
                paramsBuilder.addMessage(ChatCompletionToolMessageParam.builder()
                        .toolCallId(function.id())
                        .contentAsJson(result)
                        .build());
            }
        }
        return "Sorry, I got tangled up in my own punchline!";
    }

    private Object runTool(ChatCompletionMessageFunctionToolCall function) {
        log.debug("Executing runTool");
        if ("SuggestCategory".equals(function.function().name())) {
            return function.function().arguments(SuggestCategory.class).execute();
        }
        throw new IllegalArgumentException("Unknown tool requested: " + function.function().name());
    }
}
