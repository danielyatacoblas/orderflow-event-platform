package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record PaymentRejectedEvent(
        UUID eventId, UUID orderId, String reason, Instant occurredAt) {}
