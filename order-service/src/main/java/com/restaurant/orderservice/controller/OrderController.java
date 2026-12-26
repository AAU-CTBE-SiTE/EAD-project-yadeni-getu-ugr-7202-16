package com.restaurant.orderservice.controller;

import com.restaurant.orderservice.dto.*;
import com.restaurant.orderservice.model.OrderStatus;
import com.restaurant.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.create(request, jwt);
    }

    @GetMapping
    public PageResponse<OrderResponse> list(@RequestParam(required = false) OrderStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @AuthenticationPrincipal Jwt jwt) {
        return service.list(status, page, size, jwt);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.get(id, jwt);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER')")
    public OrderResponse confirm(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, OrderStatus.CONFIRMED, jwt);
    }

    @PostMapping("/{id}/prepare")
    @PreAuthorize("hasAnyRole('ADMIN','KITCHEN')")
    public OrderResponse prepare(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, OrderStatus.PREPARING, jwt);
    }

    @PostMapping("/{id}/ready")
    @PreAuthorize("hasAnyRole('ADMIN','KITCHEN')")
    public OrderResponse ready(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, OrderStatus.READY, jwt);
    }

    @PostMapping("/{id}/serve")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER')")
    public OrderResponse serve(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, OrderStatus.SERVED, jwt);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CUSTOMER')")
    public OrderResponse cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, OrderStatus.CANCELLED, jwt);
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
    public PaymentResponse pay(@PathVariable Long id, @Valid @RequestBody PaymentRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.pay(id, request, jwt);
    }

    @GetMapping("/{id}/payment")
    public PaymentResponse payment(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.getPayment(id, jwt);
    }
}