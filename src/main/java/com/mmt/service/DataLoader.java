package com.mmt.service;

import com.mmt.model.Flight;
import com.mmt.repository.FlightRepository;
import com.mmt.util.TravelTimeCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TravelTimeCalculator timeCalculator;

    @Override
    public void run(String... args) throws Exception {
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("📂 Loading flight data from CSV...");
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // Clear existing data
        long deletedCount = flightRepository.count();
        flightRepository.deleteAll();
        logger.info("🗑️  Deleted {} existing flights from database", deletedCount);

        ClassPathResource resource = new ClassPathResource("data/data.csv");

        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            int count = 0;
            int errors = 0;

            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");

                if (fields.length != 5) {
                    logger.warn("⚠️  Skipping invalid line (expected 5 fields, got {}): {}",
                            fields.length, line);
                    errors++;
                    continue;
                }

                try {
                    Flight flight = new Flight();
                    flight.setFlightNo(fields[0].trim());
                    flight.setFrom(fields[1].trim());
                    flight.setTo(fields[2].trim());

                    int startTime = Integer.parseInt(fields[3].trim());
                    int endTime = Integer.parseInt(fields[4].trim());

                    flight.setStartTime(startTime);
                    flight.setEndTime(endTime);

                    // CRITICAL: Use TravelTimeCalculator to calculate duration
                    int duration = timeCalculator.calculateTotalDuration(startTime, endTime);
                    flight.setDuration(duration);

                    // Log first few flights for verification
                    if (count < 5) {
                        logger.info("✈️  Sample flight {}: {} {} → {} | {} to {} | Duration: {} mins",
                                count + 1,
                                flight.getFlightNo(),
                                flight.getFrom(),
                                flight.getTo(),
                                formatTime(flight.getStartTime()),
                                formatTime(flight.getEndTime()),
                                flight.getDuration());
                    }

                    flightRepository.save(flight);
                    count++;

                } catch (NumberFormatException e) {
                    logger.error("❌ Error parsing numbers in line: {}", line, e);
                    errors++;
                }
            }

            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            logger.info("✅ Successfully loaded {} flights into MongoDB", count);
            if (errors > 0) {
                logger.warn("⚠️  Encountered {} errors during loading", errors);
            }
            logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            // Verify a specific flight for debugging
            verifyFlightData();

        } catch (Exception e) {
            logger.error("❌ Failed to load flight data", e);
            throw e;
        }
    }

    /**
     * Verify specific flights to ensure correct duration calculation
     */
    private void verifyFlightData() {
        logger.info("\n📊 Verifying sample flights:");

        // Verify flight 6845 (ATQ -> BLR)
        Flight flight6845 = flightRepository.findByFlightNo("6845").stream()
                .filter(f -> f.getFrom().equals("ATQ") && f.getTo().equals("BLR"))
                .findFirst()
                .orElse(null);

        if (flight6845 != null) {
            logger.info("   Flight 6845: {} → {} | Start: {} | End: {} | Duration: {} mins {}",
                    flight6845.getFrom(),
                    flight6845.getTo(),
                    formatTime(flight6845.getStartTime()),
                    formatTime(flight6845.getEndTime()),
                    flight6845.getDuration(),
                    flight6845.getDuration() == 185 ? "✅" : "❌ Expected 185");
        }

        // Verify flight 2057 (ATQ -> DEL)
        Flight flight2057 = flightRepository.findByFlightNo("2057").stream()
                .filter(f -> f.getFrom().equals("ATQ") && f.getTo().equals("DEL"))
                .findFirst()
                .orElse(null);

        if (flight2057 != null) {
            logger.info("   Flight 2057: {} → {} | Start: {} | End: {} | Duration: {} mins",
                    flight2057.getFrom(),
                    flight2057.getTo(),
                    formatTime(flight2057.getStartTime()),
                    formatTime(flight2057.getEndTime()),
                    flight2057.getDuration());
        }

        logger.info("");
    }

    private String formatTime(int time) {
        int hours = time / 100;
        int minutes = time % 100;
        return String.format("%02d:%02d", hours, minutes);
    }
}