package com.mmt.util;

import org.springframework.stereotype.Component;

@Component
public class RouteValidator {

    public void validate(String source, String destination) {
        if (!isValid(source)) {
            throw new IllegalArgumentException("Invalid source: " + source);
        }
        if (!isValid(destination)) {
            throw new IllegalArgumentException("Invalid destination: " + destination);
        }
        if (source.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("Source and destination must be different");
        }
    }

    public boolean isValid(String code) {
        return code != null && code.matches("[A-Z]{3}");
    }
}