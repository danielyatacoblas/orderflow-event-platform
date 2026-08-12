package com.portfolio.orderflow.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.orderflow.order.application.port.in.CreateOrderUseCase;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class OrderPersistenceIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("orderflow.outbox.enabled", () -> "false");
    }

    @Autowired
    CreateOrderUseCase createOrderUseCase;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void storesOneOrderAndOneOutboxEventWhenRequestIsRetried() {
        String idempotencyKey = "integration-" + UUID.randomUUID();
        var command = new CreateOrderUseCase.CreateCommand(
                UUID.randomUUID(),
                idempotencyKey,
                List.of(new CreateOrderUseCase.CreateCommand.Line(
                        "SKU-INTEGRATION", 3, new BigDecimal("12.40"))));

        var first = createOrderUseCase.create(command);
        var retry = createOrderUseCase.create(command);

        assertThat(first.created()).isTrue();
        assertThat(retry.created()).isFalse();
        assertThat(retry.order().id()).isEqualTo(first.order().id());
        assertThat(count("orders", first.order().id())).isOne();
        assertThat(count("outbox_events", first.order().id())).isOne();
    }

    private long count(String table, UUID orderId) {
        String aggregateColumn = table.equals("orders") ? "id" : "aggregate_id";
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE " + aggregateColumn + " = ?",
                Long.class,
                orderId);
        return result == null ? 0 : result;
    }
}
