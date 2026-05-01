package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public class BatchRequest {

    @NotNull
    @Schema(
            description = "Unique batch identifier used for deduplication",
            example = "11111111-1111-1111-1111-111111111111"
    )
    private UUID batchId;

    @Valid
    @NotEmpty
    @Size(max = 5_000)
    @Schema(description = "Observation items")
    private List<ObservationItem> items;

    public UUID getBatchId() { return batchId; }
    public void setBatchId(UUID batchId) { this.batchId = batchId; }

    public List<ObservationItem> getItems() { return items; }
    public void setItems(List<ObservationItem> items) { this.items = items; }
}
