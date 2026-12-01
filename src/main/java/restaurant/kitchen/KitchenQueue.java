package restaurant.kitchen;

import restaurant.kitchen.strategy.FifoStrategy;
import restaurant.kitchen.strategy.QueueOrderingStrategy;
import restaurant.order.Order;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Invoker in the Command pattern and Context in the Strategy pattern.
 * Manages pending orders, executes kitchen commands, maintains an audit log,
 * and supports undo for reversible kitchen transitions.
 */
public class KitchenQueue {

    private final Map<Integer, Order> ordersById = new LinkedHashMap<>();
    private final List<Order> pendingOrders = new ArrayList<>();
    private final Deque<KitchenCommand> commandHistory = new ArrayDeque<>();
    private final List<CommandLogEntry> commandLog = new ArrayList<>();
    private QueueOrderingStrategy strategy;

    public KitchenQueue() {
        this(new FifoStrategy());
    }

    public KitchenQueue(QueueOrderingStrategy initialStrategy) {
        this.strategy = Objects.requireNonNull(initialStrategy, "QueueOrderingStrategy must not be null");
    }

    public void submitOrder(Order order) {
        Objects.requireNonNull(order, "Order must not be null");
        ordersById.put(order.getId(), order);
        pendingOrders.add(order);
        reorderPending();
        recordLog("SUBMIT", order.getId(), order.formatSummary());
    }

    public void setStrategy(QueueOrderingStrategy newStrategy) {
        this.strategy = Objects.requireNonNull(newStrategy, "Strategy must not be null");
        reorderPending();
        recordLog("STRATEGY", 0, "Switched queue ordering strategy to: " + newStrategy.getName());
    }

    public QueueOrderingStrategy getStrategy() {
        return strategy;
    }

    public Order processNext() {
        if (pendingOrders.isEmpty()) {
            throw new IllegalStateException("Kitchen queue is empty; no pending orders to prepare.");
        }
        Order nextOrder = pendingOrders.get(0);
        KitchenCommand command = new PrepareOrderCommand(this, nextOrder);
        executeCommand(command);
        return nextOrder;
    }

    public Order markReady(int orderId) {
        Order order = getOrder(orderId);
        executeCommand(new MarkReadyCommand(order));
        return order;
    }

    public Order deliverOrder(int orderId) {
        Order order = getOrder(orderId);
        executeCommand(new DeliverOrderCommand(order));
        return order;
    }

    public Order cancelOrder(int orderId) {
        Order order = getOrder(orderId);
        executeCommand(new CancelOrderCommand(this, order));
        return order;
    }

    public KitchenCommand undoLast() {
        if (commandHistory.isEmpty()) {
            throw new IllegalStateException("No kitchen command available to undo.");
        }
        KitchenCommand latest = commandHistory.peek();
        if (!latest.isUndoable()) {
            throw new UnsupportedOperationException(
                    "Cannot undo " + latest.getActionName() + " for Order #" + latest.getOrderId()
                            + ": delivery and cancellation cannot be undone.");
        }
        commandHistory.pop();
        latest.undo();
        recordLog("UNDO", latest.getOrderId(), "Undid " + latest.getActionName() + " (" + latest.getDescription() + ")");
        return latest;
    }

    void removeFromPending(Order order) {
        pendingOrders.remove(order);
    }

    void requeue(Order order) {
        if (!pendingOrders.contains(order)) {
            pendingOrders.add(order);
        }
        reorderPending();
    }

    private void executeCommand(KitchenCommand command) {
        command.execute();
        commandHistory.push(command);
        recordLog(command.getActionName(), command.getOrderId(), command.getDescription());
    }

    private void reorderPending() {
        List<Order> sorted = strategy.sort(pendingOrders);
        pendingOrders.clear();
        pendingOrders.addAll(sorted);
    }

    private void recordLog(String action, int orderId, String details) {
        commandLog.add(new CommandLogEntry(LocalDateTime.now(), action, orderId, details));
    }

    public Order getOrder(int orderId) {
        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order #" + orderId + " not found.");
        }
        return order;
    }

    public List<Order> getPendingOrders() {
        return Collections.unmodifiableList(new ArrayList<>(pendingOrders));
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(new ArrayList<>(ordersById.values()));
    }

    public List<CommandLogEntry> getCommandLog() {
        return Collections.unmodifiableList(commandLog);
    }
}
