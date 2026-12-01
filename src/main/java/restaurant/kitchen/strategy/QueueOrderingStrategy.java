package restaurant.kitchen.strategy;

import restaurant.order.Order;

import java.util.List;

/**
 * Strategy interface in the Strategy pattern defining how pending orders
 * in {@link restaurant.kitchen.KitchenQueue} are prioritized and ordered.
 */
public interface QueueOrderingStrategy {

    String getName();

    List<Order> sort(List<Order> pendingOrders);
}
