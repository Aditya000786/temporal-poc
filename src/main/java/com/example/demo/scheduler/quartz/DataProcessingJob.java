package com.example.demo.scheduler.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
public class DataProcessingJob implements Job {
    
    private static final Logger logger = LoggerFactory.getLogger(DataProcessingJob.class);
    private final Random random = new Random();
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String jobName = context.getJobDetail().getKey().getName();
        logger.info("🔍 Executing Data Processing Job: {} at {}", jobName, LocalDateTime.now());
        
        try {
            // Simulate data processing steps
            int recordCount = random.nextInt(1000) + 100;
            logger.info("📊 Processing {} records...", recordCount);
            
            Thread.sleep(3000); // Simulate processing time
            
            int processedCount = recordCount - random.nextInt(10);
            int errorCount = recordCount - processedCount;
            
            logger.info("✅ Data Processing completed:");
            logger.info("   - Total records: {}", recordCount);
            logger.info("   - Successfully processed: {}", processedCount);
            logger.info("   - Errors: {}", errorCount);
            
        } catch (InterruptedException e) {
            logger.error("❌ Data Processing Job interrupted: {}", jobName, e);
            Thread.currentThread().interrupt();
        }
    }
}