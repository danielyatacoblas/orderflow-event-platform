package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InventoryReleaseRequestedEvent(
        UUID eventId,
        UUID orderId,
        List<OrderCreatedEvent.Line> lines,
        Instant occurredAt) {
    public InventoryReleaseRequestedEvent {
        lines = List.copyOf(lines);
    }
}
