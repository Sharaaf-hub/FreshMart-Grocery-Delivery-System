
package freshmart.model;

import java.math.BigDecimal;

import freshmart.service.K2703390_ProductService;

public class K2703390_Administrator {

    // Attribute
    private K2703390_ProductService productService;

    // Constructor
    public K2703390_Administrator(
            K2703390_ProductService productService) {

        if (productService == null) {
            throw new IllegalArgumentException(
                    "Product service cannot be null.");
        }

        this.productService = productService;
    }

    // Add a new product
    public void addProduct(K2703390_Product product) {
        productService.addProduct(product);
    }

    // Update product details
    public void updateProduct(String productId, String name,
            K2703390_ProductCategory category, BigDecimal price) {

        productService.updateProduct(productId, name, category, price);
    }

    // Remove a product
    public void removeProduct(String productId) {
        productService.removeProduct(productId);
    }

    // Update stock quantity
    public void updateStockQuantity(String productId, int quantity) {
        productService.updateStockQuantity(productId, quantity);
    }

    // Update minimum stock level
    public void updateMinimumStockLevel(
            String productId, int minimumStockLevel) {

        productService.updateMinimumStockLevel(
                productId, minimumStockLevel);
    }

    // View inventory by category
    public void viewInventoryByCategory(
            K2703390_ProductCategory category) {

        productService.viewProductsByCategory(category);
    }
}
