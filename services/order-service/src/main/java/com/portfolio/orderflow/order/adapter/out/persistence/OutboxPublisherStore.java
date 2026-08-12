package com.portfolio.orderflow.order.adapter.out.persistence;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisherStore {

    private final SpringDataOutboxEventRepository repository;
    private final Clock clock;

    OutboxPublisherStore(SpringDataOutboxEventRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PendingEvent> pendingEvents() {
        return repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc().stream()
                .map(entity -> new PendingEvent(
                        entity.id, entity.aggregateId, entity.eventType, entity.payload))
                .toList();
    }

    @Transactional
    public void markPublished(UUID eventId) {
        OutboxEventJpaEntity entity = repository.findById(eventId).orElseThrow();
        entity.publishedAt = clock.instant();
    }

    public record PendingEvent(UUID id, UUID aggregateId, String eventType, String payload) {}
}
