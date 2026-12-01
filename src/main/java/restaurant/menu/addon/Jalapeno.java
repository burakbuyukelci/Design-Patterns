package restaurant.menu.addon;

import restaurant.menu.MenuItem;

/**
 * ConcreteDecorator adding sliced spicy jalapenos.
 */
public class Jalapeno extends AddOnDecorator {

    public Jalapeno(MenuItem wrappedItem) {
        super(wrappedItem);
    }

    @Override
    protected String getAddOnLabel() {
        return "Jalapeno";
    }

    @Override
    protected double getAddOnPrice() {
        return 1.00;
    }

    @Override
    protected int getAddOnPrepTimeMinutes() {
        return 1;
    }
}
