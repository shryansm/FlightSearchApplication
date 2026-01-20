package com.mmt.util;

import com.mmt.config.FlightSearchConfig;
import com.mmt.model.RouteOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class RouteSelector {

    private static final Logger logger = LoggerFactory.getLogger(RouteSelector.class);

    @Autowired
    private FlightSearchConfig config;

    public List<RouteOption> selectTop(List<RouteOption> direct, List<RouteOption> oneStop, int limit) {
        boolean detailedLogging = config.getDetailed().getLogging().isEnabled();

        if (detailedLogging) {
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("🎯 Selecting TOP {} routes from all options", limit);
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("Input: {} direct routes, {} one-stop routes", direct.size(), oneStop.size());
        }

        List<RouteOption> all = new ArrayList<>();
        all.addAll(direct);
        all.addAll(oneStop);

        List<RouteOption> sorted = all.stream()
                .sorted(Comparator.comparingInt(RouteOption::getTotalTime))
                .limit(limit)
                .toList();

        if (detailedLogging) {
            logger.info("\n┌────────────────────────────────────────────────────────────┐");
            logger.info("│              TOP {} FASTEST ROUTES (COMBINED)               │", limit);
            logger.info("├────────────────────────────────────────────────────────────┤");

            for (int i = 0; i < sorted.size(); i++) {
                RouteOption route = sorted.get(i);
                String type = route.isDirect() ? "DIRECT" : route.getStops() + "-STOP";
                String routePath = buildRoutePath(route);
                String flights = String.join(" → ", route.getFlightNumbers());

                logger.info("│ #{} | {} | {} | Flights: {} | Time: {} mins",
                        i + 1, type, routePath, flights, route.getTotalTime());
            }

            logger.info("└────────────────────────────────────────────────────────────┘");
        } else {
            logger.info("Selected top {} routes from {} total options", sorted.size(), all.size());
        }

        return sorted;
    }

    public SeparatedRoutes separate(List<RouteOption> routes) {
        List<RouteOption> direct = new ArrayList<>();
        List<RouteOption> oneStop = new ArrayList<>();

        for (RouteOption route : routes) {
            if (route.isDirect()) {
                direct.add(route);
            } else {
                oneStop.add(route);
            }
        }

        if (config.getDetailed().getLogging().isEnabled()) {
            logger.info("\n📦 Separated routes: {} direct, {} one-stop", direct.size(), oneStop.size());
        }

        return new SeparatedRoutes(direct, oneStop);
    }

    private String buildRoutePath(RouteOption route) {
        if (route.isDirect()) {
            return route.getSource() + "→" + route.getDestination();
        }

        List<String> path = new ArrayList<>();
        path.add(route.getSource());
        path.addAll(route.getVia());
        path.add(route.getDestination());
        return String.join("→", path);
    }

    public static class SeparatedRoutes {
        public final List<RouteOption> direct;
        public final List<RouteOption> oneStop;

        public SeparatedRoutes(List<RouteOption> direct, List<RouteOption> oneStop) {
            this.direct = direct;
            this.oneStop = oneStop;
        }
    }
}