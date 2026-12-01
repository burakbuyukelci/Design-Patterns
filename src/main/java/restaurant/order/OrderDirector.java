package restaurant.order;

import restaurant.menu.Burger;
import restaurant.menu.Cheesecake;
import restaurant.menu.Coffee;
import restaurant.menu.Lemonade;
import restaurant.menu.MenuItem;
import restaurant.menu.addon.ExtraCheese;
import restaurant.menu.addon.LargeSize;
import restaurant.menu.addon.OatMilk;

/**
 * Director in the Builder pattern providing ready-made preset order templates
 * (Quick Breakfast and Kids Menu).
 */
public class OrderDirector {

    public Order constructQuickBreakfast(OrderBuilder builder, int tableNumber) {
        MenuItem coffee = new LargeSize(new OatMilk(new Coffee()));
        MenuItem pastry = new Cheesecake();

        return builder
                .forTable(tableNumber)
                .addItem(coffee, 1)
                .addItem(pastry, 1)
                .note("Quick Breakfast Preset")
                .build();
    }

    public Order constructKidsMenu(OrderBuilder builder, int tableNumber) {
        MenuItem kidsBurger = new ExtraCheese(new Burger());
        MenuItem drink = new Lemonade();

        return builder
                .forTable(tableNumber)
                .addItem(kidsBurger, 1)
                .addItem(drink, 1)
                .note("Kids Menu Preset")
                .build();
    }
}
