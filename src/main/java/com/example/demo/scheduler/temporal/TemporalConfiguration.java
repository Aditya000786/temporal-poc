package com.example.demo.scheduler.temporal;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

@Configuration
public class TemporalConfiguration {
    
    private static final Logger logger = LoggerFactory.getLogger(TemporalConfiguration.class);
    private static final String TASK_QUEUE = "my-task-queue";
    
    @Autowired
    private SimpleActivityImpl simpleActivity;
    
    @Autowired
    private OrderActivityImpl orderActivity;
    
    private WorkerFactory workerFactory;
    
    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        return WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder()
                        .setTarget("localhost:7233")
                        .build()
        );
    }
    
    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs) {
        return WorkflowClient.newInstance(
                serviceStubs,
                WorkflowClientOptions.newBuilder()
                        .setNamespace("default")
                        .build()
        );
    }
    
    @Bean
    public WorkerFactory workerFactory(WorkflowClient workflowClient) {
        return WorkerFactory.newInstance(workflowClient);
    }
    
    @PostConstruct
    public void startWorkers() {
        logger.info("🚀 Starting Temporal workers...");
        
        try {
            this.workerFactory = workerFactory(workflowClient(workflowServiceStubs()));
            
            // Create worker for the task queue
            Worker worker = workerFactory.newWorker(TASK_QUEUE);
            
            // Register workflow implementations
            worker.registerWorkflowImplementationTypes(
                    SimpleWorkflowImpl.class,
                    OrderProcessingWorkflowImpl.class
            );
            
            // Register activity implementations
            worker.registerActivitiesImplementations(simpleActivity, orderActivity);
            
            // Start all workers
            workerFactory.start();
            
            logger.info("✅ Temporal workers started successfully on task queue: {}", TASK_QUEUE);
            
        } catch (Exception e) {
            logger.error("❌ Failed to start Temporal workers", e);
        }
    }
    
    @PreDestroy
    public void stopWorkers() {
        if (workerFactory != null) {
            logger.info("🛑 Shutting down Temporal workers...");
            workerFactory.shutdown();
            logger.info("✅ Temporal workers shut down successfully");
        }
    }
}