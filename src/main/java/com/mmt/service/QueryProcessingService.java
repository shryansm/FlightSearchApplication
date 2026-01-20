package com.mmt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mmt.config.PromptTemplates;
import com.mmt.dto.FlightSearchResponse;
import com.mmt.util.RouteValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class QueryProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(QueryProcessingService.class);

    @Autowired
    private ClaudeApiClient claudeApiClient;

    @Autowired
    private FlightSearchService flightSearchService;

    @Autowired
    private RouteValidator validator;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public FlightSearchResponse processNaturalLanguageQuery(String userQuery) {
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("🧠 Processing natural language query");
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("User query: \"{}\"", userQuery);

        try {
            // Extract airports using LLM
            Map<String, String> airports = extractAirportCodes(userQuery);

            String from = airports.get("from");
            String to = airports.get("to");

            logger.info("✅ Successfully extracted airports: {} → {}", from, to);

            // Call flight search tool
            return flightSearchService.findFastestRoutes(from, to);

        } catch (Exception e) {
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("❌ ERROR processing natural language query");
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("Query: {}", userQuery);
            logger.error("Error: {}", e.getMessage());
            logger.error("Stack trace:", e);
            throw e;
        }
    }

    private Map<String, String> extractAirportCodes(String userQuery) {
        logger.info("🔍 Extracting airport codes from query...");

        try {
            // Build prompt
            String prompt = PromptTemplates.AIRPORT_EXTRACTION_TEMPLATE
                    .replace("{USER_QUERY}", userQuery.trim());

            logger.debug("Prompt template applied");

            // Call Claude
            String rawResponse = claudeApiClient.sendMessage(prompt);
            logger.debug("Raw Claude response: {}", rawResponse);

            // Parse response
            Map<String, String> result = parseResponse(rawResponse);
            logger.info("✅ Airport extraction successful");

            return result;

        } catch (Exception e) {
            logger.error("❌ Failed to extract airport codes");
            logger.error("Error: {}", e.getMessage());
            throw new RuntimeException("Failed to extract airport codes: " + e.getMessage(), e);
        }
    }

    private Map<String, String> parseResponse(String rawResponse) {
        logger.debug("📝 Parsing Claude response...");

        try {
            String cleanedResponse = rawResponse.trim()
                    .replaceAll("```json\\s*", "")
                    .replaceAll("```\\s*", "")
                    .trim();

            logger.debug("Cleaned response: {}", cleanedResponse);

            Map<String, String> result = objectMapper.readValue(cleanedResponse, Map.class);

            if (result.containsKey("error")) {
                logger.error("❌ Claude returned an error: {}", result.get("error"));
                throw new IllegalArgumentException(result.get("error"));
            }

            String from = result.get("from");
            String to = result.get("to");

            if (from == null || from.trim().isEmpty()) {
                throw new IllegalArgumentException("Could not identify source airport");
            }

            if (to == null || to.trim().isEmpty()) {
                throw new IllegalArgumentException("Could not identify destination airport");
            }

            if (!validator.isValid(from) || !validator.isValid(to)) {
                logger.error("❌ Invalid airport code format - from: {}, to: {}", from, to);
                throw new IllegalArgumentException("Invalid airport code format");
            }

            logger.debug("✅ Parsed airports: from={}, to={}", from, to);

            return Map.of(
                    "from", from.toUpperCase(),
                    "to", to.toUpperCase()
            );

        } catch (IllegalArgumentException e) {
            logger.warn("⚠️  Validation error: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            logger.error("❌ Failed to parse response");
            logger.error("Raw response: {}", rawResponse);
            logger.error("Error: {}", e.getMessage());
            throw new RuntimeException("Failed to parse Claude response: " + rawResponse, e);
        }
    }
}