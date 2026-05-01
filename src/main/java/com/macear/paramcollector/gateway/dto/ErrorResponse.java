package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error response")
public record ErrorResponse(
        @Schema(description = "Machine-readable error code", example = "validation_error")
        String error,

        @Schema(description = "Human-readable error message", example = "items[0].paramName: must not be null")
        String message
) {
}
