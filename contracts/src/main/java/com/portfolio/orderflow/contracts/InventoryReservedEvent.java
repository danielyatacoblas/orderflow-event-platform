package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record InventoryReservedEvent(
        UUID eventId, UUID orderId, UUID reservationId, Instant occurredAt) {}
