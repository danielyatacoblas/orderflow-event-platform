package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FulfillmentRequestedEvent(
        UUID eventId,
        UUID orderId,
        UUID customerId,
        List<OrderCreatedEvent.Line> lines,
        Instant occurredAt) {
    public FulfillmentRequestedEvent {
        lines = List.copyOf(lines);
    }
}
