package com.portfolio.orderflow.payment.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentProcessedEventSpringRepository
        extends JpaRepository<PaymentProcessedEventJpaEntity, UUID> {}
