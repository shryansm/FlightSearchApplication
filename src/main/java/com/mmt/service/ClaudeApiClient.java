package com.mmt.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClaudeApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ClaudeApiClient.class);

    @Value("${anthropic.api.key}")
    private String apiKey;

    @Value("${anthropic.api.url}")
    private String apiUrl;

    @Value("${anthropic.api.model}")
    private String model;

    @Value("${anthropic.api.version}")
    private String apiVersion;

    private final RestTemplate restTemplate = new RestTemplate();

    public String sendMessage(String userMessage) {
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("📤 Sending request to Claude API");
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("API URL: {}", apiUrl);
        logger.info("Model: {}", model);
        logger.info("API Version: {}", apiVersion);
        logger.info("API Key (masked): {}...{}",
                apiKey != null && apiKey.length() > 8 ? apiKey.substring(0, 8) : "MISSING",
                apiKey != null && apiKey.length() > 8 ? apiKey.substring(apiKey.length() - 4) : "");
        logger.info("User message length: {} characters", userMessage.length());
        logger.debug("Full user message: {}", userMessage);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key", apiKey);
            headers.set("anthropic-version", apiVersion);

            logger.debug("Request headers: {}", headers);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("max_tokens", 1000);

            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", userMessage);
            requestBody.put("messages", List.of(message));

            logger.debug("Request body: {}", requestBody);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.info("Making API call...");
            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            logger.info("✅ API call successful! Status: {}", response.getStatusCode());
            logger.debug("Response body: {}", response.getBody());

            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("content")) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) responseBody.get("content");
                if (!content.isEmpty()) {
                    String text = (String) content.get(0).get("text");
                    logger.info("📥 Received response from Claude ({} characters)", text.length());
                    logger.debug("Claude response: {}", text);
                    return text;
                }
            }

            logger.error("❌ Unexpected response structure: {}", responseBody);
            throw new RuntimeException("Unexpected response structure from Claude API");

        } catch (HttpClientErrorException e) {
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("❌ HTTP ERROR calling Claude API");
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("Status Code: {}", e.getStatusCode());
            logger.error("Status Text: {}", e.getStatusText());
            logger.error("Response Body: {}", e.getResponseBodyAsString());
            logger.error("Headers: {}", e.getResponseHeaders());

            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                logger.error("\n⚠️  AUTHENTICATION ERROR - Common causes:");
                logger.error("   1. Invalid API key in application.properties");
                logger.error("   2. API key not set (check anthropic.api.key property)");
                logger.error("   3. API key expired or revoked");
                logger.error("   4. Check your API key at: https://console.anthropic.com/settings/keys");
                logger.error("\nCurrent API key (masked): {}...{}",
                        apiKey != null && apiKey.length() > 8 ? apiKey.substring(0, 8) : "MISSING",
                        apiKey != null && apiKey.length() > 8 ? apiKey.substring(apiKey.length() - 4) : "");
            }

            throw new RuntimeException("Error calling Claude API: " + e.getStatusCode() + " " + e.getStatusText() + ": " + e.getResponseBodyAsString(), e);

        } catch (Exception e) {
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("❌ UNEXPECTED ERROR calling Claude API");
            logger.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.error("Error type: {}", e.getClass().getName());
            logger.error("Error message: {}", e.getMessage());
            logger.error("Stack trace:", e);

            throw new RuntimeException("Error calling Claude API: " + e.getMessage(), e);
        }
    }
}