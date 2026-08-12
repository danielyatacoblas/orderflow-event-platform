package com.portfolio.orderflow.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        UUID customerId,
        BigDecimal total,
        List<Line> lines,
        Instant occurredAt) {

    public record Line(String sku, int quantity) {}
}
