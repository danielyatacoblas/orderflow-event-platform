package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FulfillmentOutboxPublisherStore {
    private final FulfillmentOutboxSpringRepository repository;
    private final Clock clock;

    FulfillmentOutboxPublisherStore(FulfillmentOutboxSpringRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PendingEvent> pendingEvents() {
        return repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc().stream()
                .map(event -> new PendingEvent(event.id, event.orderId, event.payload))
                .toList();
    }

    @Transactional
    public void markPublished(UUID eventId) {
        FulfillmentOutboxJpaEntity event = repository.findById(eventId).orElseThrow();
        event.publishedAt = clock.instant();
    }

    public record PendingEvent(UUID id, UUID orderId, String payload) {}
}
