package restaurant.order;

import restaurant.menu.MenuItem;

import java.util.Objects;
import java.util.Set;

/**
 * Immutable line item pairing a customized {@link MenuItem} with a positive quantity.
 */
public record OrderItem(MenuItem item, int quantity) {

    public OrderItem {
        Objects.requireNonNull(item, "MenuItem must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Item quantity must be positive, got: " + quantity);
        }
    }

    public double getLineTotal() {
        return item.getPrice() * quantity;
    }

    public int getLinePrepTimeMinutes() {
        return item.getPrepTimeMinutes() * quantity;
    }

    public Set<String> getAllergens() {
        return item.getAllergens();
    }
}
