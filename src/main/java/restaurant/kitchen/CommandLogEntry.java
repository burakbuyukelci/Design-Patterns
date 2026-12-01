package restaurant.kitchen;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable audit record stored for every command executed or undone in {@link KitchenQueue}.
 */
public record CommandLogEntry(LocalDateTime timestamp, String action, int orderId, String details) {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String toString() {
        return String.format("[%s] %-10s | Order #%-2d | %s", timestamp.format(FMT), action, orderId, details);
    }
}
