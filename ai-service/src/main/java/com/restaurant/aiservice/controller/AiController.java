package com.restaurant.aiservice.controller;

import com.restaurant.aiservice.dto.AskRequest;
import com.restaurant.aiservice.dto.AskResponse;
import com.restaurant.aiservice.service.AssistantService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AssistantService service;

    public AiController(AssistantService service) { this.service = service; }

    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.ask(request.question(), jwt.getTokenValue());
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of("provider", "Ollama", "model", service.model());
    }
}