package com.restaurant.orderservice.service;

import com.restaurant.orderservice.client.MenuClient;
import com.restaurant.orderservice.dto.CreateOrderRequest;
import com.restaurant.orderservice.dto.FoodInfo;
import com.restaurant.orderservice.dto.OrderItemRequest;
import com.restaurant.orderservice.dto.OrderResponse;
import com.restaurant.orderservice.dto.PaymentRequest;
import com.restaurant.orderservice.dto.PaymentResponse;
import com.restaurant.orderservice.model.Order;
import com.restaurant.orderservice.model.OrderStatus;
import com.restaurant.orderservice.model.PaymentMethod;
import com.restaurant.orderservice.repository.OrderRepository;
import com.restaurant.orderservice.repository.PaymentRepository;
import com.restaurant.orderservice.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private TableRepository tableRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private MenuClient menuClient;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(orderRepository, tableRepository, paymentRepository, menuClient,
                new BigDecimal("0.15"));
    }

    private Jwt jwt(String role, long userId) {
        return Jwt.withTokenValue("token").header("alg", "none").claim("role", role).claim("userId", userId).build();
    }

    private Order orderWithStatus(OrderStatus status, String total) {
        Order order = new Order();
        order.setStatus(status);
        order.setTotal(new BigDecimal(total));
        return order;
    }

    private void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @Test
    void orderTotalIsCalculatedFromMenuPricesNotFromTheClient() {
        when(menuClient.getFood(1L, "token")).thenReturn(new FoodInfo(1L, "Doro Wot", new BigDecimal("350"), true));
        when(menuClient.getFood(6L, "token")).thenReturn(new FoodInfo(6L, "Juice", new BigDecimal("100"), true));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = service.create(
                new CreateOrderRequest(null, null,
                        List.of(new OrderItemRequest(1L, 2), new OrderItemRequest(6L, 2))),
                jwt("WAITER", 10));

        assertAmount("900", response.total());
        assertEquals(2, response.items().size());
        assertEquals(OrderStatus.PENDING, response.status());
    }

    @Test
    void customerOrdersBelongToTheCustomerWhoPlacedThem() {
        when(menuClient.getFood(1L, "token")).thenReturn(new FoodInfo(1L, "Doro Wot", new BigDecimal("350"), true));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = service.create(
                new CreateOrderRequest(null, 999L, List.of(new OrderItemRequest(1L, 1))),
                jwt("CUSTOMER", 42));

        assertEquals(42L, response.customerId());
    }

    @Test
    void unavailableFoodCannotBeOrdered() {
        when(menuClient.getFood(2L, "token")).thenReturn(new FoodInfo(2L, "Pizza", new BigDecimal("500"), false));

        assertThrows(IllegalStateException.class, () -> service.create(
                new CreateOrderRequest(null, null, List.of(new OrderItemRequest(2L, 1))), jwt("WAITER", 10)));
    }

    @Test
    void invalidStatusChangeIsRejected() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderWithStatus(OrderStatus.PAID, "900")));

        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(1L, OrderStatus.CANCELLED, jwt("ADMIN", 1)));
    }

    @Test
    void validStatusChangeIsApplied() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderWithStatus(OrderStatus.PENDING, "900")));

        OrderResponse response = service.changeStatus(1L, OrderStatus.CONFIRMED, jwt("WAITER", 2));

        assertEquals(OrderStatus.CONFIRMED, response.status());
    }

    @Test
    void customerCannotCancelAnOrderThatIsAlreadyConfirmed() {
        Order order = orderWithStatus(OrderStatus.CONFIRMED, "900");
        order.setCustomerId(42L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(1L, OrderStatus.CANCELLED, jwt("CUSTOMER", 42)));
    }

    @Test
    void paymentAppliesDiscountThenTaxAndClosesTheOrder() {
        Order order = orderWithStatus(OrderStatus.SERVED, "900");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        PaymentResponse payment = service.pay(1L,
                new PaymentRequest(PaymentMethod.CASH, new BigDecimal("100")), jwt("ADMIN", 5));

        assertAmount("900", payment.subtotal());
        assertAmount("100", payment.discount());
        assertAmount("120", payment.tax());
        assertAmount("920", payment.finalAmount());
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void cashierDiscountIsLimitedToTenPercent() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderWithStatus(OrderStatus.SERVED, "900")));

        assertThrows(IllegalStateException.class, () -> service.pay(1L,
                new PaymentRequest(PaymentMethod.CASH, new BigDecimal("200")), jwt("CASHIER", 7)));
    }

    @Test
    void orderThatIsNotServedCannotBePaid() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderWithStatus(OrderStatus.PREPARING, "900")));

        assertThrows(IllegalStateException.class, () -> service.pay(1L,
                new PaymentRequest(PaymentMethod.CASH, BigDecimal.ZERO), jwt("CASHIER", 7)));
    }
}
