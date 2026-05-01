package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ParamStatsResponse(
        @Schema(description = "Original case-sensitive parameter name", example = "redirect_uri")
        String paramName,

        @Schema(description = "Parameter location", example = "query")
        String location,

        @Schema(description = "Number of unique hosts where parameter was observed", example = "42")
        long uniqueHosts,

        @Schema(description = "Number of unique endpoints where parameter was observed", example = "128")
        long uniqueEndpoints,

        @Schema(description = "Number of unique HTTP methods where parameter was observed", example = "2")
        long uniqueMethods,

        @Schema(description = "Number of unique host-endpoint-method-location contexts", example = "256")
        long uniqueContexts,

        @Schema(description = "Calculated probability score", example = "31.42")
        double score
) {
}
