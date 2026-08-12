package com.portfolio.orderflow.order.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_processed_events")
class SagaProcessedEventJpaEntity {
    @Id UUID id;

    @Column(name = "processed_at", nullable = false)
    Instant processedAt;

    protected SagaProcessedEventJpaEntity() {}
}
