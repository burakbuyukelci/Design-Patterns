package restaurant.notification;

import java.util.Set;

/**
 * Immutable event payload delivered to {@link OrderObserver} instances when an order transitions state.
 */
public record OrderNotification(
        int orderId,
        int tableNumber,
        String previousState,
        String newState,
        boolean urgent,
        int etaMinutes,
        Set<String> allergens) {

    public OrderNotification {
        allergens = allergens == null ? Set.of() : Set.copyOf(allergens);
    }
}
