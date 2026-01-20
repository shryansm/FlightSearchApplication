package com.mmt.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Collections;
import java.util.List;

@Data
@AllArgsConstructor
public class RouteOption {
    private String source;
    private String destination;
    private List<String> via;  // List of intermediate airports (empty for direct)
    private List<String> flightNumbers;
    private int totalTime;

    public boolean isDirect() {
        return via == null || via.isEmpty();
    }

    public int getStops() {
        return via == null ? 0 : via.size();
    }
}