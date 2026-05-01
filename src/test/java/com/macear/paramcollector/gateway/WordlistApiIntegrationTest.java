package com.macear.paramcollector.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WordlistApiIntegrationTest extends IntegrationTestBase {

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void shouldDownloadWordlist() {
        HttpHeaders headers = authJsonHeaders();

        String collectionId = createCollection(headers);
        uploadBatch(collectionId, headers);

        HttpHeaders getHeaders = new HttpHeaders();
        getHeaders.set("X-API-Token", API_TOKEN);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl() + "/api/v1/collections/" + collectionId +
                        "/wordlist?limit=100&locations=query,json",
                HttpMethod.GET,
                new HttpEntity<>(getHeaders),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType().toString())
                .startsWith("text/plain");
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("attachment");
        assertThat(response.getBody()).contains("returnUrl");
        assertThat(response.getBody()).contains("next");
    }

    private HttpHeaders authJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Token", API_TOKEN);
        return headers;
    }

    private String createCollection(HttpHeaders headers) {
        Map<String, String> createBody = Map.of(
                "name", "wordlist-test-" + UUID.randomUUID(),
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
                                "endpointHash", 201,
                                "contextHash", 301,
                                "methodHash", 400,
                                "location", "json",
                                "paramName", "next"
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