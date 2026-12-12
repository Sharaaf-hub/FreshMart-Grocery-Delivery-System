
package freshmart.pattern.strategy;

import java.math.BigDecimal;

public interface K2703390_PricingStrategy {

    BigDecimal getDeliveryFee();

    BigDecimal getMinimumOrderValue();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();
}
