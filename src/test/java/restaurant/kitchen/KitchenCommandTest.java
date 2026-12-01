package restaurant.kitchen;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.menu.Burger;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitchenCommandTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    @Test
    void undoRevertsMarkReadyAndPrepareOrderBackToQueue() {
        KitchenQueue queue = new KitchenQueue();
        Order order = new OrderBuilder().forTable(2).addItem(new Burger()).build();
        queue.submitOrder(order);

        queue.processNext();
        assertEquals("PREPARING", order.getStatusName());
        assertTrue(queue.getPendingOrders().isEmpty());

        queue.markReady(order.getId());
        assertEquals("READY", order.getStatusName());

        queue.undoLast();
        assertEquals("PREPARING", order.getStatusName());

        queue.undoLast();
        assertEquals("PLACED", order.getStatusName());
        assertEquals(1, queue.getPendingOrders().size());
    }

    @Test
    void deliverAndCancelCannotBeUndoneAndLogRecordsAllActions() {
        KitchenQueue queue = new KitchenQueue();
        Order o1 = new OrderBuilder().forTable(1).addItem(new Burger()).build();
        Order o2 = new OrderBuilder().forTable(2).addItem(new Burger()).build();
        queue.submitOrder(o1);
        queue.submitOrder(o2);

        queue.processNext();
        queue.markReady(o1.getId());
        queue.deliverOrder(o1.getId());
        assertEquals("DELIVERED", o1.getStatusName());
        assertThrows(UnsupportedOperationException.class, queue::undoLast);

        queue.cancelOrder(o2.getId());
        assertEquals("CANCELLED", o2.getStatusName());
        assertTrue(queue.getPendingOrders().isEmpty());
        assertThrows(UnsupportedOperationException.class, queue::undoLast);

        assertTrue(queue.getCommandLog().stream().anyMatch(e -> e.action().equals("DELIVER")));
        assertTrue(queue.getCommandLog().stream().anyMatch(e -> e.action().equals("CANCEL")));
    }
}
