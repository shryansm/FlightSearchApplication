package com.mmt.util.responsebuilder;

import com.mmt.dto.FlightSearchResponse;
import com.mmt.model.RouteOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates response building using pluggable response builders
 * Follows Open/Closed Principle - open for extension, closed for modification
 */
@Component
public class ResponseBuilder {

    private final List<RouteResponseBuilder> responseBuilders;

    @Autowired
    public ResponseBuilder(List<RouteResponseBuilder> responseBuilders) {
        this.responseBuilders = responseBuilders;
    }

    /**
     * Builds FlightSearchResponse by delegating to appropriate response builders
     * Automatically groups routes by type and applies correct builder
     */
    public FlightSearchResponse build(List<RouteOption> direct, List<RouteOption> oneStop) {
        List<Map<String, Map<String, Integer>>> result = new ArrayList<>();

        // Combine all routes
        List<RouteOption> allRoutes = new ArrayList<>();
        allRoutes.addAll(direct);
        allRoutes.addAll(oneStop);

        // Group routes by their builder
        Map<RouteResponseBuilder, List<RouteOption>> routesByBuilder = groupByBuilder(allRoutes);

        // Build response for each group
        for (Map.Entry<RouteResponseBuilder, List<RouteOption>> entry : routesByBuilder.entrySet()) {
            RouteResponseBuilder builder = entry.getKey();
            List<RouteOption> routes = entry.getValue();

            if (!routes.isEmpty()) {
                result.add(builder.build(routes));
            }
        }

        return new FlightSearchResponse(result);
    }

    /**
     * Groups routes by which response builder can handle them
     * Maintains order: direct routes first, then multi-stop
     */
    private Map<RouteResponseBuilder, List<RouteOption>> groupByBuilder(List<RouteOption> routes) {
        Map<RouteResponseBuilder, List<RouteOption>> grouped = new LinkedHashMap<>();

        // Separate direct and multi-stop to maintain order
        List<RouteOption> directRoutes = routes.stream()
                .filter(RouteOption::isDirect)
                .collect(Collectors.toList());

        List<RouteOption> multiStopRoutes = routes.stream()
                .filter(r -> !r.isDirect())
                .collect(Collectors.toList());

        // Find builder for direct routes
        if (!directRoutes.isEmpty()) {
            RouteResponseBuilder directBuilder = findBuilder(directRoutes.get(0));
            if (directBuilder != null) {
                grouped.put(directBuilder, directRoutes);
            }
        }

        // Find builder for multi-stop routes
        if (!multiStopRoutes.isEmpty()) {
            RouteResponseBuilder multiStopBuilder = findBuilder(multiStopRoutes.get(0));
            if (multiStopBuilder != null) {
                grouped.put(multiStopBuilder, multiStopRoutes);
            }
        }

        return grouped;
    }

    /**
     * Finds the appropriate response builder for a route
     */
    private RouteResponseBuilder findBuilder(RouteOption route) {
        return responseBuilders.stream()
                .filter(builder -> builder.canBuild(route))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No response builder found for route type: " + route.getStops() + " stops"
                ));
    }
}