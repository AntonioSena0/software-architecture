package dev.java.server_sent_events.service;

import dev.java.server_sent_events.event.ProductCreatedEvent;
import dev.java.server_sent_events.event.ProductDeletedEvent;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductSseServiceImpl implements ProductSseService{

    private record StoredEvent(long id, String name, Object data){

        SseEmitter.SseEventBuilder toBuilder() {
            return SseEmitter.event()
                    .id(String.valueOf(id))
                    .name(name)
                    .data(data);
        }

    }

    private static final int MAX_CONNECTIONS = 100;
    private static final int MAX_REPLAY = 100;
    private final Semaphore connectionSemaphore = new Semaphore(MAX_CONNECTIONS);

    private final AtomicLong eventId = new AtomicLong(0);

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final NavigableMap<Long, StoredEvent> eventLog = new ConcurrentSkipListMap<>();

    private SseEmitter subscribe() {
        if(!connectionSemaphore.tryAcquire()){
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Limite atingido");
        }

        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean released = new AtomicBoolean(false);

        Runnable cleanup = () -> {
            if(released.compareAndSet(false, true)){
                this.emitters.remove(emitter);
                connectionSemaphore.release();
            }
        };

        emitter.onCompletion(cleanup    );
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());

        this.emitters.add(emitter);

        return emitter;
    }

    @Override
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleProductCreated(ProductCreatedEvent event) {
        buildEvent("product-created", event.product());
    }

    @Override
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleProductDeleted(ProductDeletedEvent event) {
        buildEvent("product-deleted", event.productId());
    }

    @Override
    @Scheduled(fixedRate = 15000)
    public void sendHeartbeat(){

        for(SseEmitter emitter : this.emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .comment("keep-alive"));
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        }

    }

    private void buildEvent(String eventName, Object data) {

        StoredEvent event = new StoredEvent(eventId.incrementAndGet(), eventName, data);
        eventLog.put(event.id(), event);

        while (eventLog.size() > MAX_REPLAY) {
            eventLog.pollFirstEntry();
        }

        for(SseEmitter emitter : this.emitters) {
            try {
                emitter.send(event.toBuilder());
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        }

    }

    @Override
    public SseEmitter stream(String lastEventId) {
        SseEmitter emitter = this.subscribe();
        this.replayEvents(lastEventId, emitter);
        return emitter;
    }

    private void replayEvents(String lastEventId, SseEmitter emitter) {

        if(lastEventId == null) return;
        Long lastId;

        try {
            lastId = Long.parseLong(lastEventId);
        } catch (NumberFormatException e) {
            return;
        }

        try {
            for (StoredEvent event : eventLog.tailMap(lastId, false).values()) {
                emitter.send(event.toBuilder());
            }
        } catch (IOException e) {
            emitter.completeWithError(e);
        }

    }

}