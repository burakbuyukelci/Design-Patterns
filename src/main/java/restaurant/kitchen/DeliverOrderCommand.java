package restaurant.kitchen;

import restaurant.order.Order;

import java.util.Objects;

/**
 * ConcreteCommand that marks a READY order as DELIVERED.
 * Not undoable per FR8.
 */
public class DeliverOrderCommand implements KitchenCommand {

    private final Order order;

    public DeliverOrderCommand(Order order) {
        this.order = Objects.requireNonNull(order, "Order must not be null");
    }

    @Override
    public void execute() {
        order.deliver();
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException(
                "Cannot undo delivery for Order #" + order.getId() + "; delivered orders are final.");
    }

    @Override
    public boolean isUndoable() {
        return false;
    }

    @Override
    public String getActionName() {
        return "DELIVER";
    }

    @Override
    public int getOrderId() {
        return order.getId();
    }

    @Override
    public String getDescription() {
        return "Delivered Order #" + order.getId() + " to Table " + order.getTableNumber();
    }
}
