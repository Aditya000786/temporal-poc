package com.example.demo.scheduler.temporal;

import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

public class SimpleWorkflowImpl implements SimpleWorkflow {
    
    private static final Logger logger = Workflow.getLogger(SimpleWorkflowImpl.class);
    
    private final SimpleActivity activity = Workflow.newActivityStub(
            SimpleActivity.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofMinutes(2))
                    .build()
    );
    
    @Override
    public String processSimpleTask(String input) {
        logger.info("🔄 Starting Simple Workflow with input: {}", input);
        
        // Step 1: Validate input
        String validated = activity.validateInput(input);
        logger.info("✅ Input validated: {}", validated);
        
        // Step 2: Process the input
        String processed = activity.processData(validated);
        logger.info("✅ Data processed: {}", processed);
        
        // Step 3: Generate result
        String result = activity.generateResult(processed);
        logger.info("✅ Simple Workflow completed with result: {}", result);
        
        return result;
    }
}