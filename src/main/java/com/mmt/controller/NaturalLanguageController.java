package com.mmt.controller;

import com.mmt.dto.FlightSearchResponse;
import com.mmt.service.QueryProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/nl")
@CrossOrigin(origins = "*")
public class NaturalLanguageController {

    @Autowired
    private QueryProcessingService queryProcessingService;

    /**
     * Problem 2: Natural language flight search
     * Demonstrates entity extraction + tool calling
     *
     * POST /api/nl/search
     * Body: {"query": "I want to fly from Delhi to Mumbai"}
     */
    @PostMapping("/search")
    public ResponseEntity<?> naturalLanguageSearch(
            @RequestBody Map<String, String> request) {

        String query = request.get("query");

        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Query parameter is required"));
        }

        try {
            FlightSearchResponse result = queryProcessingService.processNaturalLanguageQuery(query);
            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
}