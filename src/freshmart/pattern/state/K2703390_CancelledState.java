
package freshmart.pattern.state;

public class K2703390_CancelledState
        extends K2703390_AbstractOrderState {

    @Override
    public String getStatus() {
        return "CANCELLED";
    }
}
