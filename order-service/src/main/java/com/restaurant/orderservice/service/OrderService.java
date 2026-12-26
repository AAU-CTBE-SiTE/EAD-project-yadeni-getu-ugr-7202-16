package com.restaurant.orderservice.service;

import com.restaurant.orderservice.client.MenuClient;
import com.restaurant.orderservice.dto.*;
import com.restaurant.orderservice.exception.ResourceNotFoundException;
import com.restaurant.orderservice.model.*;
import com.restaurant.orderservice.repository.OrderRepository;
import com.restaurant.orderservice.repository.PaymentRepository;
import com.restaurant.orderservice.repository.TableRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final TableRepository tableRepository;
    private final PaymentRepository paymentRepository;
    private final MenuClient menuClient;
    private final BigDecimal taxRate;

    public OrderService(OrderRepository orderRepository, TableRepository tableRepository,
                        PaymentRepository paymentRepository, MenuClient menuClient,
                        @Value("${app.tax-rate}") BigDecimal taxRate) {
        this.orderRepository = orderRepository;
        this.tableRepository = tableRepository;
        this.paymentRepository = paymentRepository;
        this.menuClient = menuClient;
        this.taxRate = taxRate;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request, Jwt jwt) {
        RestaurantTable table = null;
        if (request.tableId() != null) {
            table = tableRepository.findById(request.tableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Table " + request.tableId() + " not found"));
            if (table.getStatus() == TableStatus.MAINTENANCE || table.getStatus() == TableStatus.RESERVED) {
                throw new IllegalStateException("Table " + table.getNumber() + " is not available");
            }
        }
        Long userId = userId(jwt);
        Order order = new Order();
        order.setCreatedBy(userId);
        order.setCustomerId("CUSTOMER".equals(role(jwt)) ? userId : request.customerId());
        order.setTable(table);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest item : request.items()) {
            FoodInfo food = menuClient.getFood(item.foodId(), jwt.getTokenValue());
            if (!food.available()) {
                throw new IllegalStateException(food.name() + " is not available");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setFoodId(food.id());
            orderItem.setFoodName(food.name());
            orderItem.setUnitPrice(food.price());
            orderItem.setQuantity(item.quantity());
            orderItem.setSubtotal(food.price().multiply(BigDecimal.valueOf(item.quantity())));
            order.addItem(orderItem);
            total = total.add(orderItem.getSubtotal());
        }
        order.setTotal(total);
        if (table != null) {
            table.setStatus(TableStatus.OCCUPIED);
        }
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> list(OrderStatus status, int page, int size, Jwt jwt) {
        Long customerFilter = "CUSTOMER".equals(role(jwt)) ? userId(jwt) : null;
        Page<Order> result = orderRepository.search(status, customerFilter,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return new PageResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id, Jwt jwt) {
        return toResponse(findVisible(id, jwt));
    }

    @Transactional
    public OrderResponse changeStatus(Long id, OrderStatus target, Jwt jwt) {
        Order order = findVisible(id, jwt);
        if (!order.getStatus().canMoveTo(target)) {
            throw new IllegalStateException("Cannot change order from " + order.getStatus() + " to " + target);
        }
        if (target == OrderStatus.CANCELLED && "CUSTOMER".equals(role(jwt))
                && order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Customers can only cancel pending orders");
        }
        order.setStatus(target);
        if (target == OrderStatus.CANCELLED && order.getTable() != null) {
            order.getTable().setStatus(TableStatus.AVAILABLE);
        }
        return toResponse(order);
    }

    @Transactional
    public PaymentResponse pay(Long id, PaymentRequest request, Jwt jwt) {
        Order order = findVisible(id, jwt);
        if (!order.getStatus().canMoveTo(OrderStatus.PAID)) {
            throw new IllegalStateException("Only served orders can be paid (current: " + order.getStatus() + ")");
        }
        BigDecimal subtotal = order.getTotal();
        BigDecimal discount = request.discount() == null ? BigDecimal.ZERO : request.discount();
        BigDecimal maxDiscount = "ADMIN".equals(role(jwt)) ? subtotal : subtotal.multiply(new BigDecimal("0.10"));
        if (discount.compareTo(maxDiscount) > 0) {
            throw new IllegalStateException("Discount is above what your role may apply (max " + maxDiscount.setScale(2, RoundingMode.HALF_UP) + ")");
        }
        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setSubtotal(subtotal);
        payment.setDiscount(discount);
        payment.setTax(tax);
        payment.setFinalAmount(taxable.add(tax).setScale(2, RoundingMode.HALF_UP));
        payment.setMethod(request.method());
        payment.setCashierId(userId(jwt));
        paymentRepository.save(payment);

        order.setStatus(OrderStatus.PAID);
        if (order.getTable() != null) {
            order.getTable().setStatus(TableStatus.AVAILABLE);
        }
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long id, Jwt jwt) {
        findVisible(id, jwt);
        Payment payment = paymentRepository.findByOrderId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for order " + id));
        return toResponse(payment);
    }

    private Order findVisible(Long id, Jwt jwt) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + id + " not found"));
        if ("CUSTOMER".equals(role(jwt)) && !userId(jwt).equals(order.getCustomerId())) {
            throw new ResourceNotFoundException("Order " + id + " not found");
        }
        return order;
    }

    private String role(Jwt jwt) { return jwt.getClaimAsString("role"); }

    private Long userId(Jwt jwt) { return ((Number) jwt.getClaim("userId")).longValue(); }

    private OrderResponse toResponse(Order o) {
        RestaurantTable t = o.getTable();
        return new OrderResponse(o.getId(), o.getStatus(), t == null ? null : t.getId(),
                t == null ? null : t.getNumber(), o.getCustomerId(), o.getCreatedBy(), o.getTotal(),
                o.getCreatedAt(), o.getItems().stream().map(i -> new OrderItemResponse(
                i.getFoodId(), i.getFoodName(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal())).toList());
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getOrder().getId(), p.getSubtotal(), p.getDiscount(), p.getTax(),
                p.getFinalAmount(), p.getMethod(), p.getPaidAt());
    }
}