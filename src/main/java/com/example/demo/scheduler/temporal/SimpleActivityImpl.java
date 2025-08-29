package com.example.demo.scheduler.temporal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class SimpleActivityImpl implements SimpleActivity {
    
    private static final Logger logger = LoggerFactory.getLogger(SimpleActivityImpl.class);
    
    @Override
    public String validateInput(String input) {
        logger.info("🔍 Validating input: {}", input);
        
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }
        
        // Simulate validation processing
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String validated = input.trim().toUpperCase();
        logger.info("✅ Input validation completed: {}", validated);
        return validated;
    }
    
    @Override
    public String processData(String data) {
        logger.info("⚙️  Processing data: {}", data);
        
        // Simulate data processing
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String processed = "PROCESSED_" + data + "_" + UUID.randomUUID().toString().substring(0, 8);
        logger.info("✅ Data processing completed: {}", processed);
        return processed;
    }
    
    @Override
    public String generateResult(String processedData) {
        logger.info("📄 Generating result for: {}", processedData);
        
        // Simulate result generation
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String result = String.format("RESULT[%s]_AT_%s", processedData, LocalDateTime.now());
        logger.info("✅ Result generation completed: {}", result);
        return result;
    }
}