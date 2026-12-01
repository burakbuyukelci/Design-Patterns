package restaurant.kitchen;

import restaurant.order.Order;

import java.util.Objects;

/**
 * ConcreteCommand that dequeues a pending order and transitions it from PLACED to PREPARING.
 * Undoable: reverts the order back to PLACED and restores it to the kitchen queue.
 */
public class PrepareOrderCommand implements KitchenCommand {

    private final KitchenQueue queue;
    private final Order order;

    public PrepareOrderCommand(KitchenQueue queue, Order order) {
        this.queue = Objects.requireNonNull(queue, "KitchenQueue must not be null");
        this.order = Objects.requireNonNull(order, "Order must not be null");
    }

    @Override
    public void execute() {
        queue.removeFromPending(order);
        try {
            order.start();
        } catch (RuntimeException ex) {
            queue.requeue(order);
            throw ex;
        }
    }

    @Override
    public void undo() {
        order.revert();
        queue.requeue(order);
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public String getActionName() {
        return "PREPARE";
    }

    @Override
    public int getOrderId() {
        return order.getId();
    }

    @Override
    public String getDescription() {
        return "Started preparing Order #" + order.getId() + " (Table " + order.getTableNumber() + ")";
    }
}
