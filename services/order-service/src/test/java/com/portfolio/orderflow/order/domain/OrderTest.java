package com.portfolio.orderflow.order.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderTest {

    @Test
    void calculatesTotalFromAllLines() {
        Order order = Order.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "request-1",
                List.of(
                        new OrderLine(UUID.randomUUID(), "SKU-1", 2, new BigDecimal("10.50")),
                        new OrderLine(UUID.randomUUID(), "SKU-2", 1, new BigDecimal("4.25"))),
                Instant.parse("2026-08-11T12:00:00Z"));

        assertThat(order.total()).isEqualByComparingTo("25.25");
        assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void rejectsEmptyOrders() {
        assertThatThrownBy(() -> Order.create(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "request-2",
                        List.of(),
                        Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one line");
    }
}
