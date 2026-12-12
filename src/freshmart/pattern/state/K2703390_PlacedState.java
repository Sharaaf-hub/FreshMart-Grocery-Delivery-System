
package freshmart.pattern.state;

import freshmart.model.K2703390_DeliveryOrder;

public class K2703390_PlacedState
        extends K2703390_AbstractOrderState {

    @Override
    public String getStatus() {
        return "PLACED";
    }

    @Override
    public void markOutForDelivery(K2703390_DeliveryOrder order) {

        changeState(order, new K2703390_OutForDeliveryState());

        System.out.println("Order is now out for delivery.");
    }

    @Override
    public void cancel(K2703390_DeliveryOrder order) {

        changeState(order, new K2703390_CancelledState());

        System.out.println("Order cancelled successfully.");
    }
}
