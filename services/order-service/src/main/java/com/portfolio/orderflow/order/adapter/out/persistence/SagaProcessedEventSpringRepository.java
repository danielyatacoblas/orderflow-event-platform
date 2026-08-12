package com.portfolio.orderflow.order.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SagaProcessedEventSpringRepository
        extends JpaRepository<SagaProcessedEventJpaEntity, UUID> {}
