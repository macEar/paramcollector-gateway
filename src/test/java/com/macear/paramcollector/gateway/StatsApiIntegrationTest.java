package com.macear.paramcollector.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class StatsApiIntegrationTest extends IntegrationTestBase {

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void shoudReturnParamsAfterBatchIngestion() {
        HttpHeaders headers = authJsonHeaders();

        String collectionId = createCollection(headers);

        uploadBatch(collectionId, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/v1/collections/" + collectionId +
                        "/params?page=0&size=10&sort=unique_contexts&direction=desc&location=query",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("page", 0);
        assertThat(response.getBody()).containsEntry("size", 10);

        List<Map<String, Object>> items =
                (List<Map<String, Object>>) response.getBody().get("items");

        assertThat(items).isNotEmpty();

        Map<String, Object> first = items.get(0);

        assertThat(first).containsEntry("paramName", "returnUrl");
        assertThat(first).containsEntry("location", "query");
        assertThat(first).containsEntry("uniqueHosts", 2);
        assertThat(first).containsEntry("uniqueEndpoints", 1);
        assertThat(first).containsEntry("uniqueMethods", 2);
        assertThat(first).containsEntry("uniqueContexts", 3);
    }

    private HttpHeaders authJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Token", API_TOKEN);
        return headers;
    }

    private String createCollection(HttpHeaders headers) {
        Map<String, String> createBody = Map.of(
                "name", "stats-test-" + UUID.randomUUID(),
                "description", "created from integration test"
        );

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/v1/collections",
                HttpMethod.POST,
                new HttpEntity<>(createBody, headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().get("collectionId").toString();
    }

    private void uploadBatch(String collectionId, HttpHeaders headers) {
        Map<String, Object> body = Map.of(
                "batchId", UUID.randomUUID().toString(),
                "items", List.of(
                        Map.of(
                                "hostHash", 100,
                                "endpointHash", 200,
                                "contextHash", 300,
                                "methodHash", 400,
                                "location", "query",
                                "paramName", "returnUrl"
                        ),
                        Map.of(
                                "hostHash", 100,
                                "endpointHash", 200,
                                "contextHash", 500,
                                "methodHash", 300,
                                "location", "query",
                                "paramName", "returnUrl"
                        ),
                        Map.of(
                                "hostHash", 300,
                                "endpointHash", 200,
                                "contextHash", 700,
                                "methodHash", 300,
                                "location", "query",
                                "paramName", "returnUrl"
                        )
                )
        );

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/v1/collections/" + collectionId + "/observations/batch",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "accepted");
    }
}
