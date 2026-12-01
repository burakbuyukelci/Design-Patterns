package restaurant.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.menu.Burger;
import restaurant.menu.Lemonade;
import restaurant.menu.addon.BbqSauce;
import restaurant.menu.addon.ExtraCheese;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderBuilderTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    @Test
    void buildsValidOrderWithTotalsEtaAllergensAndReceipt() {
        Order order = new OrderBuilder()
                .forTable(5)
                .addItem(new BbqSauce(new ExtraCheese(new Burger())), 2)
                .addItem(new Lemonade(), 1)
                .note("No pickles")
                .urgent()
                .build();

        assertEquals(1, order.getId());
        assertEquals(5, order.getTableNumber());
        assertTrue(order.isUrgent());
        assertEquals("PLACED", order.getStatusName());
        assertEquals(32.00, order.getTotalPrice(), 0.001);
        assertEquals(18, order.getEstimatedPrepTimeMinutes());
        assertEquals(Set.of("milk"), order.getAllergens());

        String receipt = order.formatReceipt();
        assertTrue(receipt.contains("ORDER #1 (Table 5)"));
        assertTrue(receipt.contains("No pickles"));
        assertTrue(receipt.contains("$32.00"));
        assertTrue(receipt.contains("18 min"));
        assertTrue(receipt.contains("milk"));
    }

    @Test
    void rejectsMissingTableEmptyItemsAndInvalidQuantity() {
        OrderBuilder missingTable = new OrderBuilder().addItem(new Burger());
        assertThrows(IllegalStateException.class, missingTable::build);

        OrderBuilder emptyItems = new OrderBuilder().forTable(3);
        assertThrows(IllegalStateException.class, emptyItems::build);

        assertThrows(IllegalArgumentException.class, () -> new OrderBuilder().forTable(0));
        assertThrows(IllegalArgumentException.class, () -> new OrderBuilder().forTable(2).addItem(new Burger(), 0));
    }

    @Test
    void directorCreatesQuickBreakfastAndKidsMenuPresets() {
        OrderDirector director = new OrderDirector();

        Order breakfast = director.constructQuickBreakfast(new OrderBuilder(), 3);
        assertEquals(3, breakfast.getTableNumber());
        assertEquals(2, breakfast.getItems().size());
        assertTrue(breakfast.getNote().contains("Quick Breakfast"));
        assertTrue(breakfast.getAllergens().contains("oats"));
        assertTrue(breakfast.getAllergens().contains("milk"));

        Order kids = director.constructKidsMenu(new OrderBuilder(), 4);
        assertEquals(4, kids.getTableNumber());
        assertEquals(2, kids.getItems().size());
        assertTrue(kids.getNote().contains("Kids Menu"));
        assertEquals(Set.of("milk"), kids.getAllergens());
    }
}
