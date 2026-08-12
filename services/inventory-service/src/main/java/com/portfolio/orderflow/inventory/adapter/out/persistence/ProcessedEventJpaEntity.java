package com.portfolio.orderflow.inventory.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_events")
class ProcessedEventJpaEntity {

    @Id
    UUID id;

    @Column(name = "processed_at", nullable = false)
    Instant processedAt;

    protected ProcessedEventJpaEntity() {}
}
