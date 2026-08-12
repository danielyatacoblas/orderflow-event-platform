package com.portfolio.orderflow.payment.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payment_accounts")
class PaymentAccountJpaEntity {
    @Id
    @Column(name = "customer_id")
    UUID customerId;

    @Column(name = "available_credit", nullable = false, precision = 19, scale = 2)
    BigDecimal availableCredit;

    @Version long version;

    protected PaymentAccountJpaEntity() {}
}
