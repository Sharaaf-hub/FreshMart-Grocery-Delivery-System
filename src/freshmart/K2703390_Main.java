
package freshmart;

import freshmart.model.K2703390_Administrator;
import freshmart.model.K2703390_Customer;
import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.model.K2703390_OrderStatus;
import freshmart.model.K2703390_Product;
import freshmart.model.K2703390_ProductCategory;
import freshmart.model.K2703390_StockStatus;

import freshmart.service.K2703390_CustomerService;
import freshmart.service.K2703390_InvoiceService;
import freshmart.service.K2703390_OrderService;
import freshmart.service.K2703390_PricingService;
import freshmart.service.K2703390_ProductService;

import freshmart.pattern.builder.K2703390_OrderBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class K2703390_Main {

    private static Scanner scanner = new Scanner(System.in);

    private static K2703390_OrderService orderService =
            new K2703390_OrderService();

    private static K2703390_ProductService productService =
            new K2703390_ProductService(orderService);

    private static K2703390_CustomerService customerService =
            new K2703390_CustomerService();

    private static K2703390_PricingService pricingService =
            new K2703390_PricingService();

    private static K2703390_InvoiceService invoiceService =
            new K2703390_InvoiceService(pricingService);

    private static K2703390_Administrator administrator =
            new K2703390_Administrator(productService);

    public static void main(String[] args) {

        System.out.println("Welcome to FreshMart Grocery Delivery System!");

        boolean running = true;

        while (running) {

            System.out.println("\n========== FRESHMART MAIN MENU ==========");
            System.out.println("1. Customer Menu");
            System.out.println("2. Administrator Menu");
            System.out.println("3. Exit");

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    customerMenu();
                    break;

                case 2:
                    administratorMenu();
                    break;

                case 3:
                    running = false;
                    System.out.println(
                            "Thank you for using FreshMart. Goodbye!");
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }

    // CUSTOMER MENU
    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n========== CUSTOMER MENU ==========");
            System.out.println("1. Register Customer Account");
            System.out.println("2. Update Customer Account");
            System.out.println("3. Browse Products by Category");
            System.out.println("4. Search Products by Name or ID");
            System.out.println("5. Place Delivery Order");
            System.out.println("6. View Order History");
            System.out.println("7. Cancel Order");
            System.out.println("8. Back to Main Menu");

            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {

                    case 1:
                        registerCustomer();
                        break;

                    case 2:
                        updateCustomer();
                        break;

                    case 3:
                        browseProductsByCategory();
                        break;

                    case 4:
                        searchProducts();
                        break;

                    case 5:
                        placeDeliveryOrder();
                        break;

                    case 6:
                        viewOrderHistory();
                        break;

                    case 7:
                        cancelCustomerOrder();
                        break;

                    case 8:
                        back = true;
                        break;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // CUSTOMER REGISTRATION

    private static void registerCustomer() {

        System.out.println("\n--- CUSTOMER REGISTRATION ---");

        String nic = readText("Enter NIC: ");
        String name = readText("Enter full name: ");
        String contact = readText("Enter contact number: ");
        String address = readText("Enter delivery address: ");
        String email = readText("Enter email: ");

        K2703390_Customer customer = new K2703390_Customer(
                nic, name, contact, address, email
        );

        customerService.registerCustomer(customer);
    }

    // UPDATE CUSTOMER ACCOUNT

    private static void updateCustomer() {

        System.out.println("\n--- UPDATE CUSTOMER ACCOUNT ---");

        String nic = readText("Enter your NIC: ");

        K2703390_Customer customer = customerService.findCustomer(nic);

        if (customer == null) {
            System.out.println(
                    "Customer not found. Please register first.");
            return;
        }

        System.out.println(
                "Leave a field blank to keep its current value.");

        String name = readText(
                "Full name (" + customer.getFullName() + "): ");

        String contact = readText(
                "Contact number (" + customer.getContactNumber() + "): ");

        String address = readText(
                "Delivery address (" + customer.getDeliveryAddress() + "): ");

        String email = readText(
                "Email (" + customer.getEmail() + "): ");

        if (name.isEmpty()) name = customer.getFullName();
        if (contact.isEmpty()) contact = customer.getContactNumber();
        if (address.isEmpty()) address = customer.getDeliveryAddress();
        if (email.isEmpty()) email = customer.getEmail();

        customerService.updateCustomer(
                nic, name, contact, address, email
        );
    }

    // BROWSE PRODUCTS BY CATEGORY

    private static void browseProductsByCategory() {

        System.out.println("\n--- BROWSE PRODUCTS BY CATEGORY ---");

        K2703390_ProductCategory category = selectCategory();

        productService.browseProductsByCategory(category);
    }

    // SEARCH PRODUCTS

    private static void searchProducts() {

        System.out.println("\n--- SEARCH PRODUCTS ---");
        System.out.println("1. Search by Product Name");
        System.out.println("2. Search by Product ID");

        int choice = readInt("Enter your choice: ");

        if (choice == 1) {

            String name = readText("Enter product name: ");
            productService.searchProductByName(name);

        } else if (choice == 2) {

            String id = readText("Enter product ID: ");
            productService.searchProductById(id);

        } else {
            System.out.println("Invalid choice.");
        }
    }

    // PLACE DELIVERY ORDER

    private static void placeDeliveryOrder() {

        System.out.println("\n========== PLACE DELIVERY ORDER ==========");

        // Identify customer

        String nic = readText("Enter your registered NIC: ");

        K2703390_Customer customer = customerService.findCustomer(nic);

        if (customer == null) {
            System.out.println(
                    "Customer account not found. Please register first.");
            return;
        }

        System.out.println("\nCustomer account verified successfully!");
        System.out.println("Customer Name: " + customer.getFullName());
        System.out.println("Delivery Address: "
                + customer.getDeliveryAddress());

        // Browse products and manage shopping cart

        List<K2703390_OrderItem> cart = new ArrayList<>();

        boolean cartReady = manageShoppingCart(cart);

        if (!cartReady) {
            System.out.println("Order process cancelled.");
            return;
        }

        // Confirm delivery address

        System.out.println("\n========== DELIVERY DETAILS ==========");

        System.out.println("Registered Delivery Address:");
        System.out.println(customer.getDeliveryAddress());

        String addressConfirmation = readText(
                "Confirm this delivery address? (Y/N): ");

        if (!addressConfirmation.equalsIgnoreCase("Y")) {
            System.out.println(
                    "Please update your registered address before ordering.");
            return;
        }

        // Collect delivery date and time slot

        LocalDate deliveryDate = readDeliveryDate();

        String timeSlot = selectTimeSlot();

        // Prepare order summary

        System.out.println("\n========== ORDER REVIEW ==========");

        System.out.println("Customer: " + customer.getFullName());
        System.out.println("Delivery Address: "
                + customer.getDeliveryAddress());
        System.out.println("Delivery Date: " + deliveryDate);
        System.out.println("Delivery Time Slot: " + timeSlot);

        // Create a order for bill preview.

        K2703390_DeliveryOrder previewOrder =
                new K2703390_DeliveryOrder(
                        "PREVIEW",
                        customer,
                        cart,
                        deliveryDate,
                        timeSlot,
                        K2703390_OrderStatus.PLACED
                );

        invoiceService.previewBillSummary(previewOrder);

        // Step 6: Confirm order

        System.out.println("\n========== ORDER CONFIRMATION ==========");

        String confirmation = readText(
                "Do you want to confirm this order? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println(
                    "Order not placed. Your shopping cart has been cancelled.");
            return;
        }

        // Generate Order ID only after customer confirmation

        String orderId = orderService.generateOrderId();

        // Build the actual delivery order

        K2703390_OrderBuilder builder = new K2703390_OrderBuilder()
                .setOrderId(orderId)
                .setCustomer(customer)
                .setDeliveryDate(deliveryDate)
                .setDeliveryTimeSlot(timeSlot);

        for (K2703390_OrderItem item : cart) {
            builder.addOrderItem(item);
        }

        // Place the order

        orderService.placeOrder(builder);

        // Retrieve successfully placed order

        K2703390_DeliveryOrder order =
                orderService.findOrder(orderId);

        if (order != null) {

            System.out.println("\n==================================");
            System.out.println("       ORDER CONFIRMED!");
            System.out.println("==================================");
            System.out.println("Your Order ID: " + orderId);
            System.out.println("Order Status: " + order.getStatus());
            System.out.println("Thank you for shopping with FreshMart!");

            // Generate final invoice

            invoiceService.generateInvoice(order);
        }
    }

    // MANAGE SHOPPING CART

    private static boolean manageShoppingCart(
            List<K2703390_OrderItem> cart) {

        boolean shopping = true;

        while (shopping) {

            System.out.println("\n========== SHOPPING CART MENU ==========");
            System.out.println("1. Browse Products and Add to Cart");
            System.out.println("2. View Shopping Cart");
            System.out.println("3. Change Product Quantity");
            System.out.println("4. Remove Product");
            System.out.println("5. Proceed to Checkout");
            System.out.println("6. Cancel Order");

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    addProductToCart(cart);
                    break;

                case 2:
                    displayShoppingCart(cart);
                    break;

                case 3:
                    updateCartQuantity(cart);
                    break;

                case 4:
                    removeProductFromCart(cart);
                    break;

                case 5:

                    if (cart.isEmpty()) {
                        System.out.println(
                                "Your shopping cart is empty. Add products first.");
                    } else {
                        displayShoppingCart(cart);
                        shopping = false;
                        return true;
                    }

                    break;

                case 6:
                    return false;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        return false;
    }

    // ADD PRODUCT TO SHOPPING CART
    private static void addProductToCart(
            List<K2703390_OrderItem> cart) {
        System.out.println("\n========== BROWSE PRODUCTS ==========");
        K2703390_ProductCategory category = selectCategory();
        productService.browseProductsByCategory(category);
        String productId = readText(
                "\nEnter the Product ID to add to cart: ");
        K2703390_Product product =
                productService.findProduct(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return;
        }
        // Check product availability
        if (product.getStockStatus() != K2703390_StockStatus.IN_STOCK
                || product.getStockQuantity() <= 0) {
            System.out.println(
                    "This product is currently unavailable for ordering.");
            return;
        }
        int existingQuantity = getCartQuantity(
                cart, product.getProductId());
        int availableQuantity =
                product.getStockQuantity() - existingQuantity;
        if (availableQuantity <= 0) {
            System.out.println(
                    "You have already added all available stock to your cart.");
            return;
        }
        System.out.println("Product: " + product.getProductName());
        System.out.println("Unit Price: LKR " + product.getUnitPrice());
        int quantity = readPositiveInt("Enter quantity: ");

        if (quantity > availableQuantity) {
            System.out.println(
                    "Insufficient stock. Please enter a lower quantity.");
            return;
        }
        int existingIndex = findCartItemIndex(
                cart, product.getProductId());

        if (existingIndex >= 0) {
            // Update quantity if product already exists in cart
            int newQuantity =
                    cart.get(existingIndex).getQuantity() + quantity;
            cart.set(
                    existingIndex,
                    new K2703390_OrderItem(product, newQuantity)
            );
        } else {
            // Add new product to cart
            cart.add(new K2703390_OrderItem(product, quantity));
        }

        System.out.println(
                "Product added to your shopping cart successfully.");
    }
    // DISPLAY SHOPPING CART
    private static void displayShoppingCart(
            List<K2703390_OrderItem> cart) {

        System.out.println("\n========== YOUR SHOPPING CART ==========");

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        BigDecimal productTotal = BigDecimal.ZERO;

        System.out.printf(
                "%-5s %-12s %-22s %8s %8s %14s%n",
                "No.",
                "Product ID",
                "Product Name",
                "Price",
                "Qty",
                "Subtotal"
        );
        System.out.println(
                "--------------------------------------------------------------------------"
        );
        for (int i = 0; i < cart.size(); i++) {

            K2703390_OrderItem item = cart.get(i);

            BigDecimal subtotal = item.getSubtotal();

            productTotal = productTotal.add(subtotal);

            System.out.printf(
                    "%-5d %-12s %-22s %8s %8d %14s%n",
                    i + 1,
                    item.getProductIdSnapshot(),
                    item.getProductNameSnapshot(),
                    formatAmount(item.getUnitPriceSnapshot()),
                    item.getQuantity(),
                    formatAmount(subtotal)
            );
        }

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        System.out.println(
                "Product Total: LKR " + formatAmount(productTotal));

        System.out.println("Total Products: " + cart.size());
    }

    // CHANGE PRODUCT QUANTITY IN CART

    private static void updateCartQuantity(
            List<K2703390_OrderItem> cart) {

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        displayShoppingCart(cart);

        int itemNumber = readInt(
                "\nEnter the cart item number to update: ");

        if (itemNumber < 1 || itemNumber > cart.size()) {
            System.out.println("Invalid cart item number.");
            return;
        }

        int index = itemNumber - 1;

        K2703390_OrderItem item = cart.get(index);

        K2703390_Product product = item.getProduct();

        int otherCartQuantity =
                getCartQuantity(cart, product.getProductId())
                - item.getQuantity();

        int availableQuantity =
                product.getStockQuantity() - otherCartQuantity;

        System.out.println(
                "Current quantity: " + item.getQuantity());

        int newQuantity = readPositiveInt(
                "Enter new quantity: ");

        if (newQuantity > availableQuantity) {
            System.out.println(
                    "Insufficient stock. Please enter a lower quantity.");
            return;
        }

        cart.set(
                index,
                new K2703390_OrderItem(product, newQuantity)
        );

        System.out.println("Shopping cart quantity updated successfully.");
    }

    // REMOVE PRODUCT FROM CART

    private static void removeProductFromCart(
            List<K2703390_OrderItem> cart) {

        if (cart.isEmpty()) {
            System.out.println("Your shopping cart is empty.");
            return;
        }

        displayShoppingCart(cart);

        int itemNumber = readInt(
                "\nEnter the cart item number to remove: ");

        if (itemNumber < 1 || itemNumber > cart.size()) {
            System.out.println("Invalid cart item number.");
            return;
        }

        K2703390_OrderItem removedItem =
                cart.remove(itemNumber - 1);

        System.out.println(
                removedItem.getProductNameSnapshot()
                + " has been removed from your shopping cart.");
    }

    // FIND PRODUCT QUANTITY ALREADY IN CART

    private static int getCartQuantity(
            List<K2703390_OrderItem> cart,
            String productId) {

        int totalQuantity = 0;

        for (K2703390_OrderItem item : cart) {

            if (item.getProductIdSnapshot()
                    .equalsIgnoreCase(productId)) {

                totalQuantity += item.getQuantity();
            }
        }

        return totalQuantity;
    }

    // FIND PRODUCT INDEX IN CART

    private static int findCartItemIndex(
            List<K2703390_OrderItem> cart,
            String productId) {

        for (int i = 0; i < cart.size(); i++) {

            if (cart.get(i).getProductIdSnapshot()
                    .equalsIgnoreCase(productId)) {

                return i;
            }
        }

        return -1;
    }

    // READ A FUTURE DELIVERY DATE

    private static LocalDate readDeliveryDate() {

        while (true) {

            String dateText = readText(
                    "Enter delivery date (YYYY-MM-DD): ");

            try {

                LocalDate date = LocalDate.parse(dateText);

                if (date.isAfter(LocalDate.now())) {
                    return date;
                }

                System.out.println(
                        "Delivery date must be after today.");

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    // SELECT DELIVERY TIME SLOT

    private static String selectTimeSlot() {

        System.out.println("\nSelect delivery time slot:");
        System.out.println("1. 8 AM - 10 AM");
        System.out.println("2. 10 AM - 12 PM");
        System.out.println("3. 12 PM - 2 PM");
        System.out.println("4. 2 PM - 4 PM");
        System.out.println("5. 4 PM - 6 PM");

        while (true) {

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    return "8 AM - 10 AM";

                case 2:
                    return "10 AM - 12 PM";

                case 3:
                    return "12 PM - 2 PM";

                case 4:
                    return "2 PM - 4 PM";

                case 5:
                    return "4 PM - 6 PM";

                default:
                    System.out.println(
                            "Invalid time slot. Try again.");
            }
        }
    }

    // VIEW CUSTOMER ORDER HISTORY

    private static void viewOrderHistory() {

        System.out.println("\n--- ORDER HISTORY ---");

        String nic = readText("Enter your NIC: ");

        K2703390_Customer customer = customerService.findCustomer(nic);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        orderService.viewCustomerOrderHistory(customer);
    }

    // CANCEL CUSTOMER ORDER

    private static void cancelCustomerOrder() {

        System.out.println("\n--- CANCEL ORDER ---");

        String nic = readText("Enter your NIC: ");

        K2703390_Customer customer = customerService.findCustomer(nic);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        String orderId = readText("Enter order ID: ");

        K2703390_DeliveryOrder order =
                orderService.findOrder(orderId);

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        if (!order.getCustomer().getNic().equalsIgnoreCase(nic)) {
            System.out.println(
                    "You can only cancel your own orders.");
            return;
        }

        orderService.cancelOrder(orderId);
    }

    // ADMINISTRATOR MENU
    private static void administratorMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== ADMINISTRATOR MENU ==========");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product Details");
            System.out.println("3. Remove Product");
            System.out.println("4. Update Stock Quantity / Status");
            System.out.println("5. Update Minimum Stock Level");
            System.out.println("6. View Inventory by Category");
            System.out.println("7. Update Order Status");
            System.out.println("8. Back to Main Menu");

            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {

                    case 1:
                        addProduct();
                        break;

                    case 2:
                        updateProduct();
                        break;

                    case 3:
                        removeProduct();
                        break;

                    case 4:
                        updateStockQuantity();
                        break;

                    case 5:
                        updateMinimumStockLevel();
                        break;

                    case 6:
                        viewInventory();
                        break;

                    case 7:
                        updateOrderStatus();
                        break;
                    
                    case 8:
                        back = true;
                        break;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ADD PRODUCT

    private static void addProduct() {

        System.out.println("\n--- ADD PRODUCT ---");

        String id = readText("Enter product ID: ");
        String name = readText("Enter product name: ");

        K2703390_ProductCategory category = selectCategory();

        BigDecimal price = readPrice("Enter unit price (LKR): ");

        int quantity = readNonNegativeInt(
                "Enter stock quantity: ");

        int minimumStock = readNonNegativeInt(
                "Enter minimum stock level: ");

        K2703390_Product product = new K2703390_Product(
                id,
                name,
                category,
                price,
                quantity,
                minimumStock,
                K2703390_StockStatus.IN_STOCK
        );

        administrator.addProduct(product);
    }

    // UPDATE PRODUCT DETAILS

    private static void updateProduct() {

        System.out.println("\n--- UPDATE PRODUCT DETAILS ---");

        String id = readText("Enter product ID: ");

        K2703390_Product product = productService.findProduct(id);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        product.displayProduct();

        String name = readText("Enter new product name: ");

        K2703390_ProductCategory category = selectCategory();

        BigDecimal price = readPrice(
                "Enter new unit price (LKR): ");

        administrator.updateProduct(id, name, category, price);
    }

    // REMOVE PRODUCT

    private static void removeProduct() {

        System.out.println("\n--- REMOVE PRODUCT ---");

        String id = readText("Enter product ID: ");

        String confirmation = readText(
                "Are you sure you want to remove this product? (Y/N): ");

        if (confirmation.equalsIgnoreCase("Y")) {

            administrator.removeProduct(id);

        } else {
            System.out.println("Product removal cancelled.");
        }
    }

    // UPDATE STOCK QUANTITY

    private static void updateStockQuantity() {

        System.out.println("\n--- UPDATE STOCK QUANTITY ---");

        String id = readText("Enter product ID: ");

        int quantity = readNonNegativeInt(
                "Enter new stock quantity: ");

        administrator.updateStockQuantity(id, quantity);

    }

    // UPDATE MINIMUM STOCK LEVEL

    private static void updateMinimumStockLevel() {

        System.out.println("\n--- UPDATE MINIMUM STOCK LEVEL ---");

        String id = readText("Enter product ID: ");

        int minimumStock = readNonNegativeInt(
                "Enter new minimum stock level: ");

        administrator.updateMinimumStockLevel(
                id, minimumStock);
    }

    // VIEW INVENTORY

    private static void viewInventory() {

        System.out.println("\n--- VIEW INVENTORY BY CATEGORY ---");

        K2703390_ProductCategory category = selectCategory();

        administrator.viewInventoryByCategory(category);
    }


    // UPDATE ORDER STATUS

    private static void updateOrderStatus() {

        System.out.println("\n--- UPDATE ORDER STATUS ---");

        // Display all available orders
        orderService.viewAllOrders();

        String orderId = readText(
                "\nEnter Order ID: ");

        K2703390_DeliveryOrder order =
                orderService.findOrder(orderId);

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println("\nCurrent Status: " + order.getStatus());

        System.out.println("\nSelect New Status:");
        System.out.println("1. Out for Delivery");
        System.out.println("2. Delivered");

        int choice = readInt("Enter your choice: ");

        switch (choice) {

            case 1:
                orderService.markOrderOutForDelivery(orderId);
                break;

            case 2:
                orderService.markOrderDelivered(orderId);
                break;

            default:
                System.out.println("Invalid status choice.");
        }
    }

    // SELECT PRODUCT CATEGORY

    private static K2703390_ProductCategory selectCategory() {

        System.out.println("\nAvailable Product Categories:");
        System.out.println("1. Vegetables");
        System.out.println("2. Fruits");
        System.out.println("3. Dairy");
        System.out.println("4. Household Essentials");

        while (true) {

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    return K2703390_ProductCategory.VEGETABLES;

                case 2:
                    return K2703390_ProductCategory.FRUITS;

                case 3:
                    return K2703390_ProductCategory.DAIRY;

                case 4:
                    return K2703390_ProductCategory.HOUSEHOLD_ESSENTIALS;

                default:
                    System.out.println(
                            "Invalid category. Try again.");
            }
        }
    }

    // INPUT HELPERS

    private static String readText(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    // READ INTEGER INPUT

    private static int readInt(String message) {

        while (true) {

            String input = readText(message);

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid whole number.");
            }
        }
    }

    // READ POSITIVE INTEGER

    private static int readPositiveInt(String message) {

        while (true) {

            int value = readInt(message);

            if (value > 0) {
                return value;
            }

            System.out.println(
                    "Value must be greater than zero.");
        }
    }

    // READ NON-NEGATIVE INTEGER

    private static int readNonNegativeInt(String message) {

        while (true) {

            int value = readInt(message);

            if (value >= 0) {
                return value;
            }

            System.out.println("Value cannot be negative.");
        }
    }

    // READ PRODUCT PRICE

    private static BigDecimal readPrice(String message) {

        while (true) {

            String input = readText(message);

            try {

                BigDecimal price = new BigDecimal(input);

                if (price.compareTo(BigDecimal.ZERO) > 0) {
                    return price;
                }

                System.out.println(
                        "Price must be greater than zero.");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid price.");
            }
        }
    }

    // FORMAT MONETARY AMOUNTS

    private static String formatAmount(BigDecimal amount) {

        return amount
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }
}
