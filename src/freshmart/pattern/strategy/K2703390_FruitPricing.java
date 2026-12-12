
package freshmart.pattern.strategy;

import java.math.BigDecimal;

public class K2703390_FruitPricing
        implements K2703390_PricingStrategy {

    @Override
    public BigDecimal getDeliveryFee() {
        return new BigDecimal("350.00");
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return new BigDecimal("2500.00");
    }

    @Override
    public BigDecimal getDiscountRate() {
        return new BigDecimal("0.05");
    }

    @Override
    public BigDecimal getTaxRate() {
        return new BigDecimal("0.05");
    }
}
