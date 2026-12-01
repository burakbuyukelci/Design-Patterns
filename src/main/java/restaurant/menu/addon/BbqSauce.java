package restaurant.menu.addon;

import restaurant.menu.MenuItem;

/**
 * ConcreteDecorator adding smoky house BBQ sauce.
 */
public class BbqSauce extends AddOnDecorator {

    public BbqSauce(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "BBQ Sauce";
    }

    @Override
    protected double getAddOnPrice() {
        return 0.75;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 1;
    }
}
