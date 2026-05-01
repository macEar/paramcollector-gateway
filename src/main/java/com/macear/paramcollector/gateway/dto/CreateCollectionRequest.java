package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to create a new parameter collection")
public record CreateCollectionRequest(
        @NotBlank
        @Schema(description = "Collection name", example = "Acme bounty params")
        String name,

        @Schema(description = "Optional collection description", example = "Parameter dictionary for Acme testing")
        String description
) {
}
