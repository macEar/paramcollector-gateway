package com.macear.paramcollector.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class ObservationApiIntegrationTest extends IntegrationTestBase {

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void shouldIngestBatchAndDeduplicateRepeatedBatchId() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Token", API_TOKEN);

        String collectionId = createCollection(headers);

        String batchId = UUID.randomUUID().toString();

        Map<String, Object> body = Map.of(
                "batchId", batchId,
                "items", List.of(
                        Map.of(
                                "hostHash", 100,
                                "endpointHash", 200,
                                "contextHash", 300,
                                "methodHash", 400,
                                "location", "query",
                                "paramName", "returnUrl"
                        )
                )
        );

        ResponseEntity<Map> firstResponse = restTemplate.exchange(
                baseUrl() + "/api/v1/collections/" + collectionId + "/observations/batch",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
        );

        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(firstResponse.getBody()).containsEntry("status", "accepted");
        assertThat(firstResponse.getBody()).containsEntry("receivedItems", 1);
        assertThat(firstResponse.getBody()).containsEntry("acceptedItems", 1);

        ResponseEntity<Map> secondResponse = restTemplate.exchange(
                baseUrl() + "/api/v1/collections/" + collectionId + "/observations/batch",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
        );

        assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(secondResponse.getBody()).containsEntry("status", "duplicate");
    }

    private String createCollection(HttpHeaders headers) {
        Map<String, String> createBody = Map.of(
                "name", "ingestion-test-" + UUID.randomUUID(),
                "description", "created from integration test"
        );

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/v1/collections",
                HttpMethod.POST,
                new HttpEntity<>(createBody, headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("collectionId");

        return response.getBody().get("collectionId").toString();
    }
}
