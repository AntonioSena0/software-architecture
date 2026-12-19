package dev.java.modular_monolith.order.listener;

import dev.java.modular_monolith.order.OrderCreatedEvent;
import dev.java.modular_monolith.order.OrderStatus;
import dev.java.modular_monolith.order.internal.entity.Order;
import dev.java.modular_monolith.order.internal.listener.ProductStockEventListener;
import dev.java.modular_monolith.order.internal.repository.OrderRepository;
import dev.java.modular_monolith.product.ProductManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ProductStockEventListenerTest {

    @Mock
    private ProductManager productManager;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ProductStockEventListener listener;

    private Order pendingOrder(Long id, Long productId, Integer quantity) {
        return Order.builder()
                .id(id)
                .productId(productId)
                .quantity(quantity)
                .totalAmount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private OrderCreatedEvent eventFor(Order order) {
        return new OrderCreatedEvent(order.getId(), order.getProductId(), order.getQuantity(),
                order.getTotalAmount(), order.getStatus(), order.getCreatedAt(), order.getUpdatedAt());
    }

    @Test
    @DisplayName("Deve confirmar o pedido quando o estoque for reservado")
    void shouldConfirmOrderWhenStockIsReserved() {
        Order order = pendingOrder(1L, 10L, 5);

        Mockito.when(productManager.reserveStock(10L, 5)).thenReturn(true);
        Mockito.when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        listener.onOrderCreated(eventFor(order));

        Assertions.assertEquals(OrderStatus.COMPLETED, order.getStatus());
        Mockito.verify(orderRepository, Mockito.times(1)).save(order);
    }

    @Test
    @DisplayName("Deve cancelar e salvar o pedido, sem lançar exceção, quando não houver estoque")
    void shouldCancelAndSaveOrderWithoutThrowingWhenStockIsInsufficient() {
        Order order = pendingOrder(2L, 20L, 10);

        Mockito.when(productManager.reserveStock(20L, 10)).thenReturn(false);
        Mockito.when(orderRepository.findById(2L)).thenReturn(Optional.of(order));

        Assertions.assertDoesNotThrow(() -> listener.onOrderCreated(eventFor(order)));

        Assertions.assertEquals(OrderStatus.CANCELLED, order.getStatus());
        Mockito.verify(orderRepository, Mockito.times(1)).save(order);
    }

    @Test
    @DisplayName("Deve reservar o estoque com o produto e a quantidade do evento")
    void shouldReserveStockWithProductAndQuantityFromEvent() {
        Order order = pendingOrder(3L, 30L, 2);

        Mockito.when(productManager.reserveStock(30L, 2)).thenReturn(true);
        Mockito.when(orderRepository.findById(3L)).thenReturn(Optional.of(order));

        listener.onOrderCreated(eventFor(order));

        Mockito.verify(productManager, Mockito.times(1)).reserveStock(30L, 2);
        Mockito.verify(productManager, Mockito.never()).reserveStock(Mockito.eq(999L), Mockito.anyInt());
    }

    @Test
    @DisplayName("Não deve salvar nada quando o pedido do evento não existir")
    void shouldNotSaveAnythingWhenOrderDoesNotExist() {
        Order order = pendingOrder(4L, 40L, 1);

        Mockito.when(productManager.reserveStock(40L, 1)).thenReturn(true);
        Mockito.when(orderRepository.findById(4L)).thenReturn(Optional.empty());

        Assertions.assertThrows(NoSuchElementException.class, () -> listener.onOrderCreated(eventFor(order)));

        Mockito.verify(orderRepository, Mockito.never()).save(Mockito.any(Order.class));
    }
}