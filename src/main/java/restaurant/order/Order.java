package restaurant.order;

import restaurant.notification.OrderNotification;
import restaurant.notification.OrderObserver;
import restaurant.order.state.OrderState;
import restaurant.order.state.PlacedState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Central domain entity serving as Product (Builder), Context (State), and Subject (Observer).
 */
public class Order {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int id;
    private final int tableNumber;
    private final List<OrderItem> items;
    private final String note;
    private final OrderPriority priority;
    private final LocalDateTime createdAt;
    private final List<OrderObserver> observers = new ArrayList<>();
    private OrderState state;

    Order(
            int id,
            int tableNumber,
            List<OrderItem> items,
            String note,
            OrderPriority priority,
            List<OrderObserver> initialObservers) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.note = note == null ? "" : note.trim();
        this.priority = priority == null ? OrderPriority.NORMAL : priority;
        this.createdAt = LocalDateTime.now();
        this.state = new PlacedState();
        if (initialObservers != null) {
            for (OrderObserver observer : initialObservers) {
                addObserver(observer);
            }
        }
    }

    public int getId() {
        return id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getNote() {
        return note;
    }

    public OrderPriority getPriority() {
        return priority;
    }

    public boolean isUrgent() {
        return priority == OrderPriority.URGENT;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderState getState() {
        return state;
    }

    public String getStatusName() {
        return state.getName();
    }

    public double getTotalPrice() {
        double total = 0.0;
        for (OrderItem line : items) {
            total += line.getLineTotal();
        }
        return total;
    }

    public int getEstimatedPrepTimeMinutes() {
        int totalMinutes = 0;
        for (OrderItem line : items) {
            totalMinutes += line.getLinePrepTimeMinutes();
        }
        return totalMinutes;
    }

    public Set<String> getAllergens() {
        Set<String> allergens = new LinkedHashSet<>();
        for (OrderItem line : items) {
            allergens.addAll(line.getAllergens());
        }
        return Collections.unmodifiableSet(allergens);
    }

    public void addObserver(OrderObserver observer) {
        Objects.requireNonNull(observer, "Observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    public void start() {
        state.start(this);
    }

    public void markReady() {
        state.markReady(this);
    }

    public void deliver() {
        state.deliver(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void revert() {
        state.revert(this);
    }

    /**
     * Transitions the order to {@code nextState} and notifies all registered {@link OrderObserver}s.
     * Intended to be invoked by {@link OrderState} implementations.
     */
    public void transitionTo(OrderState nextState) {
        Objects.requireNonNull(nextState, "Next state must not be null");
        String previous = this.state.getName();
        this.state = nextState;
        notifyObservers(previous, nextState.getName());
    }

    private void notifyObservers(String previousState, String newState) {
        OrderNotification notification = new OrderNotification(
                id,
                tableNumber,
                previousState,
                newState,
                isUrgent(),
                getEstimatedPrepTimeMinutes(),
                getAllergens());
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.onOrderStatusChanged(notification);
        }
    }

    public String formatSummary() {
        Set<String> allergens = getAllergens();
        String allergenInfo = allergens.isEmpty() ? "none" : String.join(", ", allergens);
        String priorityTag = isUrgent() ? " [URGENT]" : "";
        return String.format(
                Locale.US,
                "Order #%d (Table %d)%s | %s | $%.2f | ETA %d min | allergens: %s",
                id,
                tableNumber,
                priorityTag,
                getStatusName(),
                getTotalPrice(),
                getEstimatedPrepTimeMinutes(),
                allergenInfo);
    }

    public String formatReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append(String.format(Locale.US, "RECEIPT - ORDER #%d (Table %d)%n", id, tableNumber));
        sb.append("Created : ").append(createdAt.format(TIME_FMT)).append("\n");
        sb.append("Status  : ").append(getStatusName()).append("\n");
        sb.append("Priority: ").append(priority).append("\n");
        if (!note.isBlank()) {
            sb.append("Note    : ").append(note).append("\n");
        }
        sb.append("----------------------------------------\n");
        for (OrderItem line : items) {
            sb.append(String.format(
                    Locale.US,
                    "%dx %-28s $%6.2f (%d min)%n",
                    line.quantity(),
                    line.item().getDescription(),
                    line.getLineTotal(),
                    line.getLinePrepTimeMinutes()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format(Locale.US, "Total Price : $%.2f%n", getTotalPrice()));
        sb.append(String.format(Locale.US, "Estimated ETA: %d min%n", getEstimatedPrepTimeMinutes()));
        Set<String> allergens = getAllergens();
        sb.append("Allergens   : ").append(allergens.isEmpty() ? "none" : String.join(", ", allergens)).append("\n");
        sb.append("========================================");
        return sb.toString();
    }
}
