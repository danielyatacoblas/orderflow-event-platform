package com.portfolio.orderflow.order.application.service;

import com.portfolio.orderflow.contracts.InventoryRejectedEvent;
import com.portfolio.orderflow.contracts.FulfillmentCompletedEvent;
import com.portfolio.orderflow.contracts.FulfillmentRequestedEvent;
import com.portfolio.orderflow.contracts.InventoryReleaseRequestedEvent;
import com.portfolio.orderflow.contracts.InventoryReservedEvent;
import com.portfolio.orderflow.contracts.OrderCreatedEvent;
import com.portfolio.orderflow.contracts.PaymentAuthorizedEvent;
import com.portfolio.orderflow.contracts.PaymentRejectedEvent;
import com.portfolio.orderflow.contracts.PaymentRequestedEvent;
import com.portfolio.orderflow.order.application.port.out.EventSerializer;
import com.portfolio.orderflow.order.application.port.out.OrderRepository;
import com.portfolio.orderflow.order.application.port.out.OutboxEventRepository;
import com.portfolio.orderflow.order.application.port.out.SagaEventStore;
import com.portfolio.orderflow.order.domain.Order;
import com.portfolio.orderflow.order.domain.OrderStatus;
import com.portfolio.orderflow.order.domain.OutboxEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderSagaService {
    private final OrderRepository orders;
    private final OutboxEventRepository outbox;
    private final SagaEventStore processedEvents;
    private final EventSerializer serializer;
    private final Clock clock;

    public OrderSagaService(
            OrderRepository orders,
            OutboxEventRepository outbox,
            SagaEventStore processedEvents,
            EventSerializer serializer,
            Clock clock) {
        this.orders = orders;
        this.outbox = outbox;
        this.processedEvents = processedEvents;
        this.serializer = serializer;
        this.clock = clock;
    }

    @Transactional
    public void onInventoryReserved(InventoryReservedEvent event) {
        if (processedEvents.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        Order order = requiredOrder(event.orderId()).transitionTo(OrderStatus.INVENTORY_RESERVED);
        orders.save(order);
        UUID paymentEventId = UUID.randomUUID();
        var payment = new PaymentRequestedEvent(
                paymentEventId, order.id(), order.customerId(), order.total(), now);
        append(paymentEventId, order.id(), "PaymentRequested.v1", payment, now);
        processedEvents.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public void onInventoryRejected(InventoryRejectedEvent event) {
        if (processedEvents.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        orders.save(requiredOrder(event.orderId()).transitionTo(OrderStatus.REJECTED_INVENTORY));
        processedEvents.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public void onPaymentAuthorized(PaymentAuthorizedEvent event) {
        if (processedEvents.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        Order order = requiredOrder(event.orderId()).transitionTo(OrderStatus.PAID);
        orders.save(order);
        UUID fulfillmentEventId = UUID.randomUUID();
        var fulfillment = new FulfillmentRequestedEvent(
                fulfillmentEventId,
                order.id(),
                order.customerId(),
                order.lines().stream()
                        .map(line -> new OrderCreatedEvent.Line(line.sku(), line.quantity()))
                        .toList(),
                now);
        append(
                fulfillmentEventId,
                order.id(),
                "FulfillmentRequested.v1",
                fulfillment,
                now);
        processedEvents.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public void onFulfillmentCompleted(FulfillmentCompletedEvent event) {
        if (processedEvents.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        orders.save(requiredOrder(event.orderId()).transitionTo(OrderStatus.FULFILLED));
        processedEvents.recordProcessed(event.eventId(), now);
    }

    @Transactional
    public void onPaymentRejected(PaymentRejectedEvent event) {
        if (processedEvents.wasProcessed(event.eventId())) {
            return;
        }
        Instant now = clock.instant();
        Order order = requiredOrder(event.orderId()).transitionTo(OrderStatus.REJECTED_PAYMENT);
        orders.save(order);
        UUID releaseEventId = UUID.randomUUID();
        var release = new InventoryReleaseRequestedEvent(
                releaseEventId,
                order.id(),
                order.lines().stream()
                        .map(line -> new OrderCreatedEvent.Line(line.sku(), line.quantity()))
                        .toList(),
                now);
        append(releaseEventId, order.id(), "InventoryReleaseRequested.v1", release, now);
        processedEvents.recordProcessed(event.eventId(), now);
    }

    private Order requiredOrder(UUID orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found for saga event: " + orderId));
    }

    private void append(UUID eventId, UUID orderId, String type, Object event, Instant occurredAt) {
        outbox.append(new OutboxEvent(
                eventId, "Order", orderId, type, serializer.serialize(event), occurredAt));
    }
}
