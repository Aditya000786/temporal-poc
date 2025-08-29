package com.example.demo.scheduler.temporal;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface OrderProcessingWorkflow {
    
    @WorkflowMethod
    OrderResult processOrder(OrderRequest orderRequest);
    
    public static class OrderRequest {
        private String orderId;
        private String customerId;
        private String productId;
        private int quantity;
        private double amount;
        
        // Constructors
        public OrderRequest() {}
        
        public OrderRequest(String orderId, String customerId, String productId, int quantity, double amount) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.productId = productId;
            this.quantity = quantity;
            this.amount = amount;
        }
        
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
    
    public static class OrderResult {
        private String orderId;
        private String status;
        private String message;
        private String trackingNumber;
        
        // Constructors
        public OrderResult() {}
        
        public OrderResult(String orderId, String status, String message, String trackingNumber) {
            this.orderId = orderId;
            this.status = status;
            this.message = message;
            this.trackingNumber = trackingNumber;
        }
        
        // Getters and setters
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getTrackingNumber() { return trackingNumber; }
        public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    }
}