package com.mmt.controller;

import com.mmt.dto.FlightSearchResponse;
import com.mmt.service.FlightSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/flights")
@CrossOrigin(origins = "*")
public class FlightSearchController {

    @Autowired
    private FlightSearchService flightSearchService;

    /**
     * Problem 1: Direct flight search using airport codes
     *
     * GET /api/flights/search?from=ATQ&to=BLR
     */
    @GetMapping("/search")
    public ResponseEntity<FlightSearchResponse> searchFlights(
            @RequestParam String from,
            @RequestParam String to) {

        FlightSearchResponse result = flightSearchService.findFastestRoutes(
                from.toUpperCase(),
                to.toUpperCase()
        );

        return ResponseEntity.ok(result);
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Flight Search API"
        ));
    }
}