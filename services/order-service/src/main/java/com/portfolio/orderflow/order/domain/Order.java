package com.portfolio.orderflow.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Order {

    private final UUID id;
    private final UUID customerId;
    private final String idempotencyKey;
    private final OrderStatus status;
    private final List<OrderLine> lines;
    private final Instant createdAt;

    private Order(
            UUID id,
            UUID customerId,
            String idempotencyKey,
            OrderStatus status,
            List<OrderLine> lines,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.customerId = Objects.requireNonNull(customerId, "customerId is required");
        this.idempotencyKey = requireText(idempotencyKey, "idempotencyKey");
        this.status = Objects.requireNonNull(status, "status is required");
        this.lines = List.copyOf(lines);
        if (this.lines.isEmpty()) {
            throw new IllegalArgumentException("an order requires at least one line");
        }
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
    }

    public static Order create(
            UUID id, UUID customerId, String idempotencyKey, List<OrderLine> lines, Instant createdAt) {
        return new Order(id, customerId, idempotencyKey, OrderStatus.PENDING, lines, createdAt);
    }

    public static Order rehydrate(
            UUID id,
            UUID customerId,
            String idempotencyKey,
            OrderStatus status,
            List<OrderLine> lines,
            Instant createdAt) {
        return new Order(id, customerId, idempotencyKey, status, lines, createdAt);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return normalized;
    }

    public BigDecimal total() {
        return lines.stream()
                .map(OrderLine::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Order transitionTo(OrderStatus nextStatus) {
        Objects.requireNonNull(nextStatus, "nextStatus is required");
        boolean valid = switch (status) {
            case PENDING -> nextStatus == OrderStatus.INVENTORY_RESERVED
                    || nextStatus == OrderStatus.REJECTED_INVENTORY;
            case INVENTORY_RESERVED -> nextStatus == OrderStatus.PAID
                    || nextStatus == OrderStatus.REJECTED_PAYMENT;
            case PAID -> nextStatus == OrderStatus.FULFILLED;
            case REJECTED_INVENTORY, REJECTED_PAYMENT, FULFILLED -> false;
        };
        if (!valid) {
            throw new IllegalStateException("Invalid order transition from " + status + " to " + nextStatus);
        }
        return new Order(id, customerId, idempotencyKey, nextStatus, lines, createdAt);
    }

    public UUID id() {
        return id;
    }

    public UUID customerId() {
        return customerId;
    }

    public String idempotencyKey() {
        return idempotencyKey;
    }

    public OrderStatus status() {
        return status;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
