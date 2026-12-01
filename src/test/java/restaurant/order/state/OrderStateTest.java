package restaurant.order.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.menu.Burger;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    private Order sampleOrder() {
        return new OrderBuilder().forTable(1).addItem(new Burger()).build();
    }

    @Test
    void followsHappyPathPlacedToDelivered() {
        Order order = sampleOrder();
        assertEquals("PLACED", order.getStatusName());

        order.start();
        assertEquals("PREPARING", order.getStatusName());

        order.markReady();
        assertEquals("READY", order.getStatusName());

        order.deliver();
        assertEquals("DELIVERED", order.getStatusName());
    }

    @Test
    void allowsCancellationOnlyWhilePlaced() {
        Order placedOrder = sampleOrder();
        placedOrder.cancel();
        assertEquals("CANCELLED", placedOrder.getStatusName());

        Order preparingOrder = sampleOrder();
        preparingOrder.start();
        assertThrows(InvalidStateTransitionException.class, preparingOrder::cancel);
    }

    @Test
    void rejectsInvalidTransitionsAndTerminalModifications() {
        Order order = sampleOrder();
        assertThrows(InvalidStateTransitionException.class, order::markReady);
        assertThrows(InvalidStateTransitionException.class, order::deliver);
        assertThrows(InvalidStateTransitionException.class, order::revert);

        order.start();
        order.markReady();
        order.deliver();

        assertThrows(InvalidStateTransitionException.class, order::revert);
        assertThrows(InvalidStateTransitionException.class, order::cancel);
    }

    @Test
    void revertMovesReadyToPreparingAndPreparingToPlaced() {
        Order order = sampleOrder();
        order.start();
        order.markReady();
        assertEquals("READY", order.getStatusName());

        order.revert();
        assertEquals("PREPARING", order.getStatusName());

        order.revert();
        assertEquals("PLACED", order.getStatusName());
    }
}
