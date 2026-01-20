package com.mmt.util;

import com.mmt.config.FlightSearchConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TravelTimeCalculator {

    private static final Logger logger = LoggerFactory.getLogger(TravelTimeCalculator.class);
    private static final int MIN_CONNECTION_TIME = 120;

    @Autowired
    private FlightSearchConfig config;

    /**
     * Converts HHMM format to total minutes since midnight
     * Example: 1110 -> (11 * 60) + 10 = 670 minutes
     * Example: 1415 -> (14 * 60) + 15 = 855 minutes
     */
    public int convertToMinutes(int time) {
        int hours = time / 100;
        int minutes = time % 100;
        return (hours * 60) + minutes;
    }

    /**
     * Calculates flight duration from HHMM start and end times
     * Handles overnight flights (next day arrivals)
     *
     * @param startTime Start time in HHMM format
     * @param endTime End time in HHMM format
     * @return Duration in minutes
     */
    public int calculateTotalDuration(int startTime, int endTime) {
        int startMinutes = convertToMinutes(startTime);
        int endMinutes = convertToMinutes(endTime);

        int duration;
        if (endMinutes < startMinutes) {
            // Overnight flight (arrival next day)
            duration = ((1440) - startMinutes) + endMinutes;
        } else {
            // Same day arrival
            duration = endMinutes - startMinutes;
        }

        if (config.getDetailed().getLogging().isEnabled()) {
            logger.debug("Flight duration: {} ({}) to {} ({}) = {} mins {}",
                    startTime, formatTime(startTime),
                    endTime, formatTime(endTime),
                    duration,
                    endMinutes < startMinutes ? "(overnight)" : "");
        }

        return duration;
    }

    /**
     * Checks if layover meets minimum connection time requirement
     */
    public boolean isValidConnection(int layoverTime) {
        boolean valid = layoverTime >= MIN_CONNECTION_TIME;

        if (config.getDetailed().getLogging().isEnabled()) {
            if (!valid) {
                logger.debug("❌ Invalid connection: layover={} mins < minimum={} mins",
                        layoverTime, MIN_CONNECTION_TIME);
            } else {
                logger.debug("✅ Valid connection: layover={} mins >= minimum={} mins",
                        layoverTime, MIN_CONNECTION_TIME);
            }
        }

        return valid;
    }

    /**
     * Calculates total journey time for one-stop route
     */
    public int calculateTotalTime(int leg1Duration, int layoverTime, int leg2Duration) {
        int total = leg1Duration + layoverTime + leg2Duration;

        if (config.getDetailed().getLogging().isEnabled()) {
            logger.debug("Total time: leg1={} + layover={} + leg2={} = {} mins",
                    leg1Duration, layoverTime, leg2Duration, total);
        }

        return total;
    }

    /**
     * Formats time from HHMM to HH:MM string
     */
    private String formatTime(int time) {
        int hours = time / 100;
        int minutes = time % 100;
        return String.format("%02d:%02d", hours, minutes);
    }

    /**
     * Gets minimum connection time constant
     */
    public int getMinConnectionTime() {
        return MIN_CONNECTION_TIME;
    }
}