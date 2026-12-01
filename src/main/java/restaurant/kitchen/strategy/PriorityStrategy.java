package restaurant.kitchen.strategy;

import restaurant.order.Order;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ConcreteStrategy placing URGENT orders ahead of NORMAL orders, preserving FIFO order within ties.
 */
public class PriorityStrategy implements QueueOrderingStrategy {

    @Override
    public String getName() {
        return "priority";
    }

    @Override
    public List<Order> sort(List<Order> pendingOrders) {
        List<Order> sorted = new ArrayList<>(pendingOrders);
        sorted.sort(Comparator.comparing(Order::isUrgent).reversed()
                .thenComparingInt(Order::getId));
        return sorted;
    }
}
