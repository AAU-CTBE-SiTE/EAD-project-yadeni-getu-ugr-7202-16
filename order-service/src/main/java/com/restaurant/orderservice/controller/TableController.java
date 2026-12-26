package com.restaurant.orderservice.controller;

import com.restaurant.orderservice.dto.TableRequest;
import com.restaurant.orderservice.dto.TableResponse;
import com.restaurant.orderservice.model.TableStatus;
import com.restaurant.orderservice.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService service;

    public TableController(TableService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER')")
    public List<TableResponse> list() { return service.findAll(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse create(@Valid @RequestBody TableRequest request) { return service.create(request); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER')")
    public TableResponse updateStatus(@PathVariable Long id, @RequestParam TableStatus status) {
        return service.updateStatus(id, status);
    }
}