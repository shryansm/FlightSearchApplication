package com.mmt.controller;

import com.mmt.config.ConcurrentRequestConfig;
import com.mmt.dto.FlightSearchResponse;
import com.mmt.service.ConcurrentHttpClient;
import com.mmt.service.FlightSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/concurrent")
@CrossOrigin(origins = "*")
public class ConcurrentRequestController {

    @Autowired
    private ConcurrentHttpClient concurrentClient;

    /**
     * Problem 1: Direct flight search using airport codes
     *
     * GET /api/flights/search?from=ATQ&to=BLR
     */
    @GetMapping("/request")
    public ResponseEntity<String> handleConcurrent(){
        var startTime = System.nanoTime();
        var requests = ConcurrentRequestConfig.requests;
        for(var request : requests){
            concurrentClient.invokeHttp(request, startTime);
        }
        var endTime = System.nanoTime();
        var timeSpan = (endTime - startTime)/(1000 * 1000 * 1000);
        System.out.println("Time taken = " + timeSpan);
        return ResponseEntity.ok(timeSpan + " s");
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