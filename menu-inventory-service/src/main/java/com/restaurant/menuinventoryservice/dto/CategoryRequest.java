package com.restaurant.menuinventoryservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(@NotBlank String name, boolean enabled) {}