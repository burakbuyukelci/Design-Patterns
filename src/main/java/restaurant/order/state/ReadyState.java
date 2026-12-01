package restaurant.order.state;

import restaurant.order.Order;

/**
 * Order finished by the kitchen and awaiting waiter delivery.
 * Valid outgoing transitions: {@code deliver()} -> DELIVERED, {@code revert()} -> PREPARING.
 */
public class ReadyState extends AbstractOrderState {

    @Override
    public String getName() {
        return "READY";
    }

    @Override
    public void deliver(Order order) {
        order.transitionTo(new DeliveredState());
    }

    @Override
    public void revert(Order order) {
        order.transitionTo(new PreparingState());
    }
}
