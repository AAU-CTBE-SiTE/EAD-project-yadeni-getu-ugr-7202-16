package com.restaurant.authuserservice.dto;

public record LoginResponse(String token, String tokenType, long expiresInSeconds, UserResponse user) {}