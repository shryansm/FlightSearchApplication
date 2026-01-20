package com.mmt.service;

import com.mmt.config.PromptTemplates;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildAirportExtractionPrompt(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            throw new IllegalArgumentException("User query cannot be empty");
        }

        return PromptTemplates.AIRPORT_EXTRACTION_TEMPLATE
                .replace("{USER_QUERY}", userQuery.trim());
    }
}