package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing a classic house burger.
 */
public class Burger extends BaseMenuItem {

    public Burger() {
        super("Burger", "Classic House Burger", 12.00, 6, MenuCategory.MAIN, Set.of());
    }
}
