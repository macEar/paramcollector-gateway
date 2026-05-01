package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Request to cleanup less probable parameters from a collection")
public record CleanupCollectionRequest(
        @Min(1)
        @Max(1_000_000)
        @Schema(description = "Number of top-ranked parameters to keep", example = "10000")
        int keepTop,

        @Schema(description = "Optional location filter. If omitted, cleanup is applied globally", example = "query")
        ParamLocation location
) {
}
