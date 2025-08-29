package com.example.demo.scheduler.quartz;

import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfiguration {
    
    // Simple Job - runs every 30 seconds
    @Bean
    public JobDetail simpleJobDetail() {
        return JobBuilder.newJob(SimpleJob.class)
                .withIdentity("simpleJob", "group1")
                .withDescription("A simple recurring job")
                .storeDurably()
                .build();
    }
    
    @Bean
    public Trigger simpleJobTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(simpleJobDetail())
                .withIdentity("simpleJobTrigger", "group1")
                .withDescription("Simple job trigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(30)
                        .repeatForever())
                .build();
    }
    
    // Email Job - runs every 2 minutes with data
    @Bean
    public JobDetail emailJobDetail() {
        JobDataMap dataMap = new JobDataMap();
        dataMap.put("emailTo", "admin@example.com");
        dataMap.put("subject", "System Status Report");
        dataMap.put("body", "This is an automated system status email.");
        
        return JobBuilder.newJob(EmailJob.class)
                .withIdentity("emailJob", "group1")
                .withDescription("Email notification job")
                .usingJobData(dataMap)
                .storeDurably()
                .build();
    }
    
    @Bean
    public Trigger emailJobTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(emailJobDetail())
                .withIdentity("emailJobTrigger", "group1")
                .withDescription("Email job trigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInMinutes(2)
                        .repeatForever())
                .startNow()
                .build();
    }
    
    // Data Processing Job - runs daily at 2:30 AM using cron
    @Bean
    public JobDetail dataProcessingJobDetail() {
        return JobBuilder.newJob(DataProcessingJob.class)
                .withIdentity("dataProcessingJob", "group2")
                .withDescription("Daily data processing job")
                .storeDurably()
                .build();
    }
    
    @Bean
    public Trigger dataProcessingJobTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(dataProcessingJobDetail())
                .withIdentity("dataProcessingJobTrigger", "group2")
                .withDescription("Daily data processing trigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 30 2 * * ?")) // 2:30 AM daily
                .build();
    }
    
    // Demo Cron Job - runs every minute for testing
    @Bean
    public JobDetail demoCronJobDetail() {
        return JobBuilder.newJob(DataProcessingJob.class)
                .withIdentity("demoCronJob", "demo")
                .withDescription("Demo cron job - runs every minute")
                .storeDurably()
                .build();
    }
    
    @Bean
    public Trigger demoCronJobTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(demoCronJobDetail())
                .withIdentity("demoCronJobTrigger", "demo")
                .withDescription("Demo cron trigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?")) // Every minute
                .build();
    }
}