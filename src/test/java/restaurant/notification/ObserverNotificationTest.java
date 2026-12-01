package restaurant.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.menu.Burger;
import restaurant.menu.Lemonade;
import restaurant.menu.addon.ExtraCheese;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObserverNotificationTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    @Test
    void notifiesKitchenDisplayAndWaiterWithAllergenAlert() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer);
        KitchenDisplay display = new KitchenDisplay(out);
        WaiterNotifier waiter = new WaiterNotifier(out);

        Order order = new OrderBuilder()
                .forTable(7)
                .addItem(new ExtraCheese(new Burger()))
                .addObserver(display)
                .addObserver(waiter)
                .build();

        order.start();
        order.markReady();

        assertEquals(2, display.getAlerts().size());
        assertEquals(2, waiter.getNotifications().size());
        assertTrue(display.getAlerts().get(0).contains("ALLERGEN ALERT: milk"));
        assertTrue(waiter.getNotifications().get(1).contains("READY"));
    }

    @Test
    void omitsAllergenAlertWhenNonePresentAndRespectsRemoval() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer);
        KitchenDisplay display = new KitchenDisplay(out);

        Order order = new OrderBuilder()
                .forTable(2)
                .addItem(new Lemonade())
                .addObserver(display)
                .build();

        order.start();
        assertEquals(1, display.getAlerts().size());
        assertFalse(display.getAlerts().get(0).contains("ALLERGEN ALERT"));

        order.removeObserver(display);
        order.markReady();
        assertEquals(1, display.getAlerts().size());
    }
}
