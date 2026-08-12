package com.portfolio.orderflow.payment.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface PaymentAccountSpringRepository extends JpaRepository<PaymentAccountJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from PaymentAccountJpaEntity account where account.customerId = :customerId")
    Optional<PaymentAccountJpaEntity> lockByCustomerId(@Param("customerId") UUID customerId);
}
