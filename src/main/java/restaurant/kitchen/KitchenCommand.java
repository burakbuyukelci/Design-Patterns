package restaurant.kitchen;

/**
 * Command interface in the Command pattern encapsulating kitchen operations
 * so they can be queued, logged, and selectively undone.
 */
public interface KitchenCommand {

    void execute();

    void undo();

    boolean isUndoable();

    String getActionName();

    int getOrderId();

    String getDescription();
}
