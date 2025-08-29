package com.example.demo.scheduler.temporal;

import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

public class OrderProcessingWorkflowImpl implements OrderProcessingWorkflow {
    
    private static final Logger logger = Workflow.getLogger(OrderProcessingWorkflowImpl.class);
    
    private final OrderActivity orderActivity = Workflow.newActivityStub(
            OrderActivity.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofMinutes(5))
                    .setRetryOptions(io.temporal.common.RetryOptions.newBuilder()
                            .setInitialInterval(Duration.ofSeconds(1))
                            .setMaximumInterval(Duration.ofSeconds(10))
                            .setBackoffCoefficient(2.0)
                            .setMaximumAttempts(3)
                            .build())
                    .build()
    );
    
    @Override
    public OrderResult processOrder(OrderRequest orderRequest) {
        logger.info("🛒 Starting Order Processing Workflow for order: {}", orderRequest.getOrderId());
        
        try {
            // Step 1: Validate order
            boolean isValid = orderActivity.validateOrder(orderRequest);
            if (!isValid) {
                return new OrderResult(orderRequest.getOrderId(), "REJECTED", "Order validation failed", null);
            }
            logger.info("✅ Order validated: {}", orderRequest.getOrderId());
            
            // Step 2: Check inventory
            boolean inventoryAvailable = orderActivity.checkInventory(orderRequest.getProductId(), orderRequest.getQuantity());
            if (!inventoryAvailable) {
                return new OrderResult(orderRequest.getOrderId(), "OUT_OF_STOCK", "Insufficient inventory", null);
            }
            logger.info("✅ Inventory checked: {}", orderRequest.getOrderId());
            
            // Step 3: Process payment
            String paymentId = orderActivity.processPayment(orderRequest.getCustomerId(), orderRequest.getAmount());
            if (paymentId == null) {
                return new OrderResult(orderRequest.getOrderId(), "PAYMENT_FAILED", "Payment processing failed", null);
            }
            logger.info("✅ Payment processed: {} for order: {}", paymentId, orderRequest.getOrderId());
            
            // Step 4: Reserve inventory
            boolean reserved = orderActivity.reserveInventory(orderRequest.getProductId(), orderRequest.getQuantity());
            if (!reserved) {
                // Compensate: refund payment
                orderActivity.refundPayment(paymentId);
                return new OrderResult(orderRequest.getOrderId(), "INVENTORY_RESERVATION_FAILED", "Could not reserve inventory", null);
            }
            logger.info("✅ Inventory reserved: {}", orderRequest.getOrderId());
            
            // Step 5: Create shipment
            String trackingNumber = orderActivity.createShipment(orderRequest);
            if (trackingNumber == null) {
                // Compensate: release inventory and refund payment
                orderActivity.releaseInventory(orderRequest.getProductId(), orderRequest.getQuantity());
                orderActivity.refundPayment(paymentId);
                return new OrderResult(orderRequest.getOrderId(), "SHIPMENT_FAILED", "Could not create shipment", null);
            }
            logger.info("✅ Shipment created with tracking: {} for order: {}", trackingNumber, orderRequest.getOrderId());
            
            // Step 6: Send confirmation
            orderActivity.sendOrderConfirmation(orderRequest.getCustomerId(), orderRequest.getOrderId(), trackingNumber);
            logger.info("✅ Order confirmation sent: {}", orderRequest.getOrderId());
            
            // Step 7: Update order status
            orderActivity.updateOrderStatus(orderRequest.getOrderId(), "SHIPPED");
            logger.info("✅ Order Processing Workflow completed successfully: {}", orderRequest.getOrderId());
            
            return new OrderResult(
                orderRequest.getOrderId(), 
                "SHIPPED", 
                "Order processed and shipped successfully", 
                trackingNumber
            );
            
        } catch (Exception e) {
            logger.error("❌ Order Processing Workflow failed for order: {}", orderRequest.getOrderId(), e);
            return new OrderResult(
                orderRequest.getOrderId(), 
                "FAILED", 
                "Order processing failed: " + e.getMessage(), 
                null
            );
        }
    }
}