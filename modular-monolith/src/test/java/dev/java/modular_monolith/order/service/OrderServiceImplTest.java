package dev.java.modular_monolith.order.service;

import dev.java.modular_monolith.order.OrderCreatedEvent;
import dev.java.modular_monolith.order.OrderStatus;
import dev.java.modular_monolith.order.internal.dto.BuyRequest;
import dev.java.modular_monolith.order.internal.entity.Order;
import dev.java.modular_monolith.order.internal.repository.OrderRepository;
import dev.java.modular_monolith.order.internal.service.OrderServiceImpl;
import dev.java.modular_monolith.product.ProductManager;
import dev.java.modular_monolith.product.internal.exception.BusinessRuleException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private ProductManager productManager;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order savedOrder(Long productId, Integer quantity, BigDecimal totalAmount) {
        return Order.builder()
                .id(1L)
                .productId(productId)
                .quantity(quantity)
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve criar pedido PENDING e publicar o evento")
    void shouldCreatePendingOrderAndPublishEvent() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 3);

        Mockito.doNothing().when(productManager).checkArchived(productId);
        Mockito.when(productManager.getProductPrice(productId)).thenReturn(new BigDecimal("100.00"));
        Mockito.when(repository.save(Mockito.any(Order.class)))
                .thenReturn(savedOrder(productId, 3, new BigDecimal("300.00")));

        orderService.buyProduct(request);

        Mockito.verify(productManager, Mockito.times(1)).checkArchived(productId);
        Mockito.verify(productManager, Mockito.times(1)).getProductPrice(productId);
        Mockito.verify(repository, Mockito.times(1)).save(Mockito.any(Order.class));
        Mockito.verify(eventPublisher, Mockito.times(1)).publishEvent(Mockito.any(OrderCreatedEvent.class));
    }

    @Test
    @DisplayName("Deve salvar o pedido com status PENDING")
    void shouldSaveOrderWithPendingStatus() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 1);

        Mockito.when(productManager.getProductPrice(productId)).thenReturn(new BigDecimal("500.00"));
        Mockito.when(repository.save(Mockito.any(Order.class)))
                .thenReturn(savedOrder(productId, 1, new BigDecimal("500.00")));

        orderService.buyProduct(request);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        Mockito.verify(repository).save(orderCaptor.capture());

        Assertions.assertEquals(OrderStatus.PENDING, orderCaptor.getValue().getStatus());
    }

    @Test
    @DisplayName("Não deve reservar estoque na criação do pedido")
    void shouldNotReserveStockWhenCreatingOrder() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 2);

        Mockito.when(productManager.getProductPrice(productId)).thenReturn(new BigDecimal("10.00"));
        Mockito.when(repository.save(Mockito.any(Order.class)))
                .thenReturn(savedOrder(productId, 2, new BigDecimal("20.00")));

        orderService.buyProduct(request);

        Mockito.verify(productManager, Mockito.never()).reserveStock(Mockito.anyLong(), Mockito.anyInt());
    }

    @Test
    @DisplayName("Deve lançar BusinessRuleException quando o produto estiver arquivado")
    void shouldThrowBusinessRuleExceptionWhenProductIsArchived() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 1);

        Mockito.doThrow(new BusinessRuleException("Esse produto está arquivado"))
                .when(productManager).checkArchived(productId);

        Assertions.assertThrows(BusinessRuleException.class, () -> orderService.buyProduct(request));

        Mockito.verify(productManager, Mockito.never()).getProductPrice(Mockito.anyLong());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any(Order.class));
        Mockito.verify(eventPublisher, Mockito.never()).publishEvent(Mockito.any(OrderCreatedEvent.class));
    }

    @Test
    @DisplayName("Deve calcular o total multiplicando preço unitário pela quantidade")
    void shouldCalculateTotalAmountByMultiplyingUnitPriceByQuantity() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 4);

        Mockito.when(productManager.getProductPrice(productId)).thenReturn(new BigDecimal("50.00"));
        Mockito.when(repository.save(Mockito.any(Order.class)))
                .thenReturn(savedOrder(productId, 4, new BigDecimal("200.00")));

        orderService.buyProduct(request);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        Mockito.verify(repository).save(orderCaptor.capture());

        Assertions.assertEquals(new BigDecimal("200.00"), orderCaptor.getValue().getTotalAmount());
        Assertions.assertEquals(4, orderCaptor.getValue().getQuantity());
    }

    @Test
    @DisplayName("Deve publicar OrderCreatedEvent com os dados do pedido salvo")
    void shouldPublishOrderCreatedEventWithSavedOrderDetails() {
        Long productId = 1L;
        BuyRequest request = new BuyRequest(productId, 2);
        BigDecimal totalAmount = new BigDecimal("300.00");

        Mockito.when(productManager.getProductPrice(productId)).thenReturn(new BigDecimal("150.00"));
        Mockito.when(repository.save(Mockito.any(Order.class)))
                .thenReturn(savedOrder(productId, 2, totalAmount));

        orderService.buyProduct(request);

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        Mockito.verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderCreatedEvent event = eventCaptor.getValue();
        Assertions.assertEquals(1L, event.id());
        Assertions.assertEquals(productId, event.productId());
        Assertions.assertEquals(2, event.quantity());
        Assertions.assertEquals(totalAmount, event.totalAmount());
        Assertions.assertEquals(OrderStatus.PENDING, event.orderStatus());
    }
}