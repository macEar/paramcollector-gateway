package com.macear.paramcollector.gateway.controller;

import com.macear.paramcollector.gateway.dto.*;
import com.macear.paramcollector.gateway.service.CollectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestParam;
import com.macear.paramcollector.gateway.dto.PageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Collections", description = "Manage parameter collections")
@RestController
@RequestMapping("/api/v1/collections")
public class CollectionController {

    private static final Logger log = LoggerFactory.getLogger(CollectionController.class);
    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @Operation(summary = "Create collection")
    @PostMapping
    public CollectionResponse create(@Valid @RequestBody CreateCollectionRequest request) {
        return collectionService.create(request);
    }

    @Operation(summary = "List collections")
    @GetMapping
    public PageResponse<CollectionResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);

        return collectionService.list(safePage, safeSize);
    }

    @Operation(summary = "Delete collection")
    @DeleteMapping("/{collectionId}")
    public ResponseEntity<?> delete(@PathVariable UUID collectionId) {
        boolean deleted = collectionService.delete(collectionId);

        if (!deleted) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "collection_not_found",
                    "collectionId", collectionId
            ));
        }

        log.info("Collection deleted: collectionId={}", collectionId);

        return ResponseEntity.ok(
                new DeleteCollectionResponse("deleted", collectionId)
        );
    }

    @Operation(summary = "Cleanup collection")
    @PostMapping("/{collectionId}/cleanup")
    public ResponseEntity<?> cleanup(
            @PathVariable UUID collectionId,
            @Valid @RequestBody CleanupCollectionRequest request
            ) {
        String location = request.location() == null ? null : request.location().name();

        try {
            boolean ok = collectionService.cleanup(
                    collectionId,
                    request.keepTop(),
                    location
            );

            if (!ok) {
                return ResponseEntity.status(404).body(Map.of(
                        "error", "collection_not_found",
                        "collectionId", collectionId
                ));
            }

            log.info("Collection cleanup scheduled: collectionId={}, keepTop={}, location={}",
                    collectionId,
                    request.keepTop(),
                    location
            );
        } catch (Exception e) {
            log.error(
                    "Cleanup failed: collectionId={}, keepTop={}, location={}",
                    collectionId,
                    request.keepTop(),
                    location,
                    e
            );
            throw e;
        }

        return ResponseEntity.ok(new CleanupCollectionResponse(
                "cleanup_scheduled",
                collectionId,
                request.keepTop(),
                location
        ));
    }
}
