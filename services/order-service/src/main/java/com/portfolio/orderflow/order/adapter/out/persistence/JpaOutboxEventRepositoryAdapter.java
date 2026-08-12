package com.portfolio.orderflow.order.adapter.out.persistence;

import com.portfolio.orderflow.order.application.port.out.OutboxEventRepository;
import com.portfolio.orderflow.order.domain.OutboxEvent;
import org.springframework.stereotype.Repository;

@Repository
class JpaOutboxEventRepositoryAdapter implements OutboxEventRepository {

    private final SpringDataOutboxEventRepository repository;

    JpaOutboxEventRepositoryAdapter(SpringDataOutboxEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void append(OutboxEvent event) {
        OutboxEventJpaEntity entity = new OutboxEventJpaEntity();
        entity.id = event.id();
        entity.aggregateType = event.aggregateType();
        entity.aggregateId = event.aggregateId();
        entity.eventType = event.eventType();
        entity.payload = event.payload();
        entity.occurredAt = event.occurredAt();
        repository.save(entity);
    }
}

