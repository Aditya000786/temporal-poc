package com.example.demo.scheduler.temporal;

import io.temporal.api.common.v1.WorkflowExecution;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/temporal")
public class TemporalController {
    
    private static final Logger logger = LoggerFactory.getLogger(TemporalController.class);
    private static final String TASK_QUEUE = "my-task-queue";
    
    @Autowired
    private WorkflowClient workflowClient;
    
    @PostMapping("/simple-workflow")
    public ResponseEntity<WorkflowResponse> startSimpleWorkflow(@RequestBody SimpleWorkflowRequest request) {
        try {
            String workflowId = "simple-workflow-" + UUID.randomUUID().toString().substring(0, 8);
            
            SimpleWorkflow workflow = workflowClient.newWorkflowStub(
                    SimpleWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setWorkflowId(workflowId)
                            .setTaskQueue(TASK_QUEUE)
                            .setWorkflowExecutionTimeout(Duration.ofMinutes(10))
                            .build()
            );
            
            // Start workflow asynchronously
            CompletableFuture<String> result = WorkflowClient.execute(workflow::processSimpleTask, request.getInput());
            
            logger.info("✅ Simple workflow started with ID: {}", workflowId);
            
            return ResponseEntity.ok(new WorkflowResponse(workflowId, "RUNNING", "Workflow started successfully"));
            
        } catch (Exception e) {
            logger.error("❌ Error starting simple workflow", e);
            return ResponseEntity.internalServerError()
                    .body(new WorkflowResponse(null, "ERROR", "Failed to start workflow: " + e.getMessage()));
        }
    }
    
    @PostMapping("/order-workflow")
    public ResponseEntity<WorkflowResponse> startOrderWorkflow(@RequestBody OrderWorkflowRequest request) {
        try {
            String workflowId = "order-workflow-" + UUID.randomUUID().toString().substring(0, 8);
            
            OrderProcessingWorkflow workflow = workflowClient.newWorkflowStub(
                    OrderProcessingWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setWorkflowId(workflowId)
                            .setTaskQueue(TASK_QUEUE)
                            .setWorkflowExecutionTimeout(Duration.ofMinutes(30))
                            .build()
            );
            
            OrderProcessingWorkflow.OrderRequest orderRequest = new OrderProcessingWorkflow.OrderRequest(
                    request.getOrderId(),
                    request.getCustomerId(),
                    request.getProductId(),
                    request.getQuantity(),
                    request.getAmount()
            );
            
            // Start workflow asynchronously
            CompletableFuture<OrderProcessingWorkflow.OrderResult> result = 
                    WorkflowClient.execute(workflow::processOrder, orderRequest);
            
            logger.info("✅ Order processing workflow started with ID: {}", workflowId);
            
            return ResponseEntity.ok(new WorkflowResponse(workflowId, "RUNNING", "Order workflow started successfully"));
            
        } catch (Exception e) {
            logger.error("❌ Error starting order workflow", e);
            return ResponseEntity.internalServerError()
                    .body(new WorkflowResponse(null, "ERROR", "Failed to start workflow: " + e.getMessage()));
        }
    }
    
    @GetMapping("/workflow/{workflowId}/status")
    public ResponseEntity<WorkflowStatusResponse> getWorkflowStatus(@PathVariable String workflowId) {
        try {
            WorkflowExecution workflowExecution = WorkflowExecution.newBuilder()
                    .setWorkflowId(workflowId)
                    .build();
            
            // Note: This is a simplified status check
            // In a real implementation, you'd query the workflow service for detailed status
            
            return ResponseEntity.ok(new WorkflowStatusResponse(workflowId, "RUNNING", "Workflow is executing"));
            
        } catch (Exception e) {
            logger.error("❌ Error getting workflow status", e);
            return ResponseEntity.internalServerError()
                    .body(new WorkflowStatusResponse(workflowId, "ERROR", "Failed to get status: " + e.getMessage()));
        }
    }
    
    // Request/Response DTOs
    public static class SimpleWorkflowRequest {
        private String input;
        
        public String getInput() { return input; }
        public void setInput(String input) { this.input = input; }
    }
    
    public static class OrderWorkflowRequest {
        private String orderId;
        private String customerId;
        private String productId;
        private int quantity;
        private double amount;
        
        // Getters and setters
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
        
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
    }
    
    public static class WorkflowResponse {
        private String workflowId;
        private String status;
        private String message;
        
        public WorkflowResponse(String workflowId, String status, String message) {
            this.workflowId = workflowId;
            this.status = status;
            this.message = message;
        }
        
        // Getters
        public String getWorkflowId() { return workflowId; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }
    
    public static class WorkflowStatusResponse {
        private String workflowId;
        private String status;
        private String message;
        
        public WorkflowStatusResponse(String workflowId, String status, String message) {
            this.workflowId = workflowId;
            this.status = status;
            this.message = message;
        }
        
        // Getters
        public String getWorkflowId() { return workflowId; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }
}