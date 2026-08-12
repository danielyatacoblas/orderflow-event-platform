package com.portfolio.orderflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record PaymentAuthorizedEvent(
        UUID eventId, UUID orderId, UUID paymentId, Instant occurredAt) {}
