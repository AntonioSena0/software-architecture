package dev.java.modular_monolith.order.entity;

import dev.java.modular_monolith.order.OrderStatus;
import dev.java.modular_monolith.order.internal.entity.Order;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class OrderTest {

    private Order pendingOrder() {
        return Order.builder()
                .id(1L)
                .productId(10L)
                .quantity(2)
                .totalAmount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve confirmar um pedido PENDING")
    void shouldConfirmPendingOrder() {
        Order order = pendingOrder();

        order.confirm();

        Assertions.assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    @DisplayName("Deve cancelar um pedido PENDING")
    void shouldCancelPendingOrder() {
        Order order = pendingOrder();

        order.cancel();

        Assertions.assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}