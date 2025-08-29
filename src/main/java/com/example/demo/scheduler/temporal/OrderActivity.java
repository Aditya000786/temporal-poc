package com.example.demo.scheduler.temporal;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface OrderActivity {
    
    @ActivityMethod
    boolean validateOrder(OrderProcessingWorkflow.OrderRequest orderRequest);
    
    @ActivityMethod
    boolean checkInventory(String productId, int quantity);
    
    @ActivityMethod
    String processPayment(String customerId, double amount);
    
    @ActivityMethod
    boolean reserveInventory(String productId, int quantity);
    
    @ActivityMethod
    String createShipment(OrderProcessingWorkflow.OrderRequest orderRequest);
    
    @ActivityMethod
    void sendOrderConfirmation(String customerId, String orderId, String trackingNumber);
    
    @ActivityMethod
    void updateOrderStatus(String orderId, String status);
    
    // Compensation activities
    @ActivityMethod
    void refundPayment(String paymentId);
    
    @ActivityMethod
    void releaseInventory(String productId, int quantity);
}