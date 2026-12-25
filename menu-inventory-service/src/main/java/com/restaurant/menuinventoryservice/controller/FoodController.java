package com.restaurant.menuinventoryservice.controller;

import com.restaurant.menuinventoryservice.dto.FoodRequest;
import com.restaurant.menuinventoryservice.dto.FoodResponse;
import com.restaurant.menuinventoryservice.dto.PageResponse;
import com.restaurant.menuinventoryservice.service.FoodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodService service;

    public FoodController(FoodService service) { this.service = service; }

    @GetMapping
    public PageResponse<FoodResponse> search(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) Boolean available,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return service.search(name, categoryId, available, page, size);
    }

    @GetMapping("/{id}")
    public FoodResponse get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodResponse create(@Valid @RequestBody FoodRequest request) { return service.create(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public FoodResponse update(@PathVariable Long id, @Valid @RequestBody FoodRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('ADMIN','KITCHEN')")
    public FoodResponse availability(@PathVariable Long id, @RequestParam boolean available) {
        return service.setAvailability(id, available);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}