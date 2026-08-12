package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record FulfillmentCompletedEvent(
        UUID eventId,
        UUID orderId,
        UUID fulfillmentId,
        String trackingCode,
        Instant occurredAt) {}
