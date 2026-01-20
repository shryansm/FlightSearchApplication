package com.mmt.service;

import com.mmt.config.FlightSearchConfig;
import com.mmt.dto.FlightSearchResponse;
import com.mmt.model.RouteOption;
import com.mmt.strategy.DirectRoutesFinder;
import com.mmt.strategy.OneStopRoutesFinder;
import com.mmt.util.responsebuilder.ResponseBuilder;
import com.mmt.util.RouteSelector;
import com.mmt.util.RouteValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightSearchService {

    private static final Logger logger = LoggerFactory.getLogger(FlightSearchService.class);

    @Autowired
    private RouteValidator validator;

    @Autowired
    private DirectRoutesFinder directFinder;

    @Autowired
    private OneStopRoutesFinder oneStopFinder;

    @Autowired
    private RouteSelector selector;

    @Autowired
    private ResponseBuilder builder;

    @Autowired
    private FlightSearchConfig config;

    public FlightSearchResponse findFastestRoutes(String source, String destination) {
        boolean detailedLogging = config.getDetailed().getLogging().isEnabled();

        if (detailedLogging) {
            logger.info("\n\n");
            logger.info("╔════════════════════════════════════════════════════════════╗");
            logger.info("║          FLIGHT SEARCH REQUEST                             ║");
            logger.info("╠════════════════════════════════════════════════════════════╣");
            logger.info("║  Source:      {}                                        ║", source);
            logger.info("║  Destination: {}                                        ║", destination);
            logger.info("╚════════════════════════════════════════════════════════════╝");
        } else {
            logger.info("Flight search: {} → {}", source, destination);
        }

        long startTime = System.currentTimeMillis();

        validator.validate(source, destination);

        List<RouteOption> direct = directFinder.findRoutes(source, destination);
        List<RouteOption> oneStop = oneStopFinder.findRoutes(source, destination);

        List<RouteOption> top5 = selector.selectTop(direct, oneStop, 5);
        RouteSelector.SeparatedRoutes separated = selector.separate(top5);

        FlightSearchResponse response = builder.build(separated.direct, separated.oneStop);

        long endTime = System.currentTimeMillis();

        if (detailedLogging) {
            logger.info("\n╔════════════════════════════════════════════════════════════╗");
            logger.info("║          SEARCH COMPLETED                                  ║");
            logger.info("╠════════════════════════════════════════════════════════════╣");
            logger.info("║  Total routes returned: {}                               ║", top5.size());
            logger.info("║  Processing time: {} ms                                 ║", endTime - startTime);
            logger.info("╚════════════════════════════════════════════════════════════╝\n\n");
        } else {
            logger.info("Search completed: {} routes found in {} ms", top5.size(), endTime - startTime);
        }

        return response;
    }
}