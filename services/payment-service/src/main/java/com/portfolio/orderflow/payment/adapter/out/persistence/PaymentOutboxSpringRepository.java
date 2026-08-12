package com.portfolio.orderflow.payment.adapter.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentOutboxSpringRepository extends JpaRepository<PaymentOutboxJpaEntity, UUID> {
    List<PaymentOutboxJpaEntity> findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();
}
