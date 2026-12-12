
package freshmart.pattern.decorator;

import java.math.BigDecimal;

import freshmart.model.K2703390_DeliveryOrder;
import freshmart.model.K2703390_OrderItem;

public class K2703390_ProductTotal implements K2703390_BillComponent {

    private K2703390_DeliveryOrder order;

    public K2703390_ProductTotal(K2703390_DeliveryOrder order) {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }

        this.order = order;
    }

    @Override
    public BigDecimal getAmount() {

        BigDecimal total = BigDecimal.ZERO;

        for (K2703390_OrderItem item : order.getOrderItems()) {

            BigDecimal subtotal = item.getSubtotal();

            total = total.add(subtotal);
        }

        return total;
    }

    @Override
    public String getDescription() {
        return "Product Total";
    }
}
