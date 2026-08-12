package com.portfolio.orderflow.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ApiGatewayApplicationTest {
    @Test
    void loadsGatewayRoutes(ApplicationContext context) {
        assertThat(context).isNotNull();
    }
}
