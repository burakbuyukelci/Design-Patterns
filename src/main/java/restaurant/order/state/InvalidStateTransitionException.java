package restaurant.order.state;

/**
 * Thrown when an operation is attempted in an {@link OrderState} that does not permit it.
 */
public class InvalidStateTransitionException extends IllegalStateException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
