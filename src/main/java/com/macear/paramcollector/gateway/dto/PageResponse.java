package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paginated response")
public record PageResponse<T>(
        @Schema(description = "Page items")
        List<T> items,

        @Schema(description = "Current page number, zero-based", example = "0")
        int page,

        @Schema(description = "Page size", example = "20")
        int size,

        @Schema(description = "Total number of items", example = "153")
        long total
) {
}
