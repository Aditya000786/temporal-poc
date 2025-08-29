package com.example.demo.scheduler.temporal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.UUID;

@Component
public class OrderActivityImpl implements OrderActivity {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderActivityImpl.class);
    private final Random random = new Random();
    
    @Override
    public boolean validateOrder(OrderProcessingWorkflow.OrderRequest orderRequest) {
        logger.info("🔍 Validating order: {}", orderRequest.getOrderId());
        
        simulateProcessingTime(300, 600);
        
        // Simple validation logic
        boolean isValid = orderRequest.getOrderId() != null && 
                         orderRequest.getCustomerId() != null &&
                         orderRequest.getProductId() != null &&
                         orderRequest.getQuantity() > 0 &&
                         orderRequest.getAmount() > 0;
        
        logger.info("✅ Order validation result: {} for order: {}", isValid, orderRequest.getOrderId());
        return isValid;
    }
    
    @Override
    public boolean checkInventory(String productId, int quantity) {
        logger.info("📦 Checking inventory for product: {} quantity: {}", productId, quantity);
        
        simulateProcessingTime(200, 500);
        
        // Simulate inventory check (90% success rate)
        boolean available = random.nextInt(10) < 9;
        
        logger.info("✅ Inventory check result: {} for product: {}", available, productId);
        return available;
    }
    
    @Override
    public String processPayment(String customerId, double amount) {
        logger.info("💳 Processing payment for customer: {} amount: ${}", customerId, amount);
        
        simulateProcessingTime(800, 1500);
        
        // Simulate payment processing (95% success rate)
        if (random.nextInt(100) < 95) {
            String paymentId = "PAY_" + UUID.randomUUID().toString().substring(0, 8);
            logger.info("✅ Payment processed successfully: {} for customer: {}", paymentId, customerId);
            return paymentId;
        } else {
            logger.warn("❌ Payment processing failed for customer: {}", customerId);
            return null;
        }
    }
    
    @Override
    public boolean reserveInventory(String productId, int quantity) {
        logger.info("🔒 Reserving inventory for product: {} quantity: {}", productId, quantity);
        
        simulateProcessingTime(300, 700);
        
        // Simulate inventory reservation (98% success rate)
        boolean reserved = random.nextInt(100) < 98;
        
        logger.info("✅ Inventory reservation result: {} for product: {}", reserved, productId);
        return reserved;
    }
    
    @Override
    public String createShipment(OrderProcessingWorkflow.OrderRequest orderRequest) {
        logger.info("📦 Creating shipment for order: {}", orderRequest.getOrderId());
        
        simulateProcessingTime(500, 1000);
        
        // Simulate shipment creation (97% success rate)
        if (random.nextInt(100) < 97) {
            String trackingNumber = "TRK_" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            logger.info("✅ Shipment created successfully: {} for order: {}", trackingNumber, orderRequest.getOrderId());
            return trackingNumber;
        } else {
            logger.warn("❌ Shipment creation failed for order: {}", orderRequest.getOrderId());
            return null;
        }
    }
    
    @Override
    public void sendOrderConfirmation(String customerId, String orderId, String trackingNumber) {
        logger.info("📧 Sending order confirmation to customer: {} for order: {} tracking: {}", 
                   customerId, orderId, trackingNumber);
        
        simulateProcessingTime(200, 400);
        
        logger.info("✅ Order confirmation sent to customer: {}", customerId);
    }
    
    @Override
    public void updateOrderStatus(String orderId, String status) {
        logger.info("📝 Updating order status: {} to: {}", orderId, status);
        
        simulateProcessingTime(100, 300);
        
        logger.info("✅ Order status updated: {} -> {}", orderId, status);
    }
    
    @Override
    public void refundPayment(String paymentId) {
        logger.info("💸 Refunding payment: {}", paymentId);
        
        simulateProcessingTime(500, 1000);
        
        logger.info("✅ Payment refunded: {}", paymentId);
    }
    
    @Override
    public void releaseInventory(String productId, int quantity) {
        logger.info("🔓 Releasing inventory for product: {} quantity: {}", productId, quantity);
        
        simulateProcessingTime(200, 400);
        
        logger.info("✅ Inventory released: {} quantity: {}", productId, quantity);
    }
    
    private void simulateProcessingTime(int minMillis, int maxMillis) {
        try {
            int processingTime = random.nextInt(maxMillis - minMillis) + minMillis;
            Thread.sleep(processingTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}