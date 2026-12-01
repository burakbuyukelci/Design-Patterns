package restaurant.order.state;

/**
 * Terminal state indicating the order was cancelled prior to preparation.
 * All transition attempts throw {@link InvalidStateTransitionException}.
 */
public class CancelledState extends AbstractOrderState {

    @Override
    public String getName() {
        return "CANCELLED";
    }
}
