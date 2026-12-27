package com.restaurant.aiservice.service;

import com.restaurant.aiservice.dto.AskResponse;
import com.restaurant.aiservice.dto.ToolCallLog;
import com.restaurant.aiservice.exception.AiUnavailableException;
import com.restaurant.aiservice.tool.RestaurantTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AssistantService {

    private static final Logger logger = LoggerFactory.getLogger(AssistantService.class);

    private static final String SYSTEM_PROMPT = """
            You are the assistant of a restaurant management system.
            Always use the provided tools to get real data about the menu and orders.
            Never invent foods, prices, orders or amounts. If the tools return no data or an error, say so.
            All money amounts are in Ethiopian Birr (ETB).
            Answer briefly and clearly. When listing several items, use a short list.
            """;

    private final ChatClient chatClient;
    private final RestaurantTools tools;
    private final String model;

    public AssistantService(ChatClient.Builder builder, RestaurantTools tools,
                            @Value("${spring.ai.ollama.chat.model}") String model) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
        this.tools = tools;
        this.model = model;
    }

    public String model() { return model; }

    public AskResponse ask(String question, String token) {
        long start = System.currentTimeMillis();
        List<ToolCallLog> calls = new CopyOnWriteArrayList<>();
        try {
            String answer = chatClient.prompt()
                    .user(question)
                    .tools(tools)
                    .toolContext(Map.of("token", token, "calls", calls))
                    .call()
                    .content();
            return new AskResponse(answer, List.copyOf(calls), model, System.currentTimeMillis() - start);
        } catch (RuntimeException ex) {
            logger.error("AI request failed", ex);
            throw new AiUnavailableException(
                    "The AI model is not responding. Check that Ollama is running and the model is installed.");
        }
    }
}