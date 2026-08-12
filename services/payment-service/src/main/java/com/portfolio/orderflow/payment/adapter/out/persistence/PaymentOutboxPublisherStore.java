package com.portfolio.orderflow.payment.adapter.out.persistence;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentOutboxPublisherStore {
    private final PaymentOutboxSpringRepository repository;
    private final Clock clock;

    PaymentOutboxPublisherStore(PaymentOutboxSpringRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PendingEvent> pendingEvents() {
        return repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc().stream()
                .map(event -> new PendingEvent(event.id, event.aggregateId, event.payload))
                .toList();
    }

    @Transactional
    public void markPublished(UUID eventId) {
        PaymentOutboxJpaEntity event = repository.findById(eventId).orElseThrow();
        event.publishedAt = clock.instant();
    }

    public record PendingEvent(UUID id, UUID aggregateId, String payload) {}
}
