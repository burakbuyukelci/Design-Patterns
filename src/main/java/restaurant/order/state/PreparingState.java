package restaurant.order.state;

import restaurant.order.Order;

/**
 * Active kitchen preparation state.
 * Valid outgoing transitions: {@code markReady()} -> READY, {@code revert()} -> PLACED.
 */
public class PreparingState extends AbstractOrderState {

    @Override
    public String getName() {
        return "PREPARING";
    }

    @Override
    public void markReady(Order order) {
        order.transitionTo(new ReadyState());
    }

    @Override
    public void revert(Order order) {
        order.transitionTo(new PlacedState());
    }
}
