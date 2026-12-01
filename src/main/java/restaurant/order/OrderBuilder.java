package restaurant.order;

import restaurant.menu.MenuItem;
import restaurant.notification.OrderObserver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Builder in the Builder pattern for constructing valid {@link Order} instances step-by-step.
 * Enforces domain invariants (positive table number and at least one item) on {@link #build()}.
 */
public class OrderBuilder {

    private static final AtomicInteger ID_SEQUENCE = new AtomicInteger(0);

    private int tableNumber;
    private final List<OrderItem> items = new ArrayList<>();
    private String note = "";
    private OrderPriority priority = OrderPriority.NORMAL;
    private final List<OrderObserver> observers = new ArrayList<>();

    public static void resetIdSequence() {
        ID_SEQUENCE.set(0);
    }

    public OrderBuilder forTable(int tableNumber) {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be positive, got: " + tableNumber);
        }
        this.tableNumber = tableNumber;
        return this;
    }

    public OrderBuilder addItem(MenuItem item) {
        return addItem(item, 1);
    }

    public OrderBuilder addItem(MenuItem item, int quantity) {
        Objects.requireNonNull(item, "MenuItem must not be null");
        this.items.add(new OrderItem(item, quantity));
        return this;
    }

    public OrderBuilder note(String note) {
        this.note = note == null ? "" : note;
        return this;
    }

    public OrderBuilder priority(OrderPriority priority) {
        this.priority = Objects.requireNonNull(priority, "Priority must not be null");
        return this;
    }

    public OrderBuilder urgent() {
        return priority(OrderPriority.URGENT);
    }

    public OrderBuilder addObserver(OrderObserver observer) {
        Objects.requireNonNull(observer, "Observer must not be null");
        if (!this.observers.contains(observer)) {
            this.observers.add(observer);
        }
        return this;
    }

    public OrderBuilder addObservers(Collection<OrderObserver> observers) {
        if (observers != null) {
            for (OrderObserver observer : observers) {
                addObserver(observer);
            }
        }
        return this;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public int getItemCount() {
        return items.size();
    }

    public Order build() {
        if (tableNumber <= 0) {
            throw new IllegalStateException("Cannot build order without a valid positive table number.");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot build an empty order; add at least one menu item.");
        }
        int nextId = ID_SEQUENCE.incrementAndGet();
        return new Order(nextId, tableNumber, items, note, priority, observers);
    }
}
