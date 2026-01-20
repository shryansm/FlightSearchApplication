package com.mmt.strategy;

import com.mmt.config.FlightSearchConfig;
import com.mmt.model.RouteOption;
import com.mmt.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DirectRoutesFinder implements RouteFinderStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DirectRoutesFinder.class);

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private FlightSearchConfig config;

    @Override
    public List<RouteOption> findRoutes(String source, String destination) {
        boolean detailedLogging = config.getDetailed().getLogging().isEnabled();

        if (detailedLogging) {
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("🔍 Finding DIRECT routes: {} → {}", source, destination);
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }

        List<RouteOption> routes = flightRepository.findByFrom(source).stream()
                .filter(f -> f.getTo().equals(destination))
                .map(flight -> {
                    if (detailedLogging) {
                        logger.info("✈️  Direct Flight: {} | {} → {} | Duration: {} mins",
                                flight.getFlightNo(),
                                flight.getFrom(),
                                flight.getTo(),
                                flight.getDuration());
                    }

                    return new RouteOption(
                            flight.getFrom(),
                            flight.getTo(),
                            Collections.emptyList(),
                            Collections.singletonList(flight.getFlightNo()),
                            flight.getDuration()
                    );
                })
                .collect(Collectors.toList());

        if (detailedLogging) {
            logger.info("📊 Found {} direct route(s)", routes.size());

            if (!routes.isEmpty()) {
                logger.info("┌─────────────────────────────────────────┐");
                logger.info("│       DIRECT ROUTES SUMMARY             │");
                logger.info("├─────────────────────────────────────────┤");
                routes.forEach(route ->
                        logger.info("│ {} | Flight: {} | Time: {} mins",
                                route.getSource() + "→" + route.getDestination(),
                                route.getFlightNumbers().get(0),
                                route.getTotalTime())
                );
                logger.info("└─────────────────────────────────────────┘");
            }
        } else {
            logger.info("Found {} direct routes from {} to {}", routes.size(), source, destination);
        }

        return routes;
    }
}