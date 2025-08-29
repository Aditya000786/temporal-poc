package com.example.demo.scheduler.quartz;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EmailJob implements Job {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailJob.class);
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String jobName = context.getJobDetail().getKey().getName();
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        
        String emailTo = dataMap.getString("emailTo");
        String subject = dataMap.getString("subject");
        String body = dataMap.getString("body");
        
        logger.info("📧 Executing Email Job: {} at {}", jobName, LocalDateTime.now());
        logger.info("📧 Sending email to: {}", emailTo);
        logger.info("📧 Subject: {}", subject);
        
        try {
            // Simulate email sending
            Thread.sleep(1500);
            logger.info("✅ Email sent successfully to: {}", emailTo);
        } catch (InterruptedException e) {
            logger.error("❌ Email job interrupted: {}", jobName, e);
            Thread.currentThread().interrupt();
        }
    }
}