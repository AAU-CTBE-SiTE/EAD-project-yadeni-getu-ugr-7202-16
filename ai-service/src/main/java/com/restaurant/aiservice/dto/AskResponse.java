package com.restaurant.aiservice.dto;

import java.util.List;

public record AskResponse(String answer, List<ToolCallLog> toolCalls, String model, long totalMillis) {}