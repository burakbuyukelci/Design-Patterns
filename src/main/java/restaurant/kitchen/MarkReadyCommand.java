package restaurant.kitchen;

import restaurant.order.Order;

import java.util.Objects;

/**
 * ConcreteCommand that marks a PREPARING order as READY.
 * Undoable: reverts the order back to PREPARING.
 */
public class MarkReadyCommand implements KitchenCommand {

    private final Order order;

    public MarkReadyCommand(Order order) {
        this.order = Objects.requireNonNull(order, "Order must not be null");
    }

    @Override
    public void execute() {
        order.markReady();
    }

    @Override
    public void undo() {
        order.revert();
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public String getActionName() {
        return "MARK_READY";
    }

    @Override
    public int getOrderId() {
        return order.getId();
    }

    @Override
    public String getDescription() {
        return "Marked Order #" + order.getId() + " as READY";
    }
}
