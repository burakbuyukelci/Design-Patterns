package restaurant.order.state;

/**
 * Terminal state indicating the order has been delivered to the customer's table.
 * All transition attempts throw {@link InvalidStateTransitionException}.
 */
public class DeliveredState extends AbstractOrderState {

    @Override
    public String getName() {
        return "DELIVERED";
    }
}
