package com.macear.paramcollector.gateway;

import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.clickhouse.ClickHouseContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class IntegrationTestBase {

    protected static final String API_TOKEN = "test-api-token";

    @LocalServerPort
    protected int port;

    static ClickHouseContainer clickhouse = new ClickHouseContainer(
            "clickhouse/clickhouse-server:26.3"
    );

    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    static {
        clickhouse.start();
        redis.start();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("CLICKHOUSE_JDBC_URL", () ->
                clickhouse.getJdbcUrl() + "?clickhouse.jdbc.v1=true"
        );

        registry.add("CLICKHOUSE_USER", clickhouse::getUsername);
        registry.add("CLICKHOUSE_PASSWORD", clickhouse::getPassword);

        registry.add("REDIS_HOST", redis::getHost);
        registry.add("REDIS_PORT", () -> redis.getMappedPort(6379));

        registry.add("API_TOKEN", () -> API_TOKEN);
    }

    protected String baseUrl() {
        return "http://127.0.0.1:" + port;
    }
}
