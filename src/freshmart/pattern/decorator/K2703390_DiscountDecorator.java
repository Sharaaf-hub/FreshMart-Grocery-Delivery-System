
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

public class K2703390_DiscountDecorator
        extends K2703390_BillDecorator {
    private K2703390_DeliveryOrder order;
    private K2703390_PricingService pricingService;

    public K2703390_DiscountDecorator(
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
    public BigDecimal getDiscountAmount() {

        BigDecimal productTotal = billComponent.getAmount();

        // Discount applies only when the total exceeds LKR 10,000.
        if (productTotal.compareTo(
                new BigDecimal("10000.00")) <= 0) {

            return BigDecimal.ZERO;
        }
        Map<K2703390_ProductCategory, BigDecimal> categoryTotals =
                new EnumMap<>(K2703390_ProductCategory.class);
        // Calculate the product subtotal for each category.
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
        BigDecimal totalDiscount = BigDecimal.ZERO;

        // Apply each category's discount rate.
        for (Map.Entry<K2703390_ProductCategory, BigDecimal> entry
                : categoryTotals.entrySet()) {

            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(entry.getKey());

            BigDecimal categoryDiscount =
                    entry.getValue()
                            .multiply(strategy.getDiscountRate())
                            .setScale(2, RoundingMode.HALF_UP);

            totalDiscount = totalDiscount.add(categoryDiscount);
        }

        return totalDiscount;
    }

    @Override
    public BigDecimal getAmount() {

        return billComponent.getAmount()
                .subtract(getDiscountAmount());
    }

    @Override
    public String getDescription() {

        return billComponent.getDescription()
                + " - Category Discounts";
    }
}
