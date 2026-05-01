package com.macear.paramcollector.gateway.controller;

import com.macear.paramcollector.gateway.dto.BatchRequest;
import com.macear.paramcollector.gateway.service.BatchDedupService;
import com.macear.paramcollector.gateway.service.CollectionService;
import com.macear.paramcollector.gateway.service.StatsIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Observations", description = "Upload collected parameter observations")
@RestController
@RequestMapping("/api/v1/collections")
public class ObservationController {
    private static final Logger log = LoggerFactory.getLogger(ObservationController.class);

    private final BatchDedupService dedupService;
    private final CollectionService collectionService;
    private final StatsIngestionService ingestionService;

    public ObservationController(
            BatchDedupService dedupService,
            StatsIngestionService ingestionService,
            CollectionService collectionService) {
        this.dedupService = dedupService;
        this.ingestionService = ingestionService;
        this.collectionService = collectionService;
    }

    @Operation(
            summary = "Upload observations batch",
            description = "Accepts a deduplicated or partially deduplicated batch of parameter observations collected by Burp Suite"
    )
    @PostMapping("/{collectionId}/observations/batch")
    public ResponseEntity<?> uploadBatch(
            @PathVariable UUID collectionId,
            @Valid @RequestBody BatchRequest request
    ) {
        if (!collectionService.exists(collectionId)) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "collection_not_found",
                    "collectionId", collectionId
            ));
        }

        if (!dedupService.tryMarkProcessing(request.getBatchId())) {
            return ResponseEntity.ok(Map.of(
                    "status", "duplicate",
                    "batchId", request.getBatchId()
            ));
        }

        try {
            int acceptedItems = ingestionService.ingest(collectionId, request);
            log.info("Accepted observations batch: collectionId={}, batchId={}, receivedItems={}, acceptedItems={}, deduplicatedItems={}",
                    collectionId,
                    request.getBatchId(),
                    request.getItems().size(),
                    acceptedItems,
                    request.getItems().size() - acceptedItems
            );
            dedupService.markAccepted(request.getBatchId());

            return ResponseEntity.ok(Map.of(
                    "status", "accepted",
                    "batchId", request.getBatchId(),
                    "receivedItems", request.getItems().size(),
                    "acceptedItems", acceptedItems,
                    "deduplicatedItems", request.getItems().size() - acceptedItems
            ));
        } catch (Exception e) {
            dedupService.clear(request.getBatchId());
            log.error(
                    "Failed to process batch: collectionId={}, batchId={}",
                    collectionId,
                    request.getBatchId(),
                    e
            );
            throw e;
        }
    }
}
