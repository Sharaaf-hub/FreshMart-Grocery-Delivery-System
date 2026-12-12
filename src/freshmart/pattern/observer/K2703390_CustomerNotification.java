
package freshmart.pattern.observer;

public class K2703390_CustomerNotification
        implements K2703390_OrderObserver {
    @Override
    public void update(
            String orderId,
            String customerName,
            String orderStatus) {

        System.out.println("\n========== CUSTOMER NOTIFICATION ==========");
        System.out.println("\nHello " + customerName + ",");
        switch (orderStatus) {
            case "PLACED":
                System.out.println(
                        "Your order " + orderId
                        + " has been placed successfully."
                );
                System.out.println(
                        "Thank you for shopping with FreshMart!"
                );
                break;
            case "OUT_FOR_DELIVERY":
                System.out.println(
                        "Good news! Your order " + orderId
                        + " is now out for delivery."
                );
                System.out.println(
                        "Your order is on its way. Thank you for shopping with FreshMart!"
                );
                break;
            case "DELIVERED":
                System.out.println(
                        "Your order " + orderId
                        + " has been delivered successfully."
                );
                System.out.println(
                        "We hope you enjoy your purchase. Thank you for choosing FreshMart!"
                );
                break;
            case "CANCELLED":
                System.out.println(
                        "Your order " + orderId
                        + " has been cancelled successfully."
                );
                break;
            default:
                System.out.println(
                        "The status of your order " + orderId
                        + " has been updated to " + orderStatus + "."
                );
                break;
        }
        System.out.println("\n============================================");
    }
}
