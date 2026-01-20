package com.mmt.strategy;

import com.mmt.config.FlightSearchConfig;
import com.mmt.model.Flight;
import com.mmt.model.RouteOption;
import com.mmt.repository.FlightRepository;
import com.mmt.util.TravelTimeCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class OneStopRoutesFinder implements RouteFinderStrategy {

    private static final Logger logger = LoggerFactory.getLogger(OneStopRoutesFinder.class);

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TravelTimeCalculator timeCalculator;

    @Autowired
    private FlightSearchConfig config;

    @Override
    public List<RouteOption> findRoutes(String source, String destination) {
        boolean detailedLogging = config.getDetailed().getLogging().isEnabled();

        if (detailedLogging) {
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("🔍 Finding ONE-STOP routes: {} → {}", source, destination);
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }

        List<Flight> leg1Flights = flightRepository.findByFrom(source);

        if (detailedLogging) {
            logger.info("📍 Found {} flights departing from {}", leg1Flights.size(), source);
        }

        Set<String> viaAirports = leg1Flights.stream()
                .map(Flight::getTo)
                .filter(airport -> !airport.equals(destination))
                .collect(Collectors.toSet());

        if (detailedLogging) {
            logger.info("🔀 Potential via airports: {}", viaAirports);
        }

        if (viaAirports.isEmpty()) {
            if (detailedLogging) {
                logger.warn("⚠️  No via airports available for one-stop routes");
            }
            return Collections.emptyList();
        }

        List<Flight> leg2Flights = flightRepository.findByFromInAndTo(viaAirports, destination);

        if (detailedLogging) {
            logger.info("📍 Found {} flights from via airports to {}", leg2Flights.size(), destination);
        }

        Map<String, List<Flight>> leg2ByAirport = leg2Flights.stream()
                .collect(Collectors.groupingBy(Flight::getFrom));

        Map<String, RouteOption> fastestPerVia = new HashMap<>();
        int totalAttempts = 0;
        int validConnections = 0;

        for (Flight leg1 : leg1Flights) {
            String viaAirport = leg1.getTo();
            List<Flight> connections = leg2ByAirport.get(viaAirport);

            if (connections == null) continue;

            if (detailedLogging) {
                logger.info("\n🛫 Checking connections via {}", viaAirport);
                logger.info("   Leg 1: {} | {} → {} | Depart: {} | Arrive: {} | Duration: {} mins",
                        leg1.getFlightNo(),
                        leg1.getFrom(),
                        leg1.getTo(),
                        formatTime(leg1.getStartTime()),
                        formatTime(leg1.getEndTime()),
                        leg1.getDuration());
            }

            for (Flight leg2 : connections) {
                totalAttempts++;

                if (detailedLogging) {
                    logger.info("   Leg 2: {} | {} → {} | Depart: {} | Arrive: {} | Duration: {} mins",
                            leg2.getFlightNo(),
                            leg2.getFrom(),
                            leg2.getTo(),
                            formatTime(leg2.getStartTime()),
                            formatTime(leg2.getEndTime()),
                            leg2.getDuration());
                }

                int layover = timeCalculator.calculateTotalDuration(leg1.getEndTime(), leg2.getStartTime());

                if (!timeCalculator.isValidConnection(layover)) {
                    if (detailedLogging) {
                        logger.info("   ❌ Connection rejected: layover {} mins < 120 mins", layover);
                    }
                    continue;
                }

                validConnections++;
                int totalTime = timeCalculator.calculateTotalTime(
                        leg1.getDuration(), layover, leg2.getDuration()
                );

                if (detailedLogging) {
                    logger.info("   ✅ Valid connection! Total time: {} mins ({}+{}+{})",
                            totalTime, leg1.getDuration(), layover, leg2.getDuration());
                }

                RouteOption route = new RouteOption(
                        source,
                        destination,
                        Collections.singletonList(viaAirport),
                        Arrays.asList(leg1.getFlightNo(), leg2.getFlightNo()),
                        totalTime
                );

                RouteOption existing = fastestPerVia.get(viaAirport);
                if (existing == null || totalTime < existing.getTotalTime()) {
                    if (detailedLogging) {
                        if (existing != null) {
                            logger.info("   🔄 Updating fastest route via {} (old: {} mins, new: {} mins)",
                                    viaAirport, existing.getTotalTime(), totalTime);
                        } else {
                            logger.info("   ⭐ New fastest route via {}: {} mins", viaAirport, totalTime);
                        }
                    }
                    fastestPerVia.put(viaAirport, route);
                }
            }
        }

        List<RouteOption> routes = new ArrayList<>(fastestPerVia.values());

        if (detailedLogging) {
            logger.info("\n📊 ONE-STOP ROUTES STATISTICS:");
            logger.info("   Total connection attempts: {}", totalAttempts);
            logger.info("   Valid connections found: {}", validConnections);
            logger.info("   Unique via airports with routes: {}", routes.size());

            if (!routes.isEmpty()) {
                logger.info("\n┌────────────────────────────────────────────────────────────┐");
                logger.info("│              ONE-STOP ROUTES SUMMARY (FASTEST PER VIA)     │");
                logger.info("├────────────────────────────────────────────────────────────┤");

                routes.stream()
                        .sorted(Comparator.comparingInt(RouteOption::getTotalTime))
                        .forEach(route -> {
                            String via = route.getVia().get(0);
                            String flights = String.join(" → ", route.getFlightNumbers());
                            logger.info("│ {}→{}→{} | Flights: {} | Time: {} mins",
                                    route.getSource(), via, route.getDestination(),
                                    flights, route.getTotalTime());
                        });

                logger.info("└────────────────────────────────────────────────────────────┘");
            }
        } else {
            logger.info("Found {} one-stop routes from {} to {}", routes.size(), source, destination);
        }

        return routes;
    }

    private String formatTime(int time) {
        int hours = time / 100;
        int minutes = time % 100;
        return String.format("%02d:%02d", hours, minutes);
    }
}