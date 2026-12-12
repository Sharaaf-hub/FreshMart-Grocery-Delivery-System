
package freshmart.pattern.builder;

import freshmart.model.K2703390_Customer;
import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.model.K2703390_OrderStatus;
import freshmart.model.K2703390_ProductCategory;
import freshmart.model.K2703390_StockStatus;

import freshmart.pattern.strategy.K2703390_PricingStrategy;
import freshmart.service.K2703390_PricingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class K2703390_OrderBuilder {
    private String orderId;
    private K2703390_Customer customer;
    private List<K2703390_OrderItem> orderItems = new ArrayList<>();
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;

    private K2703390_OrderStatus initialStatus =
            K2703390_OrderStatus.PLACED;

    private K2703390_PricingService pricingService =
            new K2703390_PricingService();

    // Set order ID
    public K2703390_OrderBuilder setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }
    // Set customer
    public K2703390_OrderBuilder setCustomer(K2703390_Customer customer) {
        this.customer = customer;
        return this;
    }
    // Add product to order
    public K2703390_OrderBuilder addOrderItem(K2703390_OrderItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null."
            );
        }
        orderItems.add(item);
        return this;
    }
    // Set delivery date
    public K2703390_OrderBuilder setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }
    // Set delivery time slot
    public K2703390_OrderBuilder setDeliveryTimeSlot(String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
        return this;
    }
    // Set initial order status
    public K2703390_OrderBuilder setInitialStatus(
            K2703390_OrderStatus initialStatus) {

        if (initialStatus != K2703390_OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "A new order must have PLACED status."
            );
        }
        this.initialStatus = initialStatus;
        return this;
    }
    // Build and validate delivery order
    public K2703390_DeliveryOrder build() {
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
        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one product."
            );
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
        if (initialStatus != K2703390_OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "A new order must have PLACED status."
            );
        }

        // Combine quantities of duplicate products
        Map<String, Integer> productQuantities = new HashMap<>();

        for (K2703390_OrderItem item : orderItems) {

            String productId = item.getProduct().getProductId();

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

            String productId = item.getProduct().getProductId();

            int totalQuantity = productQuantities.get(productId);

            // Check product availability
            if (item.getProduct().getStockStatus()
                    != K2703390_StockStatus.IN_STOCK) {

                throw new IllegalArgumentException(
                        item.getProduct().getProductName()
                        + " is not available."
                );
            }

            // Check combined requested quantity
            if (totalQuantity >
                    item.getProduct().getStockQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock for "
                        + item.getProduct().getProductName()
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

        // Create the delivery order
        return new K2703390_DeliveryOrder(
                orderId,
                customer,
                new ArrayList<>(orderItems),
                deliveryDate,
                deliveryTimeSlot,
                initialStatus
        );
    }
}
