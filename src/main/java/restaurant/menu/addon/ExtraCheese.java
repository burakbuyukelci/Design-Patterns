package restaurant.menu.addon;

import restaurant.menu.MenuItem;

import java.util.Set;

/**
 * ConcreteDecorator adding melted cheddar cheese (contains milk allergen).
 */
public class ExtraCheese extends AddOnDecorator {

    public ExtraCheese(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "Extra Cheese";
    }

    @Override
    protected double getAddOnPrice() {
        return 1.50;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 1;
    }

    @Override
    protected Set<String> getAddOnAllergens() {
        return Set.of("milk");
    }
}
