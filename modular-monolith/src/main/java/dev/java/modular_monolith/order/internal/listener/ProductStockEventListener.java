package dev.java.modular_monolith.order.internal.listener;

import dev.java.modular_monolith.order.OrderCreatedEvent;
import dev.java.modular_monolith.order.internal.entity.Order;
import dev.java.modular_monolith.order.internal.repository.OrderRepository;
import dev.java.modular_monolith.product.ProductManager;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class ProductStockEventListener {

    private final ProductManager productManager;
    private final OrderRepository orderRepository;

    @ApplicationModuleListener
    public void onOrderCreated(OrderCreatedEvent event) {

        log.info("Processando evento OrderCreatedEvent [orderId={}, productId={}, quantity={}]",
                event.id(), event.productId(), event.quantity());

        // Para testar os eventos
//        if (true) {
//            throw new RuntimeException("Simulando queda de sistema ou erro de banco no listener!");
//        }

        boolean reserved = productManager.reserveStock(event.productId(), event.quantity());

        Order order = orderRepository.findById(event.id()).orElseThrow();

        if(reserved) {
            order.confirm();
            log.warn("Pedido ID {} cofirmado.", event.productId());
        } else {
            order.cancel();
            log.warn("Pedido ID {} cancelado: estoque insuficiente para o produto ID {} (solicitado: {}).",
                    event.id(), event.productId(), event.quantity());
        }

        orderRepository.save(order);

        log.info("Evento processado com sucesso para o pedido ID {}", event.id());

    }

}
