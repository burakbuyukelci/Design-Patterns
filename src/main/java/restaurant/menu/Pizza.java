package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing a wood-fired Margherita pizza.
 */
public class Pizza extends BaseMenuItem {

    public Pizza() {
        super("Pizza", "Margherita Pizza", 14.50, 10, MenuCategory.MAIN, Set.of("milk", "gluten"));
    }
}
