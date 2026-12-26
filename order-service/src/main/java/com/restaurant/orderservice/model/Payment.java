package com.restaurant.orderservice.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true)
    private Order order;
    @Column(precision = 12, scale = 2) private BigDecimal subtotal;
    @Column(precision = 12, scale = 2) private BigDecimal discount;
    @Column(precision = 12, scale = 2) private BigDecimal tax;
    @Column(precision = 12, scale = 2) private BigDecimal finalAmount;
    @Enumerated(EnumType.STRING)
    private PaymentMethod method;
    private Long cashierId;
    private LocalDateTime paidAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public Long getCashierId() { return cashierId; }
    public void setCashierId(Long cashierId) { this.cashierId = cashierId; }
    public LocalDateTime getPaidAt() { return paidAt; }
}