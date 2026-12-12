
package freshmart.pattern.decorator;

import java.math.BigDecimal;

import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;
import freshmart.service.K2703390_PricingService;
import freshmart.pattern.strategy.K2703390_PricingStrategy;

public class K2703390_DeliveryFeeDecorator
        extends K2703390_BillDecorator {

    private K2703390_DeliveryOrder order;
    private K2703390_PricingService pricingService;

    public K2703390_DeliveryFeeDecorator(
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

    public BigDecimal getDeliveryFee() {

        BigDecimal highestDeliveryFee = BigDecimal.ZERO;

        for (K2703390_OrderItem item : order.getOrderItems()) {

            K2703390_PricingStrategy strategy =
                    pricingService.getPricingStrategy(
                            item.getCategorySnapshot()
                    );

            BigDecimal deliveryFee = strategy.getDeliveryFee();

            if (deliveryFee.compareTo(highestDeliveryFee) > 0) {
                highestDeliveryFee = deliveryFee;
            }
        }

        return highestDeliveryFee;
    }

    @Override
    public BigDecimal getAmount() {

        return billComponent.getAmount().add(getDeliveryFee());
    }

    @Override
    public String getDescription() {

        return billComponent.getDescription() + " - Delivery Fee";
    }
}
