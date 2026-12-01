package restaurant.notification;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ConcreteObserver representing the kitchen display board.
 * Prints status transitions and highlights allergen warnings when present.
 */
public class KitchenDisplay implements OrderObserver {

    private final PrintStream out;
    private final List<String> alerts = new ArrayList<>();

    public KitchenDisplay() {
        this(System.out);
    }

    public KitchenDisplay(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onOrderStatusChanged(OrderNotification notification) {
        StringBuilder message = new StringBuilder();
        message.append("[KITCHEN DISPLAY] Order #")
                .append(notification.orderId())
                .append(" (Table ")
                .append(notification.tableNumber())
                .append("): ")
                .append(notification.previousState())
                .append(" -> ")
                .append(notification.newState())
                .append(" | ETA: ")
                .append(notification.etaMinutes())
                .append(" min");

        if (notification.urgent()) {
            message.append(" [URGENT]");
        }
        if (!notification.allergens().isEmpty()) {
            message.append(" | ALLERGEN ALERT: ")
                    .append(String.join(", ", notification.allergens()));
        }

        String formatted = message.toString();
        alerts.add(formatted);
        out.println(formatted);
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
