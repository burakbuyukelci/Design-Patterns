package restaurant.menu.addon;

import restaurant.menu.MenuItem;

/**
 * ConcreteDecorator adding crispy smoked turkey bacon strips.
 */
public class CrispyBacon extends AddOnDecorator {

    public CrispyBacon(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "Crispy Bacon";
    }

    @Override
    protected double getAddOnPrice() {
        return 2.00;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 2;
    }
}
