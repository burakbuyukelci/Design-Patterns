package restaurant.kitchen.strategy;

import restaurant.order.Order;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ConcreteStrategy prioritizing orders with the shortest estimated preparation time first.
 */
public class ShortestPrepTimeStrategy implements QueueOrderingStrategy {

    @Override
    public String getName() {
        return "shortest";
    }

    @Override
    public List<Order> sort(List<Order> pendingOrders) {
        List<Order> sorted = new ArrayList<>(pendingOrders);
        sorted.sort(Comparator.comparingInt(Order::getEstimatedPrepTimeMinutes)
                .thenComparing(Comparator.comparing(Order::isUrgent).reversed())
                .thenComparingInt(Order::getId));
        return sorted;
    }
}
