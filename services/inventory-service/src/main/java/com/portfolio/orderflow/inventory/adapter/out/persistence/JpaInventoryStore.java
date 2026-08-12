package com.portfolio.orderflow.inventory.adapter.out.persistence;

import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import com.portfolio.orderflow.inventory.application.InventoryStore;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
class JpaInventoryStore implements InventoryStore {

    private final StockSpringRepository stocks;
    private final ReservationSpringRepository reservations;
    private final ProcessedEventSpringRepository processedEvents;
    private final InventoryOutboxSpringRepository outbox;
    private final Clock clock;

    JpaInventoryStore(
            StockSpringRepository stocks,
            ReservationSpringRepository reservations,
            ProcessedEventSpringRepository processedEvents,
            InventoryOutboxSpringRepository outbox,
            Clock clock) {
        this.stocks = stocks;
        this.reservations = reservations;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    public boolean wasProcessed(UUID eventId) {
        return processedEvents.existsById(eventId);
    }

    @Override
    public ReservationAttempt reserve(UUID orderId, List<OrderCreatedEvent.Line> lines) {
        Map<String, Integer> requested = lines.stream().collect(Collectors.toMap(
                line -> line.sku().trim().toUpperCase(Locale.ROOT),
                OrderCreatedEvent.Line::quantity,
                Integer::sum));
        Map<String, StockJpaEntity> locked = stocks.lockAllBySkuIn(requested.keySet()).stream()
                .collect(Collectors.toMap(stock -> stock.sku, Function.identity()));

        for (var entry : requested.entrySet()) {
            StockJpaEntity stock = locked.get(entry.getKey());
            if (stock == null) {
                return ReservationAttempt.rejected("SKU_NOT_FOUND:" + entry.getKey());
            }
            if (stock.available < entry.getValue()) {
                return ReservationAttempt.rejected("INSUFFICIENT_STOCK:" + entry.getKey());
            }
        }

        requested.forEach((sku, quantity) -> locked.get(sku).available -= quantity);
        UUID reservationId = UUID.randomUUID();
        InventoryReservationJpaEntity reservation = new InventoryReservationJpaEntity();
        reservation.id = reservationId;
        reservation.orderId = orderId;
        reservation.status = "RESERVED";
        reservation.createdAt = clock.instant();
        reservations.save(reservation);
        return ReservationAttempt.accepted(reservationId);
    }

    @Override
    public void release(UUID orderId, List<OrderCreatedEvent.Line> lines) {
        InventoryReservationJpaEntity reservation = reservations.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalStateException("Reservation not found for order " + orderId));
        if ("RELEASED".equals(reservation.status)) {
            return;
        }
        Map<String, Integer> released = lines.stream().collect(Collectors.toMap(
                line -> line.sku().trim().toUpperCase(Locale.ROOT),
                OrderCreatedEvent.Line::quantity,
                Integer::sum));
        Map<String, StockJpaEntity> locked = stocks.lockAllBySkuIn(released.keySet()).stream()
                .collect(Collectors.toMap(stock -> stock.sku, Function.identity()));
        if (locked.size() != released.size()) {
            throw new IllegalStateException("Reserved stock row is missing during compensation");
        }
        released.forEach((sku, quantity) -> locked.get(sku).available += quantity);
        reservation.status = "RELEASED";
    }

    @Override
    public void recordProcessed(UUID eventId, java.time.Instant processedAt) {
        ProcessedEventJpaEntity entity = new ProcessedEventJpaEntity();
        entity.id = eventId;
        entity.processedAt = processedAt;
        processedEvents.save(entity);
    }

    @Override
    public void appendOutbox(OutboxRecord event) {
        InventoryOutboxJpaEntity entity = new InventoryOutboxJpaEntity();
        entity.id = event.id();
        entity.aggregateId = event.aggregateId();
        entity.eventType = event.eventType();
        entity.payload = event.payload();
        entity.occurredAt = event.occurredAt();
        outbox.save(entity);
    }

    @Override
    public StockView setStock(String sku, int available) {
        StockJpaEntity entity = stocks.findById(sku).orElseGet(StockJpaEntity::new);
        entity.sku = sku;
        entity.available = available;
        StockJpaEntity saved = stocks.save(entity);
        return new StockView(saved.sku, saved.available, saved.version);
    }

    @Override
    public Optional<StockView> findStock(String sku) {
        return stocks.findById(sku).map(stock -> new StockView(stock.sku, stock.available, stock.version));
    }
}
