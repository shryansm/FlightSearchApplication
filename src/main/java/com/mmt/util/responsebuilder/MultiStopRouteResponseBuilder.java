package com.mmt.util.responsebuilder;

import com.mmt.model.RouteOption;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds response format for multi-stop flight routes (1+ stops)
 * Output format:
 * - One-stop: {"ATQ_DEL_BLR": {"2057_819": 365}}
 * - Two-stop: {"ATQ_DEL_BOM_BLR": {"101_202_303": 550}}
 */
@Component
public class MultiStopRouteResponseBuilder implements RouteResponseBuilder {

    @Override
    public boolean canBuild(RouteOption route) {
        return !route.isDirect();
    }

    @Override
    public Map<String, Map<String, Integer>> build(List<RouteOption> routes) {
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();

        for (RouteOption route : routes) {
            String routeKey = buildRouteKey(route);
            String flightKey = buildFlightKey(route);
            result.put(routeKey, Map.of(flightKey, route.getTotalTime()));
        }

        return result;
    }

    private String buildRouteKey(RouteOption route) {
        // Build: SOURCE_VIA1_VIA2_..._DESTINATION
        List<String> parts = new ArrayList<>();
        parts.add(route.getSource());
        parts.addAll(route.getVia());
        parts.add(route.getDestination());
        return String.join("_", parts);
    }

    private String buildFlightKey(RouteOption route) {
        return String.join("_", route.getFlightNumbers());
    }
}