package restaurant.order.state;

import restaurant.order.Order;

/**
 * State interface in the State pattern governing the lifecycle transitions of an {@link Order}.
 */
public interface OrderState {

    String getName();

    void start(Order order);

    void markReady(Order order);

    void deliver(Order order);

    void cancel(Order order);

    void revert(Order order);
}
