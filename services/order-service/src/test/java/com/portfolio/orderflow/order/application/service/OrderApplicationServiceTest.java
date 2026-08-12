package com.portfolio.orderflow.order.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.orderflow.order.application.port.in.CreateOrderUseCase;
import com.portfolio.orderflow.order.application.port.out.OrderRepository;
import com.portfolio.orderflow.order.application.port.out.OutboxEventRepository;
import com.portfolio.orderflow.order.domain.Order;
import com.portfolio.orderflow.order.domain.OutboxEvent;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderApplicationServiceTest {

    @Test
    void persistsOrderAndOutboxEventInOneUseCase() {
        FakeOrderRepository orders = new FakeOrderRepository();
        FakeOutboxRepository outbox = new FakeOutboxRepository();
        Clock clock = Clock.fixed(Instant.parse("2026-08-11T12:00:00Z"), ZoneOffset.UTC);
        OrderApplicationService service = new OrderApplicationService(orders, outbox, ignored -> "{}", clock);
        var command = command("same-request");

        var first = service.create(command);
        var retry = service.create(command);

        assertThat(first.created()).isTrue();
        assertThat(retry.created()).isFalse();
        assertThat(retry.order().id()).isEqualTo(first.order().id());
        assertThat(orders.byId).hasSize(1);
        assertThat(outbox.events).hasSize(1);
        assertThat(outbox.events.values().iterator().next().eventType()).isEqualTo("OrderCreated.v1");
    }

    private static CreateOrderUseCase.CreateCommand command(String key) {
        return new CreateOrderUseCase.CreateCommand(
                UUID.randomUUID(),
                key,
                java.util.List.of(new CreateOrderUseCase.CreateCommand.Line(
                        "SKU-PORTFOLIO", 2, new BigDecimal("19.90"))));
    }

    private static final class FakeOrderRepository implements OrderRepository {
        private final Map<UUID, Order> byId = new HashMap<>();
        private final Map<String, Order> byKey = new HashMap<>();

        @Override
        public Optional<Order> findById(UUID orderId) {
            return Optional.ofNullable(byId.get(orderId));
        }

        @Override
        public Optional<Order> findByIdempotencyKey(String idempotencyKey) {
            return Optional.ofNullable(byKey.get(idempotencyKey));
        }

        @Override
        public Order save(Order order) {
            byId.put(order.id(), order);
            byKey.put(order.idempotencyKey(), order);
            return order;
        }
    }

    private static final class FakeOutboxRepository implements OutboxEventRepository {
        private final Map<UUID, OutboxEvent> events = new HashMap<>();

        @Override
        public void append(OutboxEvent event) {
            events.put(event.id(), event);
        }
    }
}
