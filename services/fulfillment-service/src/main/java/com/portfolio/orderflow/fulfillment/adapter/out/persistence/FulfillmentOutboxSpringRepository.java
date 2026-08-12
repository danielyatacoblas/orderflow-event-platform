package com.portfolio.orderflow.fulfillment.adapter.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface FulfillmentOutboxSpringRepository extends JpaRepository<FulfillmentOutboxJpaEntity, UUID> {
    List<FulfillmentOutboxJpaEntity> findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();
}
