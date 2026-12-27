package com.restaurant.aiservice.dto;

public record ToolCallLog(String tool, String arguments, boolean success, long durationMs) {}