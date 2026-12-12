
package freshmart.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import freshmart.model.K2703390_Product;
import freshmart.model.K2703390_ProductCategory;
import freshmart.model.K2703390_StockStatus;

public class K2703390_ProductService {

    // Store products in an ArrayList
    private List<K2703390_Product> products = new ArrayList<>();

    // Order service used to check active orders
    private K2703390_OrderService orderService;

    // Constructor
    public K2703390_ProductService(K2703390_OrderService orderService) {

        if (orderService == null) {
            throw new IllegalArgumentException(
                    "Order service cannot be null."
            );
        }

        this.orderService = orderService;
    }

    // Add a new product
    public void addProduct(K2703390_Product product) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be empty.");
        }

        if (findProduct(product.getProductId()) != null) {
            throw new IllegalArgumentException("Product ID already exists.");
        }

        products.add(product);

        System.out.println("Product added successfully.");
    }

    // Update product details
    public void updateProduct(String productId, String name,
            K2703390_ProductCategory category, BigDecimal price) {

        K2703390_Product product = findProduct(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        // Validate all values before updating the product.
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        // Update product details after validation.
        product.setProductName(name);
        product.setCategory(category);
        product.setUnitPrice(price);

        System.out.println("Product updated successfully.");
    }

    // Remove a product
    public void removeProduct(String productId) {

        K2703390_Product product = findProduct(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        // Prevent removal if the product belongs to an active order.
        if (orderService.hasActiveOrderForProduct(product)) {
            throw new IllegalArgumentException(
                    "Cannot remove this product because it belongs "
                    + "to an active order."
            );
        }

        products.remove(product);

        System.out.println("Product removed successfully.");
    }

    // Update stock quantity
    public void updateStockQuantity(String productId, int quantity) {

        K2703390_Product product = findProduct(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        product.setStockQuantity(quantity);

        System.out.println("Stock quantity updated successfully.");
        System.out.println("New stock status: " + product.getStockStatus());
    }

    // Update minimum stock level
    public void updateMinimumStockLevel(String productId, int minimumStockLevel) {

        K2703390_Product product = findProduct(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        product.setMinimumStockLevel(minimumStockLevel);

        System.out.println("Minimum stock level updated successfully.");
        System.out.println("New stock status: " + product.getStockStatus());
    }

    // View products by category (Administrator)
    public void viewProductsByCategory(K2703390_ProductCategory category) {

        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        boolean found = false;

        for (K2703390_Product product : products) {

            if (product.getCategory() == category) {
                product.displayProduct();
                System.out.println("--------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found in this category.");
        }
    }

    // Browse products by category (Customer)
    public void browseProductsByCategory(K2703390_ProductCategory category) {

        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        boolean found = false;

        for (K2703390_Product product : products) {

            if (product.getCategory() == category) {

                displayCustomerProduct(product);

                System.out.println("--------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found in this category.");
        }
    }
    // Display product details for customers
    private void displayCustomerProduct(K2703390_Product product) {

        System.out.println("Product ID: " + product.getProductId());
        System.out.println("Product Name: " + product.getProductName());
        System.out.println("Category: " + product.getCategory());
        System.out.println("Unit Price: LKR "
                + product.getUnitPrice().toPlainString());

        if (product.getStockStatus() == K2703390_StockStatus.IN_STOCK
                && product.getStockQuantity() > 0) {

            System.out.println("Availability: Available");

        } else if (product.getStockStatus() == K2703390_StockStatus.LOW_STOCK
                && product.getStockQuantity() > 0) {

            System.out.println("Availability: Limited availability");

        } else {

            System.out.println("Availability: Out of stock");
        }
    }

    // Search for a product using its ID
    public K2703390_Product findProduct(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }

        for (K2703390_Product product : products) {

            if (product.getProductId().equalsIgnoreCase(productId.trim())) {
                return product;
            }
        }

        return null;
    }

    // Browse available products (Customer)
    public void browseProducts() {

        boolean found = false;

        for (K2703390_Product product : products) {

            if (product.getStockStatus() == K2703390_StockStatus.IN_STOCK
                    && product.getStockQuantity() > 0) {

                displayCustomerProduct(product);
                System.out.println("--------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products are currently available.");
        }
    }

    // Search products by name (Customer)
    public void searchProductByName(String productName) {

        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        boolean found = false;

        for (K2703390_Product product : products) {

            if (product.getProductName().toLowerCase()
                    .contains(productName.trim().toLowerCase())) {

                displayCustomerProduct(product);
                System.out.println("--------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching products found.");
        }
    }

    // Search product by ID (Customer)
    public void searchProductById(String productId) {

        K2703390_Product product = findProduct(productId);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        displayCustomerProduct(product);
    }
}
