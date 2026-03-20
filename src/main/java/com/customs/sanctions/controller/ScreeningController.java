package com.customs.sanctions.controller;

import com.customs.sanctions.model.ScreeningRequest;
import com.customs.sanctions.model.ScreeningResult;
import com.customs.sanctions.service.SanctionListLoader;
import com.customs.sanctions.service.ScreeningEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for sanctions screening operations.
 * Provides endpoints for single and batch screening, list information,
 * and health checks.
 */
@RestController
public class ScreeningController {

    private static final Logger log = LoggerFactory.getLogger(ScreeningController.class);

    private final ScreeningEngine screeningEngine;
    private final SanctionListLoader listLoader;

    public ScreeningController(ScreeningEngine screeningEngine, SanctionListLoader listLoader) {
        this.screeningEngine = screeningEngine;
        this.listLoader = listLoader;
    }

    /**
     * Screen a single entity against all loaded sanctions lists.
     *
     * POST /screen
     */
    @PostMapping("/screen")
    public ResponseEntity<ScreeningResult> screen(@RequestBody ScreeningRequest request) {
        log.info("Screening entity: '{}' (type={}, country={})",
                request.getEntityName(), request.getEntityType(), request.getCountry());

        if (request.getEntityName() == null || request.getEntityName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        ScreeningResult result = screeningEngine.screen(request);
        return ResponseEntity.ok(result);
    }

    /**
     * Screen multiple entities in a single batch request.
     *
     * POST /screen/batch
     */
    @PostMapping("/screen/batch")
    public ResponseEntity<List<ScreeningResult>> screenBatch(@RequestBody List<ScreeningRequest> requests) {
        log.info("Batch screening {} entities", requests.size());

        if (requests == null || requests.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<ScreeningResult> results = screeningEngine.screenBatch(requests);
        return ResponseEntity.ok(results);
    }

    /**
     * List all loaded sanctions lists with entry counts.
     *
     * GET /lists
     */
    @GetMapping("/lists")
    public ResponseEntity<Map<String, Object>> getLists() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalEntries", listLoader.getTotalEntryCount());
        response.put("sources", listLoader.getListSummary());
        response.put("loadedSources", listLoader.getLoadedSources());
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     *
     * GET /health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("service", "sanctions-screening-engine");
        health.put("timestamp", Instant.now().toString());
        health.put("sanctionListsLoaded", listLoader.getTotalEntryCount() > 0);
        health.put("totalEntries", listLoader.getTotalEntryCount());
        return ResponseEntity.ok(health);
    }
}
