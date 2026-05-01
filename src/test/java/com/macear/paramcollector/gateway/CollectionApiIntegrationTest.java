package com.macear.paramcollector.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CollectionApiIntegrationTest extends IntegrationTestBase {

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void shouldCreateAndListCollections() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Token", API_TOKEN);

        Map<String, String> createBody = Map.of(
                "name", "integration-test",
                "description", "created from integration test"
        );

        ResponseEntity<Map> createResponse = restTemplate.exchange(
                baseUrl() + "/api/v1/collections",
                HttpMethod.POST,
                new HttpEntity<>(createBody, headers),
                Map.class
        );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResponse.getBody()).containsKey("collectionId");

        ResponseEntity<Map> listResponse = restTemplate.exchange(
                baseUrl() + "/api/v1/collections?page=0&size=20",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );

        assertThat(listResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResponse.getBody()).containsKey("items");
        assertThat(listResponse.getBody()).containsEntry("page", 0);
        assertThat(listResponse.getBody()).containsEntry("size", 20);
    }
}
