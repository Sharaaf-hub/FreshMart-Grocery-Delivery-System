
package freshmart.pattern.state;

import freshmart.model.K2703390_DeliveryOrder;

public interface K2703390_OrderState {

    String getStatus();

    void markOutForDelivery(K2703390_DeliveryOrder order);

    void markDelivered(K2703390_DeliveryOrder order);

    void cancel(K2703390_DeliveryOrder order);
}
