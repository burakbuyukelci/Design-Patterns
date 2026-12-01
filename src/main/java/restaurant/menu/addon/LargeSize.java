package restaurant.menu.addon;

import restaurant.menu.MenuItem;

/**
 * ConcreteDecorator upgrading an item or drink to large portion size.
 */
public class LargeSize extends AddOnDecorator {

    public LargeSize(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "Large Size";
    }

    @Override
    protected double getAddOnPrice() {
        return 2.50;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 2;
    }
}
