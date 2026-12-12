
package freshmart.pattern.decorator;

import java.math.BigDecimal;

public abstract class K2703390_BillDecorator
        implements K2703390_BillComponent {

    protected K2703390_BillComponent billComponent;

    public K2703390_BillDecorator(
            K2703390_BillComponent billComponent) {

        if (billComponent == null) {
            throw new IllegalArgumentException(
                    "Bill component cannot be null."
            );
        }

        this.billComponent = billComponent;
    }

    @Override
    public BigDecimal getAmount() {
        return billComponent.getAmount();
    }

    @Override
    public String getDescription() {
        return billComponent.getDescription();
    }
}
