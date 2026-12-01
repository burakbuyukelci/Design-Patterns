package restaurant.order.state;

import restaurant.order.Order;

/**
 * Base class for {@link OrderState} implementations that rejects invalid transitions uniformly.
 */
public abstract class AbstractOrderState implements OrderState {

    protected InvalidStateTransitionException invalidTransition(Order order, String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " order #" + order.getId() + " while in state " + getName() + ".");
    }

    @Override
    public void start(Order order) {
        throw invalidTransition(order, "start preparing");
    }

    @Override
    public void markReady(Order order) {
        throw invalidTransition(order, "mark as READY");
    }

    @Override
    public void deliver(Order order) {
        throw invalidTransition(order, "deliver");
    }

    @Override
    public void cancel(Order order) {
        throw invalidTransition(order, "cancel");
    }

    @Override
    public void revert(Order order) {
        throw invalidTransition(order, "revert");
    }
}
