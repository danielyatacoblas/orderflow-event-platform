package com.portfolio.orderflow.fulfillment.application;

import com.portfolio.orderflow.contracts.FulfillmentCompletedEvent;
import com.portfolio.orderflow.contracts.FulfillmentRequestedEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class FulfillmentApplicationService {
    private final FulfillmentStore store;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public FulfillmentApplicationService(
            FulfillmentStore store, ObjectMapper objectMapper, Clock clock) {
        this.store = store;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional
    public void handle(FulfillmentRequestedEvent event) {
        if (store.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        FulfillmentStore.FulfillmentView fulfillment =
                store.create(event.orderId(), event.customerId(), now);
        UUID responseId = UUID.randomUUID();
        var completed = new FulfillmentCompletedEvent(
                responseId,
                event.orderId(),
                fulfillment.id(),
                fulfillment.trackingCode(),
                now);
        try {
            store.appendOutbox(new FulfillmentStore.OutboxRecord(
                    responseId,
                    event.orderId(),
                    objectMapper.writeValueAsString(completed),
                    now));
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize fulfillment event", exception);
        }
        store.recordProcessed(event.eventId(), now);
    }

    @Transactional(readOnly = true)
    public Optional<FulfillmentStore.FulfillmentView> findByOrderId(UUID orderId) {
        return store.findByOrderId(orderId);
    }
}
