package com.portfolio.orderflow.inventory.adapter.out.persistence;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InventoryOutboxPublisherStore {

    private final InventoryOutboxSpringRepository repository;
    private final Clock clock;

    InventoryOutboxPublisherStore(InventoryOutboxSpringRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PendingEvent> pendingEvents() {
        return repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc().stream()
                .map(entity -> new PendingEvent(entity.id, entity.aggregateId, entity.payload))
                .toList();
    }

    @Transactional
    public void markPublished(UUID id) {
        InventoryOutboxJpaEntity entity = repository.findById(id).orElseThrow();
        entity.publishedAt = clock.instant();
    }

    public record PendingEvent(UUID id, UUID aggregateId, String payload) {}
}
