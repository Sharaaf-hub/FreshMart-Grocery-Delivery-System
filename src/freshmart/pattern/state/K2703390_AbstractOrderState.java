
package freshmart.pattern.state;

import freshmart.model.K2703390_DeliveryOrder;

public abstract class K2703390_AbstractOrderState
        implements K2703390_OrderState {

    // Protected helper method
    protected void changeState(
            K2703390_DeliveryOrder order,
            K2703390_OrderState newState) {

        order.setCurrentState(newState);
    }

    @Override
    public void markOutForDelivery(K2703390_DeliveryOrder order) {
        throw new IllegalStateException(
                "Order cannot be moved to OUT_FOR_DELIVERY from its current state."
        );
    }

    @Override
    public void markDelivered(K2703390_DeliveryOrder order) {
        throw new IllegalStateException(
                "Order cannot be marked as DELIVERED from its current state."
        );
    }

    @Override
    public void cancel(K2703390_DeliveryOrder order) {
        throw new IllegalStateException(
                "Order cannot be cancelled from its current state."
        );
    }
}
