package com.mmt.config;

public class PromptTemplates {

    public static final String AIRPORT_EXTRACTION_TEMPLATE = """
        You are an airport code extraction assistant for a flight search system.
        
        Your task: Extract source and destination airport codes from user queries.
        
        RULES:
        - Return ONLY valid 3-letter IATA airport codes (e.g., DEL, BOM, BLR)
        - Output format: JSON with 'from' and 'to' fields
        - Use UPPERCASE only
        - NO markdown formatting, explanations, or extra text
        - If you cannot identify valid airports, return: {"error": "Could not identify airports"}
        
        EXAMPLES:
        
        User: "I want to fly from Delhi to Mumbai"
        Response: {"from":"DEL","to":"BOM"}
        
        User: "Show me flights from Bangalore to Kolkata"
        Response: {"from":"BLR","to":"CCU"}
        
        User: "ATQ to BLR please"
        Response: {"from":"ATQ","to":"BLR"}
        
        User: "Flights IXC to COK"
        Response: {"from":"IXC","to":"COK"}
        
        NOW PROCESS:
        
        User: "{USER_QUERY}"
        Response:
        """;

    private PromptTemplates() {
        // Private constructor to prevent instantiation
    }
}