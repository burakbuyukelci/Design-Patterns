package restaurant.kitchen.strategy;

import restaurant.order.Order;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ConcreteStrategy ordering pending orders strictly by submission order (First-In, First-Out).
 */
public class FifoStrategy implements QueueOrderingStrategy {

    @Override
    public String getName() {
        return "fifo";
    }

    @Override
    public List<Order> sort(List<Order> pendingOrders) {
        List<Order> sorted = new ArrayList<>(pendingOrders);
        sorted.sort(Comparator.comparingInt(Order::getId));
        return sorted;
    }
}
