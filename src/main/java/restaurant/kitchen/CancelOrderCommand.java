package restaurant.kitchen;

import restaurant.order.Order;

import java.util.Objects;

/**
 * ConcreteCommand that cancels a PLACED order and removes it from the pending kitchen queue.
 * Not undoable per FR8.
 */
public class CancelOrderCommand implements KitchenCommand {

    private final KitchenQueue queue;
    private final Order order;

    public CancelOrderCommand(KitchenQueue queue, Order order) {
        this.queue = Objects.requireNonNull(queue, "KitchenQueue must not be null");
        this.order = Objects.requireNonNull(order, "Order must not be null");
    }

    @Override
    public void execute() {
        order.cancel();
        queue.removeFromPending(order);
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException(
                "Cannot undo cancellation for Order #" + order.getId() + "; cancelled orders are final.");
    }

    @Override
    public boolean isUndoable() {
        return false;
    }

    @Override
    public String getActionName() {
        return "CANCEL";
    }

    @Override
    public int getOrderId() {
        return order.getId();
    }

    @Override
    public String getDescription() {
        return "Cancelled Order #" + order.getId();
    }
}
