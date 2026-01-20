package com.mmt.util.responsebuilder;

import com.mmt.model.RouteOption;
import java.util.List;
import java.util.Map;

/**
 * Strategy interface for building response formats for different route types
 * Allows easy addition of new response formats without modifying existing code
 */
public interface RouteResponseBuilder {

    /**
     * Checks if this builder can handle the given route type
     */
    boolean canBuild(RouteOption route);

    /**
     * Builds response map for a list of routes
     */
    Map<String, Map<String, Integer>> build(List<RouteOption> routes);
}