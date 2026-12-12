
package freshmart.model;

import java.math.BigDecimal;

public class K2703390_OrderItem {

    private K2703390_Product product;
    private int quantity;

    // Snapshot of product details at the time of ordering
    private String productId;
    private String productName;
    private K2703390_ProductCategory category;
    private BigDecimal unitPrice;

    // Original constructor
    public K2703390_OrderItem(K2703390_Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Order quantity must be greater than zero.");
        }

        this.product = product;
        this.quantity = quantity;

        // Store the original product details
        this.productId = product.getProductId();
        this.productName = product.getProductName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
    }

    // Create a new order item using the existing item's details
    public K2703390_OrderItem(K2703390_OrderItem item) {

        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null.");
        }

        this.product = item.product;
        this.quantity = item.quantity;
        this.productId = item.productId;
        this.productName = item.productName;
        this.category = item.category;
        this.unitPrice = item.unitPrice;
    }

    // Getters
    public K2703390_Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getProductIdSnapshot() {
        return productId;
    }

    public String getProductNameSnapshot() {
        return productName;
    }

    public K2703390_ProductCategory getCategorySnapshot() {
        return category;
    }

    public BigDecimal getUnitPriceSnapshot() {
        return unitPrice;
    }

    // Calculate subtotal using the original purchase price
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
