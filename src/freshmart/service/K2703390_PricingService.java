
package freshmart.service;

import freshmart.model.K2703390_ProductCategory;

import freshmart.pattern.strategy.K2703390_PricingStrategy;
import freshmart.pattern.strategy.K2703390_VegetablePricing;
import freshmart.pattern.strategy.K2703390_FruitPricing;
import freshmart.pattern.strategy.K2703390_DairyPricing;
import freshmart.pattern.strategy.K2703390_HouseholdPricing;

public class K2703390_PricingService {

    public K2703390_PricingStrategy getPricingStrategy(
            K2703390_ProductCategory category) {

        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category cannot be null."
            );
        }

        switch (category) {

            case VEGETABLES:
                return new K2703390_VegetablePricing();

            case FRUITS:
                return new K2703390_FruitPricing();

            case DAIRY:
                return new K2703390_DairyPricing();

            case HOUSEHOLD_ESSENTIALS:
                return new K2703390_HouseholdPricing();

            default:
                throw new IllegalArgumentException(
                        "Unsupported product category."
                );
        }
    }
}
