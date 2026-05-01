package com.macear.paramcollector.gateway.controller;

import com.macear.paramcollector.gateway.dto.PageResponse;
import com.macear.paramcollector.gateway.dto.ParamLocation;
import com.macear.paramcollector.gateway.dto.ParamStatsResponse;
import com.macear.paramcollector.gateway.dto.ParamStatsSort;
import com.macear.paramcollector.gateway.service.StatsQueryService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Tag(name = "Statistics", description = "Query parameter statistics and wordlists")
@RestController
@RequestMapping("/api/v1/collections")
public class StatsController {

    private final StatsQueryService statsQueryService;

    public StatsController(StatsQueryService statsQueryService) {
        this.statsQueryService = statsQueryService;
    }

    @Operation(summary = "Get parameter statistics")
    @GetMapping("/{collectionId}/params")
    public PageResponse<ParamStatsResponse> getParams(
            @PathVariable UUID collectionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "score") ParamStatsSort sort,
            @RequestParam(defaultValue = "desc") String direction,
            @Parameter(
                    description = "Optional list of parameter locations", example = "query,json,body_form,multipart"
            )
            @RequestParam(required = false) List<ParamLocation> locations
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 1_000);
        String safeDirection = direction.equalsIgnoreCase("asc") ? "ASC" : "DESC";

        return statsQueryService.getParams(
                collectionId,
                safePage,
                safeSize,
                sort,
                safeDirection,
                locations);
    }

    @Operation(summary = "Download wordlist")
    @GetMapping(value = "/{collectionId}/wordlist")
    public ResponseEntity<StreamingResponseBody> getWordlist(
            @PathVariable UUID collectionId,
            @RequestParam(defaultValue = "1000") int limit,
            @Parameter(
                    description = "Optional list of parameter locations", example = "query,json,body_form,multipart"
            )
            @RequestParam(required = false) List<ParamLocation> locations
    ) {
        int safeLimit = Math.clamp(limit, 1, 10_000);
        String filename = "wordlist_" + collectionId + ".txt";

        StreamingResponseBody stream = outputStream -> {
            try (Writer writer = new BufferedWriter(
                    new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)
            )) {
                statsQueryService.streamWordlist(
                        collectionId,
                        safeLimit,
                        locations,
                        writer
                );

                writer.flush();
            }
        };

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(stream);
    }
}
