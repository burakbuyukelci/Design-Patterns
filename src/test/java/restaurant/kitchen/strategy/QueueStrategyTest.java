package restaurant.kitchen.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.kitchen.KitchenQueue;
import restaurant.menu.Burger;
import restaurant.menu.Lemonade;
import restaurant.menu.Pizza;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueueStrategyTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    @Test
    void switchesStrategiesDynamicallyAndReordersPendingQueue() {
        KitchenQueue queue = new KitchenQueue(); // defaults to FIFO

        Order normalPizza = new OrderBuilder().forTable(1).addItem(new Pizza()).build();          // ID 1, 10 min, NORMAL
        Order normalBurger = new OrderBuilder().forTable(2).addItem(new Burger()).build();        // ID 2, 6 min, NORMAL
        Order urgentLemonade = new OrderBuilder().forTable(3).addItem(new Lemonade()).urgent().build(); // ID 3, 2 min, URGENT
        Order normalLemonade = new OrderBuilder().forTable(4).addItem(new Lemonade()).build();    // ID 4, 2 min, NORMAL

        queue.submitOrder(normalPizza);
        queue.submitOrder(normalBurger);
        queue.submitOrder(urgentLemonade);
        queue.submitOrder(normalLemonade);

        assertEquals(
                List.of(1, 2, 3, 4),
                queue.getPendingOrders().stream().map(Order::getId).toList());

        queue.setStrategy(new PriorityStrategy());
        assertEquals(
                List.of(3, 1, 2, 4),
                queue.getPendingOrders().stream().map(Order::getId).toList());

        queue.setStrategy(new ShortestPrepTimeStrategy());
        assertEquals(
                List.of(3, 4, 2, 1),
                queue.getPendingOrders().stream().map(Order::getId).toList());
    }
}
