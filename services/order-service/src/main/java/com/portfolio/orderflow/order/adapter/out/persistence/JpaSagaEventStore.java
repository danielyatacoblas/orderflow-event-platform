package com.portfolio.orderflow.order.adapter.out.persistence;

import com.portfolio.orderflow.order.application.port.out.SagaEventStore;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaSagaEventStore implements SagaEventStore {
    private final SagaProcessedEventSpringRepository repository;

    JpaSagaEventStore(SagaProcessedEventSpringRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean wasProcessed(UUID eventId) {
        return repository.existsById(eventId);
    }

    @Override
    public void recordProcessed(UUID eventId, Instant processedAt) {
        SagaProcessedEventJpaEntity entity = new SagaProcessedEventJpaEntity();
        entity.id = eventId;
        entity.processedAt = processedAt;
        repository.save(entity);
    }
}
