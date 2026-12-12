
package freshmart.pattern.state;

import freshmart.model.K2703390_DeliveryOrder;

public class K2703390_OutForDeliveryState
        extends K2703390_AbstractOrderState {

    @Override
    public String getStatus() {
        return "OUT_FOR_DELIVERY";
    }

    // Prevent cancellation when the order is out for delivery
    @Override
    public void cancel(K2703390_DeliveryOrder order) {

        throw new IllegalStateException(
                "Your order is already out for delivery "
                + "and can no longer be cancelled."
        );
    }

    @Override
    public void markDelivered(K2703390_DeliveryOrder order) {

        order.setCurrentState(new K2703390_DeliveredState());

        System.out.println("Order delivered successfully.");
    }
}
