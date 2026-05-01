package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Parameter collection")
public record CollectionResponse(
        @Schema(description = "Collection identifier", example = "11111111-1111-1111-1111-111111111111")
        UUID collectionId,

        @Schema(description = "Collection name", example = "Acme bounty params")
        String name,

        @Schema(description = "Collection description", example = "Parameter dictionary for Acme testing")
        String description
) {
}
