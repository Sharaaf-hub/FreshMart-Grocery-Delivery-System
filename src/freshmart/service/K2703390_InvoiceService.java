
package freshmart.service;

import freshmart.model.K2703390_Customer;
import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.model.K2703390_ProductCategory;

import freshmart.pattern.decorator.K2703390_BillComponent;
import freshmart.pattern.decorator.K2703390_ProductTotal;
import freshmart.pattern.decorator.K2703390_DiscountDecorator;
import freshmart.pattern.decorator.K2703390_DeliveryFeeDecorator;
import freshmart.pattern.decorator.K2703390_TaxDecorator;

import freshmart.pattern.strategy.K2703390_PricingStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

public class K2703390_InvoiceService {

    private K2703390_PricingService pricingService;

    public K2703390_InvoiceService(
            K2703390_PricingService pricingService) {

        if (pricingService == null) {
            throw new IllegalArgumentException(
                    "Pricing service cannot be null."
            );
        }

        this.pricingService = pricingService;
    }

    // Preview bill before order confirmation
    public void previewBillSummary(K2703390_DeliveryOrder order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }
        System.out.println("\n" + "=".repeat(106));
        System.out.println("========== ORDER SUMMARY ==========");
        displayBillSummary(order);
        System.out.println("=".repeat(106));
    }
    // Generate final invoice
    public void generateInvoice(K2703390_DeliveryOrder order) {
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }
        K2703390_Customer customer = order.getCustomer();
        // Display invoice header
        System.out.println("\n");
        System.out.println("=".repeat(106));
        System.out.println("                                   FRESHMART GROCERY DELIVERY SYSTEM INVOICE");
        System.out.println("=".repeat(106));
        System.out.println("Invoice Number : INV-" + order.getOrderId());
        System.out.println("Invoice Date   : " + LocalDate.now());
        // Display order information
        System.out.println("\n----------------------------------------------- ORDER DETAILS -----------------------------------------------");
        System.out.println("Order ID       : " + order.getOrderId());
        System.out.println("Order Status   : " + order.getStatus());
        System.out.println("Delivery Date  : " + order.getDeliveryDate());
        System.out.println("Time Slot      : " + order.getDeliveryTimeSlot());
        // Display customer information
        System.out.println("\n---------------------------------------------- CUSTOMER DETAILS ----------------------------------------------");
        System.out.println("Customer Name  : " + customer.getFullName());
        System.out.println("NIC            : " + customer.getNic());
        System.out.println("Contact Number : " + customer.getContactNumber());
        System.out.println("Email          : " + customer.getEmail());
        System.out.println("Address        : " + customer.getDeliveryAddress());
        // Display ordered products
        System.out.println("\n---------------------------------------------- ORDERED PRODUCTS ----------------------------------------------");
        System.out.printf(
                "%-10s %-16s %-22s %10s %5s   %8s %8s %12s%n",
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price",
                "Qty",
                "Discount",
                "Tax",
                "Subtotal"
        );
        System.out.println("-".repeat(100));
        for (K2703390_OrderItem item : order.getOrderItems()) {
            BigDecimal unitPrice = item.getUnitPriceSnapshot();
            BigDecimal subtotal = item.getSubtotal();
            K2703390_ProductCategory category =
                    item.getCategorySnapshot();
            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(category);
            System.out.printf(
                    "%-10s %-16s %-22s %10s %5d   %8s %8s %12s%n",
                    item.getProductIdSnapshot(),
                    item.getProductNameSnapshot(),
                    category,
                    formatAmount(unitPrice),
                    item.getQuantity(),
                    formatRate(strategy.getDiscountRate()),
                    formatRate(strategy.getTaxRate()),
                    formatAmount(subtotal)
            );
        }
        System.out.println("-".repeat(100));
        // Display final bill summary
        System.out.println("\n------------------------------------------------ BILL SUMMARY ------------------------------------------------");
        displayBillSummary(order);
        System.out.println("=".repeat(106));
        System.out.println("\n                         Thank you for shopping with FreshMart! We appreciate your order.");
        System.out.println("=".repeat(106));
    }
    // Reusable bill calculation and display
    private void displayBillSummary(K2703390_DeliveryOrder order) {
        // Apply the Decorator pattern
        K2703390_BillComponent productTotal =
                new K2703390_ProductTotal(order);
        K2703390_DiscountDecorator discountedBill =
                new K2703390_DiscountDecorator(
                        productTotal,
                        order,
                        pricingService
                );
        K2703390_DeliveryFeeDecorator deliveryBill =
                new K2703390_DeliveryFeeDecorator(
                        discountedBill,
                        order,
                        pricingService
                );

        K2703390_TaxDecorator finalBill =
                new K2703390_TaxDecorator(
                        deliveryBill,
                        order,
                        pricingService
                );
        BigDecimal totalProductAmount =
                productTotal.getAmount();

        boolean discountEligible =
                totalProductAmount.compareTo(
                        new BigDecimal("10000.00")) > 0;

        // Calculate product subtotal for each category
        Map<K2703390_ProductCategory, BigDecimal> categoryTotals =
                getCategorySubtotals(order);

        // Display product total
        System.out.printf(
                "%-45s LKR %12s%n",
                "Product Total:",
                formatAmount(totalProductAmount)
        );
        // Display category-wise discount breakdown
        System.out.println("\nDiscount Breakdown:");
        for (Map.Entry<K2703390_ProductCategory, BigDecimal> entry
                : categoryTotals.entrySet()) {
            K2703390_ProductCategory category = entry.getKey();
            BigDecimal categorySubtotal = entry.getValue();
            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(category);
            BigDecimal categoryDiscount = BigDecimal.ZERO;

            if (discountEligible) {

                categoryDiscount = categorySubtotal
                        .multiply(strategy.getDiscountRate())
                        .setScale(2, RoundingMode.HALF_UP);
            }

            System.out.printf(
                    "%-45s LKR %12s%n",
                    category + " Discount (" +
                    formatRate(strategy.getDiscountRate()) + "):",
                    formatAmount(categoryDiscount)
            );
        }

        System.out.printf(
                "%-45s LKR %12s%n",
                "Total Discount:",
                formatAmount(discountedBill.getDiscountAmount())
        );

        // Display delivery fee and its applicable category
        K2703390_ProductCategory deliveryCategory =
                getDeliveryFeeCategory(categoryTotals);

        System.out.printf(
                "%-45s LKR %12s%n",
                "Delivery Fee (" + deliveryCategory + "):",
                formatAmount(deliveryBill.getDeliveryFee())
        );

        // Display category-wise tax breakdown
        System.out.println("\nTax Breakdown:");

        for (Map.Entry<K2703390_ProductCategory, BigDecimal> entry
                : categoryTotals.entrySet()) {

            K2703390_ProductCategory category = entry.getKey();

            BigDecimal categorySubtotal = entry.getValue();

            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(category);

            BigDecimal discountedSubtotal = categorySubtotal;

            // Apply category discount before calculating tax
            if (discountEligible) {

                BigDecimal categoryDiscount = categorySubtotal
                        .multiply(strategy.getDiscountRate())
                        .setScale(2, RoundingMode.HALF_UP);

                discountedSubtotal =
                        categorySubtotal.subtract(categoryDiscount);
            }

            BigDecimal categoryTax = discountedSubtotal
                    .multiply(strategy.getTaxRate())
                    .setScale(2, RoundingMode.HALF_UP);

            System.out.printf(
                    "%-45s LKR %12s%n",
                    category + " Tax (" +
                    formatRate(strategy.getTaxRate()) + "):",
                    formatAmount(categoryTax)
            );
        }

        System.out.printf(
                "%-45s LKR %12s%n",
                "Total Tax:",
                formatAmount(finalBill.getTaxAmount())
        );

        System.out.println("=".repeat(106));

        System.out.printf(
                "%-45s LKR %12s%n",
                "FINAL PAYABLE AMOUNT:",
                formatAmount(finalBill.getAmount())
        );
    }

    // Calculate product subtotal for each category
    private Map<K2703390_ProductCategory, BigDecimal>
            getCategorySubtotals(K2703390_DeliveryOrder order) {

        Map<K2703390_ProductCategory, BigDecimal> categoryTotals =
                new EnumMap<>(K2703390_ProductCategory.class);

        for (K2703390_OrderItem item : order.getOrderItems()) {

            K2703390_ProductCategory category =
                    item.getCategorySnapshot();

            BigDecimal subtotal = item.getSubtotal();

            categoryTotals.put(
                    category,
                    categoryTotals.getOrDefault(
                            category, BigDecimal.ZERO
                    ).add(subtotal)
            );
        }

        return categoryTotals;
    }

    // Find the category with the highest delivery fee
    private K2703390_ProductCategory getDeliveryFeeCategory(
            Map<K2703390_ProductCategory, BigDecimal> categoryTotals) {

        K2703390_ProductCategory selectedCategory = null;

        BigDecimal highestDeliveryFee = BigDecimal.ZERO;

        for (K2703390_ProductCategory category
                : categoryTotals.keySet()) {

            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(category);

            BigDecimal deliveryFee = strategy.getDeliveryFee();

            if (selectedCategory == null
                    || deliveryFee.compareTo(highestDeliveryFee) > 0) {

                highestDeliveryFee = deliveryFee;
                selectedCategory = category;
            }
        }

        return selectedCategory;
    }

    // Format percentage rates
    private String formatRate(BigDecimal rate) {

        return rate.multiply(new BigDecimal("100"))
                .stripTrailingZeros()
                .toPlainString() + "%";
    }

    // Format monetary amounts
    private String formatAmount(BigDecimal amount) {

        return amount
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
