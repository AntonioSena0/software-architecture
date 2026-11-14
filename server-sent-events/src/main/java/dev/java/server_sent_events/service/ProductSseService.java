package dev.java.server_sent_events.service;

import dev.java.server_sent_events.event.ProductCreatedEvent;
import dev.java.server_sent_events.event.ProductDeletedEvent;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ProductSseService {

    void handleProductCreated(ProductCreatedEvent event);
    void handleProductDeleted(ProductDeletedEvent event);
    SseEmitter stream(String lastEventId);
    void sendHeartbeat();

}
