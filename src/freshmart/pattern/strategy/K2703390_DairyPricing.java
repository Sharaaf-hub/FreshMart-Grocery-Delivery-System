
package freshmart.pattern.strategy;

import java.math.BigDecimal;

public class K2703390_DairyPricing
        implements K2703390_PricingStrategy {

    @Override
    public BigDecimal getDeliveryFee() {
        return new BigDecimal("400.00");
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return new BigDecimal("3000.00");
    }

    @Override
    public BigDecimal getDiscountRate() {
        return new BigDecimal("0.08");
    }

    @Override
    public BigDecimal getTaxRate() {
        return new BigDecimal("0.08");
    }
}
