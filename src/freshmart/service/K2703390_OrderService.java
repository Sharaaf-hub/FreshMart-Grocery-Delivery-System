
package freshmart.service;

import freshmart.model.K2703390_Customer;
import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.model.K2703390_Product;
import freshmart.pattern.builder.K2703390_OrderBuilder;
import freshmart.pattern.observer.K2703390_CustomerNotification;

import java.util.ArrayList;
import java.util.List;

public class K2703390_OrderService {

    private List<K2703390_DeliveryOrder> orders =
            new ArrayList<>();

    private int nextOrderNumber = 1;

    public String generateOrderId() {

        String orderId;

        do {
            orderId = "ORD" + String.format("%03d", nextOrderNumber);
            nextOrderNumber++;

        } while (findOrder(orderId) != null);

        return orderId;
    }

    // Place a new order
    public void placeOrder(K2703390_OrderBuilder builder) {

        if (builder == null) {
            throw new IllegalArgumentException(
                    "Order builder cannot be null."
            );
        }

        K2703390_DeliveryOrder order = builder.build();

        // Check for duplicate order ID
        if (findOrder(order.getOrderId()) != null) {
            throw new IllegalArgumentException(
                    "Order ID already exists."
            );
        }

        // Register customer notification observer
        order.addObserver(new K2703390_CustomerNotification());

        // Store the order
        orders.add(order);

        // Update product stock
        for (K2703390_OrderItem item : order.getOrderItems()) {

            K2703390_Product product = item.getProduct();

            int remainingStock =
                    product.getStockQuantity() - item.getQuantity();

            // Stock status is recalculated automatically.
            product.setStockQuantity(remainingStock);
        }

        System.out.println(
                "Order " + order.getOrderId()
                + " placed successfully."
        );
    }

    // Find an order by its ID
    public K2703390_DeliveryOrder findOrder(String orderId) {

        if (orderId == null || orderId.trim().isEmpty()) {
            return null;
        }

        for (K2703390_DeliveryOrder order : orders) {

            if (order.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return order;
            }
        }

        return null;
    }

    // Display all orders
    public void viewAllOrders() {

        if (orders.isEmpty()) {
            System.out.println("No orders available.");
            return;
        }

        for (K2703390_DeliveryOrder order : orders) {
            System.out.println("\n-------------------------");
            order.displayOrder();
        }
    }


    // Update order status to OUT_FOR_DELIVERY
    public void markOrderOutForDelivery(String orderId) {

        K2703390_DeliveryOrder order = findOrder(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found."
            );
        }

        order.markOutForDelivery();

        
    }

    // Update order status to DELIVERED
    public void markOrderDelivered(String orderId) {

        K2703390_DeliveryOrder order = findOrder(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found."
            );
        }

        order.markDelivered();

    
    }


    // Display a customer's order history
    public void viewCustomerOrderHistory(K2703390_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        boolean found = false;

        for (K2703390_DeliveryOrder order : orders) {

            if (order.getCustomer().getNic()
                    .equalsIgnoreCase(customer.getNic())) {

                System.out.println("\n-------------------------");
                order.displayOrder();

                found = true;
            }
        }

        if (!found) {
            System.out.println("No order history found.");
        }
    }

    // Cancel an order
    public void cancelOrder(String orderId) {

        K2703390_DeliveryOrder order = findOrder(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found."
            );
        }

        // Cancel the order using its current state.
        order.cancelOrder();

        // Restore stock after successful cancellation
        for (K2703390_OrderItem item : order.getOrderItems()) {

            K2703390_Product product = item.getProduct();

            int restoredStock =
                    product.getStockQuantity() + item.getQuantity();

            // Stock status is recalculated automatically.
            product.setStockQuantity(restoredStock);
        }

        System.out.println(
                "Order " + orderId + " cancelled successfully."
        );
    }

    // Check whether a product belongs to an active order
    public boolean hasActiveOrderForProduct(K2703390_Product product) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null."
            );
        }

        for (K2703390_DeliveryOrder order : orders) {

            String status = order.getStatus().toString();

            // Check only active orders
            if (status.equals("PLACED")
                    || status.equals("OUT_FOR_DELIVERY")) {

                for (K2703390_OrderItem item : order.getOrderItems()) {

                    if (item.getProduct() == product) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
