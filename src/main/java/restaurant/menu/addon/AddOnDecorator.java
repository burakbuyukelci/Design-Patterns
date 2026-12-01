package restaurant.menu.addon;

import restaurant.menu.MenuCategory;
import restaurant.menu.MenuItem;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract Decorator in the Decorator pattern.
 * Wraps a {@link MenuItem} and dynamically augments its description, price,
 * preparation time, and allergen tags without altering existing item classes.
 */
public abstract class AddOnDecorator implements MenuItem {

    protected final MenuItem wrappedItem;

    protected AddOnDecorator(MenuItem wrappedItem) {
        this.wrappedItem = Objects.requireNonNull(wrappedItem, "Wrapped MenuItem must not be null");
    }

    @Override
    public String getName() {
        return wrappedItem.getName();
    }

    @Override
    public MenuCategory getCategory() {
        return wrappedItem.getCategory();
    }

    @Override
    public String getDescription() {
        return wrappedItem.getDescription() + " + " + getAddOnLabel();
    }

    @Override
    public double getPrice() {
        return wrappedItem.getPrice() + getAddOnPrice();
    }

    @Override
    public int getPrepTimeMinutes() {
        return wrappedItem.getPrepTimeMinutes() + getAddOnPrepTimeMinutes();
    }

    @Override
    public Set<String> getAllergens() {
        Set<String> merged = new LinkedHashSet<>(wrappedItem.getAllergens());
        merged.addAll(getAddOnAllergens());
        return Collections.unmodifiableSet(merged);
    }

    protected abstract String getAddOnLabel();

    protected abstract double getAddOnPrice();

    protected abstract int getAddOnPrepTimeMinutes();

    protected Set<String> getAddOnAllergens() {
        return Set.of();
    }
}
