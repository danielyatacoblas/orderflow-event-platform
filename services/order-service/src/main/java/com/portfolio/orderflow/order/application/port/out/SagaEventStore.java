package com.portfolio.orderflow.order.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface SagaEventStore {
    boolean wasProcessed(UUID eventId);

    void recordProcessed(UUID eventId, Instant processedAt);
}
