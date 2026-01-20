package com.mmt.util.responsebuilder;

import com.mmt.model.RouteOption;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds response format for direct flight routes (no stops)
 * Output format: {"ATQ_BLR": {"6845": 185}}
 */
@Component
public class DirectRouteResponseBuilder implements RouteResponseBuilder {

    @Override
    public boolean canBuild(RouteOption route) {
        return route.isDirect();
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
        return route.getSource() + "_" + route.getDestination();
    }

    private String buildFlightKey(RouteOption route) {
        return String.join("_", route.getFlightNumbers());
    }
}