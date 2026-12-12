
package freshmart.model;

import freshmart.pattern.state.K2703390_OrderState;
import freshmart.pattern.state.K2703390_PlacedState;
import freshmart.pattern.observer.K2703390_OrderObserver;

import freshmart.pattern.strategy.K2703390_PricingStrategy;
import freshmart.service.K2703390_PricingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class K2703390_DeliveryOrder {

    private String orderId;
    private K2703390_Customer customer;
    private List<K2703390_OrderItem> orderItems;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;

    // Current order state
    private K2703390_OrderState currentState;

    // List of registered observers
    private List<K2703390_OrderObserver> observers =
            new ArrayList<>();

    // Constructor
    public K2703390_DeliveryOrder(
            String orderId,
            K2703390_Customer customer,
            List<K2703390_OrderItem> orderItems,
            LocalDate deliveryDate,
            String deliveryTimeSlot,
            K2703390_OrderStatus status) {

        // Validate order ID
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order ID is required."
            );
        }

        // Validate customer
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer is required."
            );
        }

        // Validate order items
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one product."
            );
        }

        for (K2703390_OrderItem item : orderItems) {
            if (item == null) {
                throw new IllegalArgumentException(
                        "Order item cannot be null."
                );
            }
        }

        // Validate delivery date
        if (deliveryDate == null ||
                !deliveryDate.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Delivery date must be a future date."
            );
        }

        // Validate delivery time slot
        if (deliveryTimeSlot == null ||
                deliveryTimeSlot.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Delivery time slot is required."
            );
        }

        // Validate initial order status
        if (status != K2703390_OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "A new order must have PLACED status."
            );
        }

        // Combine quantities of duplicate products
        Map<String, Integer> productQuantities =
                new HashMap<>();

        for (K2703390_OrderItem item : orderItems) {

            String productId = item.getProductIdSnapshot();

            int currentQuantity = productQuantities.getOrDefault(
                    productId, 0
            );

            productQuantities.put(
                    productId,
                    currentQuantity + item.getQuantity()
            );
        }

        // Validate product availability and stock
        for (K2703390_OrderItem item : orderItems) {

            K2703390_Product product = item.getProduct();

            String productId = item.getProductIdSnapshot();

            int totalQuantity = productQuantities.get(productId);

            // Check product availability
            if (product.getStockStatus()
                    != K2703390_StockStatus.IN_STOCK) {

                throw new IllegalArgumentException(
                        product.getProductName()
                        + " is not available."
                );
            }

            // Check combined requested quantity
            if (totalQuantity > product.getStockQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock for "
                        + product.getProductName()
                );
            }
        }

        // Calculate subtotal for each product category
        Map<K2703390_ProductCategory, BigDecimal> categorySubtotals =
                new EnumMap<>(K2703390_ProductCategory.class);

        for (K2703390_OrderItem item : orderItems) {

            K2703390_ProductCategory category =
                    item.getCategorySnapshot();

            BigDecimal currentSubtotal = categorySubtotals.getOrDefault(
                    category,
                    BigDecimal.ZERO
            );

            categorySubtotals.put(
                    category,
                    currentSubtotal.add(item.getSubtotal())
            );
        }

        // Validate minimum order value for each selected category
        K2703390_PricingService pricingService =
                new K2703390_PricingService();

        for (Map.Entry<K2703390_ProductCategory, BigDecimal> entry
                : categorySubtotals.entrySet()) {

            K2703390_ProductCategory category = entry.getKey();

            BigDecimal categorySubtotal = entry.getValue();

            K2703390_PricingStrategy pricingStrategy =
                    pricingService.getPricingStrategy(category);

            BigDecimal minimumOrderValue =
                    pricingStrategy.getMinimumOrderValue();

            if (categorySubtotal.compareTo(minimumOrderValue) < 0) {

                throw new IllegalArgumentException(
                        category + " order subtotal must be at least LKR "
                        + minimumOrderValue.toPlainString()
                        + ". Current subtotal: LKR "
                        + categorySubtotal.toPlainString()
                );
            }
        }

        
        // Assign order details after successful validation
            this.orderId = orderId.trim();
            this.customer = customer;
            this.orderItems = new ArrayList<>();

            for (K2703390_OrderItem item : orderItems) {
                this.orderItems.add(new K2703390_OrderItem(item));
            }

            this.deliveryDate = deliveryDate;
            this.deliveryTimeSlot = deliveryTimeSlot;
            this.currentState = new K2703390_PlacedState();
    }


    public String getOrderId() {
        return orderId;
    }

    public K2703390_Customer getCustomer() {
        return customer;
    }

    public List<K2703390_OrderItem> getOrderItems() {
        return new ArrayList<>(orderItems);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    
    // STATE MANAGEMENT
    // Return current order status
    public K2703390_OrderStatus getStatus() {
        return K2703390_OrderStatus.valueOf(
                currentState.getStatus()
        );
    }
    // Get current state
    public K2703390_OrderState getCurrentState() {
        return currentState;
    }
    // Change current state after validating the transition
    public void setCurrentState(K2703390_OrderState newState) {
        if (newState == null) {
            throw new IllegalArgumentException(
                    "Order state cannot be null."
            );
        }
        K2703390_OrderStatus currentStatus = getStatus();
        K2703390_OrderStatus newStatus =
                K2703390_OrderStatus.valueOf(newState.getStatus());

        boolean validTransition = false;
        // Check whether the requested state transition is allowed
        switch (currentStatus) {
            case PLACED:
                validTransition =
                        newStatus == K2703390_OrderStatus.OUT_FOR_DELIVERY
                        || newStatus == K2703390_OrderStatus.CANCELLED;
                break;
            case OUT_FOR_DELIVERY:
                validTransition =
                        newStatus == K2703390_OrderStatus.DELIVERED;
                break;
            case DELIVERED:
            case CANCELLED:
                validTransition = false;
                break;
        }

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition from "
                    + currentStatus + " to " + newStatus + "."
            );
        }

        this.currentState = newState;

        // Notify observers after a valid state change
        notifyObservers();
    }

    // Move order to out for delivery
    public void markOutForDelivery() {
        currentState.markOutForDelivery(this);
    }

    // Mark order as delivered
    public void markDelivered() {
        currentState.markDelivered(this);
    }

    // Cancel order
    public void cancelOrder() {
        currentState.cancel(this);
    }
    
    // Register an observer
    public void addObserver(K2703390_OrderObserver observer) {

        if (observer == null) {
            throw new IllegalArgumentException(
                    "Observer cannot be null."
            );
        }

        if (!observers.contains(observer)) {

            observers.add(observer);

            // Send the current order status to the new observer
            observer.update(
                    orderId,
                    customer.getFullName(),
                    currentState.getStatus()
            );
        }
    }
    // Remove an observer
    public void removeObserver(K2703390_OrderObserver observer) {
        observers.remove(observer);
    }

    // Notify all registered observers
    private void notifyObservers() {

        for (K2703390_OrderObserver observer : observers) {

            observer.update(
                    orderId,
                    customer.getFullName(),
                    currentState.getStatus()
            );
        }
    }
    
    public void displayOrder() {

        System.out.println("Order ID: " + orderId);
        System.out.println("Customer: " + customer.getFullName());
        System.out.println("Delivery Date: " + deliveryDate);
        System.out.println("Delivery Time Slot: " + deliveryTimeSlot);
        System.out.println("Order Status: " + currentState.getStatus());

        System.out.println("\nOrdered Products:");

        for (K2703390_OrderItem item : orderItems) {

            System.out.println(
                    item.getProductNameSnapshot()
                    + " x " + item.getQuantity()
                    + " = LKR " + item.getSubtotal()
            );
        }
    }
}
