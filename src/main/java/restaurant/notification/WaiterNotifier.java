package restaurant.notification;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ConcreteObserver responsible for notifying the waiter assigned to a table.
 */
public class WaiterNotifier implements OrderObserver {

    private final PrintStream out;
    private final List<String> notifications = new ArrayList<>();

    public WaiterNotifier() {
        this(System.out);
    }

    public WaiterNotifier(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onOrderStatusChanged(OrderNotification notification) {
        String actionHint = switch (notification.newState()) {
            case "READY" -> "Please pick up and deliver to Table " + notification.tableNumber() + ".";
            case "PREPARING" -> "Kitchen has started preparing this order.";
            case "DELIVERED" -> "Order delivered to Table " + notification.tableNumber() + ".";
            case "CANCELLED" -> "Order has been cancelled.";
            case "PLACED" -> "Order returned to kitchen queue.";
            default -> "Status updated.";
        };

        String formatted = String.format(
                "[WAITER NOTIFIER] Table %d | Order #%d is now %s (%s)",
                notification.tableNumber(),
                notification.orderId(),
                notification.newState(),
                actionHint);

        notifications.add(formatted);
        out.println(formatted);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
