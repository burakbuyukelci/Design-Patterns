package restaurant.order.state;

import restaurant.order.Order;

/**
 * Initial order state representing a submitted order waiting in the kitchen queue.
 * Valid outgoing transitions: {@code start()} -> PREPARING, {@code cancel()} -> CANCELLED.
 */
public class PlacedState extends AbstractOrderState {

    @Override
    public String getName() {
        return "PLACED";
    }

    @Override
    public void start(Order order) {
        order.transitionTo(new PreparingState());
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState());
    }
}
