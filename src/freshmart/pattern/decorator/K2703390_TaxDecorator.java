
package freshmart.pattern.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.Map;

import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.model.K2703390_ProductCategory;
import freshmart.service.K2703390_PricingService;
import freshmart.pattern.strategy.K2703390_PricingStrategy;

public class K2703390_TaxDecorator extends K2703390_BillDecorator {

    private K2703390_DeliveryOrder order;
    private K2703390_PricingService pricingService;

    public K2703390_TaxDecorator(
            K2703390_BillComponent billComponent,
            K2703390_DeliveryOrder order,
            K2703390_PricingService pricingService) {

        super(billComponent);

        if (order == null || pricingService == null) {
            throw new IllegalArgumentException(
                    "Order and pricing service cannot be null."
            );
        }

        this.order = order;
        this.pricingService = pricingService;
    }

    public BigDecimal getTaxAmount() {

        Map<K2703390_ProductCategory, BigDecimal> categoryTotals =
                new EnumMap<>(K2703390_ProductCategory.class);

        // Calculate the product subtotal for each category.
        for (K2703390_OrderItem item : order.getOrderItems()) {

            K2703390_ProductCategory category =
                    item.getCategorySnapshot();

            BigDecimal subtotal = item.getSubtotal();

            categoryTotals.put(
                    category,
                    categoryTotals.getOrDefault(category, BigDecimal.ZERO)
                            .add(subtotal)
            );
        }

        BigDecimal productTotal = BigDecimal.ZERO;

        for (BigDecimal subtotal : categoryTotals.values()) {
            productTotal = productTotal.add(subtotal);
        }

        BigDecimal totalTax = BigDecimal.ZERO;

        // Apply category discounts before calculating tax.
        for (Map.Entry<K2703390_ProductCategory, BigDecimal> entry
                : categoryTotals.entrySet()) {

            K2703390_ProductCategory category = entry.getKey();
            BigDecimal categorySubtotal = entry.getValue();

            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(category);

            BigDecimal discountedSubtotal = categorySubtotal;

            // Discounts apply only when the combined product total
            // exceeds LKR 10,000.
            if (productTotal.compareTo(new BigDecimal("10000.00")) > 0) {

                BigDecimal discount = categorySubtotal
                        .multiply(strategy.getDiscountRate())
                        .setScale(2, RoundingMode.HALF_UP);

                discountedSubtotal =
                        categorySubtotal.subtract(discount);
            }

            // Calculate tax using the category-specific tax rate.
            BigDecimal categoryTax = discountedSubtotal
                    .multiply(strategy.getTaxRate())
                    .setScale(2, RoundingMode.HALF_UP);

            totalTax = totalTax.add(categoryTax);
        }

        return totalTax;
    }

    @Override
    public BigDecimal getAmount() {
        return billComponent.getAmount().add(getTaxAmount());
    }

    @Override
    public String getDescription() {
        return billComponent.getDescription() + " - Tax";
    }
}
