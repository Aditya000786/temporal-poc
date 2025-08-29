package com.example.demo.scheduler.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SimpleJob implements Job {
    
    private static final Logger logger = LoggerFactory.getLogger(SimpleJob.class);
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String jobName = context.getJobDetail().getKey().getName();
        logger.info("🔄 Executing Simple Job: {} at {}", jobName, LocalDateTime.now());
        
        try {
            // Simulate some work
            Thread.sleep(2000);
            logger.info("✅ Simple Job completed: {}", jobName);
        } catch (InterruptedException e) {
            logger.error("❌ Simple Job interrupted: {}", jobName, e);
            Thread.currentThread().interrupt();
        }
    }
}