package restaurant.menu.addon;

import restaurant.menu.MenuItem;

import java.util.Set;

/**
 * ConcreteDecorator substituting or adding creamy oat milk (contains oats allergen).
 */
public class OatMilk extends AddOnDecorator {

    public OatMilk(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "Oat Milk";
    }

    @Override
    protected double getAddOnPrice() {
        return 1.00;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 1;
    }

    @Override
    protected Set<String> getAddOnAllergens() {
        return Set.of("oats");
    }
}
