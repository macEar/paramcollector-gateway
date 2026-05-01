package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Collection cleanup response")
public record CleanupCollectionResponse(
        @Schema(description = "Cleanup status", example = "cleanup_scheduled")
        String status,

        @Schema(description = "Collection identifier", example = "11111111-1111-1111-1111-111111111111")
        UUID collectionId,

        @Schema(description = "Number of top-ranked parameters kept", example = "10000")
        int keepTop,

        @Schema(description = "Location filter used for cleanup", example = "query", nullable = true)
        String location
) {
}
