package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Collection deletion response")
public record DeleteCollectionResponse(
        @Schema(description = "Deletion status", example = "deleted")
        String status,

        @Schema(description = "Deleted collection identifier", example = "11111111-1111-1111-1111-111111111111")
        UUID collectionId
) {
}
