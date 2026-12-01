package restaurant.notification;

/**
 * Observer interface in the Observer pattern for reacting to order lifecycle transitions.
 */
public interface OrderObserver {

    /**
     * Called whenever an observed order transitions between lifecycle states.
     */
    void onOrderStatusChanged(OrderNotification notification);
}
