package com.mmt.strategy;

import com.mmt.model.RouteOption;
import java.util.List;

/**
 * Strategy interface for finding different types of routes
 * Allows easy extension for multi-stop routes in future
 */
public interface RouteFinderStrategy {
    List<RouteOption> findRoutes(String source, String destination);
}