package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface FulfillmentProcessedEventSpringRepository
        extends JpaRepository<FulfillmentProcessedEventJpaEntity, UUID> {}
