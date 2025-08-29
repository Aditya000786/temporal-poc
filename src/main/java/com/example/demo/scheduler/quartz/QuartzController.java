package com.example.demo.scheduler.quartz;

import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/quartz")
public class QuartzController {
    
    private static final Logger logger = LoggerFactory.getLogger(QuartzController.class);
    
    @Autowired
    private Scheduler scheduler;
    
    @PostMapping("/trigger/{jobName}")
    public ResponseEntity<String> triggerJob(@PathVariable String jobName) {
        try {
            JobKey jobKey = new JobKey(jobName, "group1");
            if (scheduler.checkExists(jobKey)) {
                scheduler.triggerJob(jobKey);
                return ResponseEntity.ok("Job '" + jobName + "' triggered successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (SchedulerException e) {
            logger.error("Error triggering job", e);
            return ResponseEntity.internalServerError().body("Error triggering job: " + e.getMessage());
        }
    }
    
    @GetMapping("/jobs")
    public ResponseEntity<List<JobInfo>> getAllJobs() {
        try {
            List<JobInfo> jobs = new ArrayList<>();
            
            for (String groupName : scheduler.getJobGroupNames()) {
                for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(groupName))) {
                    JobDetail jobDetail = scheduler.getJobDetail(jobKey);
                    List<? extends Trigger> triggers = scheduler.getTriggersOfJob(jobKey);
                    
                    JobInfo jobInfo = new JobInfo();
                    jobInfo.setJobName(jobKey.getName());
                    jobInfo.setJobGroup(jobKey.getGroup());
                    jobInfo.setJobClass(jobDetail.getJobClass().getSimpleName());
                    jobInfo.setDescription(jobDetail.getDescription());
                    
                    if (!triggers.isEmpty()) {
                        Trigger trigger = triggers.get(0);
                        jobInfo.setNextFireTime(trigger.getNextFireTime());
                        jobInfo.setPreviousFireTime(trigger.getPreviousFireTime());
                        jobInfo.setTriggerState(scheduler.getTriggerState(trigger.getKey()).name());
                    }
                    
                    jobs.add(jobInfo);
                }
            }
            
            return ResponseEntity.ok(jobs);
        } catch (SchedulerException e) {
            logger.error("Error fetching jobs", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/pause/{jobName}")
    public ResponseEntity<String> pauseJob(@PathVariable String jobName) {
        try {
            JobKey jobKey = new JobKey(jobName, "group1");
            if (scheduler.checkExists(jobKey)) {
                scheduler.pauseJob(jobKey);
                return ResponseEntity.ok("Job '" + jobName + "' paused successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (SchedulerException e) {
            logger.error("Error pausing job", e);
            return ResponseEntity.internalServerError().body("Error pausing job: " + e.getMessage());
        }
    }
    
    @PostMapping("/resume/{jobName}")
    public ResponseEntity<String> resumeJob(@PathVariable String jobName) {
        try {
            JobKey jobKey = new JobKey(jobName, "group1");
            if (scheduler.checkExists(jobKey)) {
                scheduler.resumeJob(jobKey);
                return ResponseEntity.ok("Job '" + jobName + "' resumed successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (SchedulerException e) {
            logger.error("Error resuming job", e);
            return ResponseEntity.internalServerError().body("Error resuming job: " + e.getMessage());
        }
    }
    
    public static class JobInfo {
        private String jobName;
        private String jobGroup;
        private String jobClass;
        private String description;
        private Date nextFireTime;
        private Date previousFireTime;
        private String triggerState;
        
        // Getters and setters
        public String getJobName() { return jobName; }
        public void setJobName(String jobName) { this.jobName = jobName; }
        
        public String getJobGroup() { return jobGroup; }
        public void setJobGroup(String jobGroup) { this.jobGroup = jobGroup; }
        
        public String getJobClass() { return jobClass; }
        public void setJobClass(String jobClass) { this.jobClass = jobClass; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public Date getNextFireTime() { return nextFireTime; }
        public void setNextFireTime(Date nextFireTime) { this.nextFireTime = nextFireTime; }
        
        public Date getPreviousFireTime() { return previousFireTime; }
        public void setPreviousFireTime(Date previousFireTime) { this.previousFireTime = previousFireTime; }
        
        public String getTriggerState() { return triggerState; }
        public void setTriggerState(String triggerState) { this.triggerState = triggerState; }
    }
}