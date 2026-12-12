
package freshmart.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class K2703390_Product {

    // Attributes
    private String productId;
    private String productName;
    private K2703390_ProductCategory category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private int minimumStockLevel;
    private K2703390_StockStatus stockStatus;

    // Constructor with custom minimum stock level
    public K2703390_Product(String productId, String productName,
            K2703390_ProductCategory category, BigDecimal unitPrice,
            int stockQuantity, int minimumStockLevel,
            K2703390_StockStatus stockStatus) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID is required.");
        }

        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }

        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }

        if (minimumStockLevel < 0) {
            throw new IllegalArgumentException("Minimum stock level cannot be negative.");
        }

        this.productId = productId.trim();
        this.productName = productName.trim();
        this.category = category;
        this.unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
        this.stockQuantity = stockQuantity;
        this.minimumStockLevel = minimumStockLevel;

        // Automatically determine the correct stock status.
        updateStockStatus();
    }
    // Constructor for product creation without a custom minimum stock level
    public K2703390_Product(String productId, String productName,
            K2703390_ProductCategory category, BigDecimal unitPrice,
            int stockQuantity, K2703390_StockStatus stockStatus) {
        this(
                productId,
                productName,
                category,
                unitPrice,
                stockQuantity,
                5,
                stockStatus
        );
    }
    // Getters
    public String getProductId() {
        return productId;
    }
    public String getProductName() {
        return productName;
    }
    public K2703390_ProductCategory getCategory() {
        return category;
    }
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    public int getStockQuantity() {
        return stockQuantity;
    }
    public int getMinimumStockLevel() {
        return minimumStockLevel;
    }
    public K2703390_StockStatus getStockStatus() {
        return stockStatus;
    }
    // Setters
    public void setProductName(String productName) {

        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        this.productName = productName.trim();
    }
    public void setCategory(K2703390_ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category;
    }
    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
    }
    public void setStockQuantity(int stockQuantity) {

        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }

        this.stockQuantity = stockQuantity;

        // Recalculate stock status after quantity changes.
        updateStockStatus();
    }
    public void setMinimumStockLevel(int minimumStockLevel) {
        if (minimumStockLevel < 0) {
            throw new IllegalArgumentException("Minimum stock level cannot be negative.");
        }
        this.minimumStockLevel = minimumStockLevel;
        // Recalculate stock status after minimum stock level changes.
        updateStockStatus();
    }
    // Automatically determine stock status
    private void updateStockStatus() {

        if (stockQuantity == 0) {

            stockStatus = K2703390_StockStatus.OUT_OF_STOCK;

        } else if (stockQuantity <= minimumStockLevel) {

            stockStatus = K2703390_StockStatus.LOW_STOCK;

        } else {

            stockStatus = K2703390_StockStatus.IN_STOCK;
        }
    }

    // Display product details
    public void displayProduct() {

        System.out.println("Product ID: " + productId);
        System.out.println("Product Name: " + productName);
        System.out.println("Category: " + category);
        System.out.println("Unit Price: LKR " + unitPrice.toPlainString());
        System.out.println("Stock Quantity: " + stockQuantity);
        System.out.println("Minimum Stock Level: " + minimumStockLevel);
        System.out.println("Stock Status: " + stockStatus);
    }
}
