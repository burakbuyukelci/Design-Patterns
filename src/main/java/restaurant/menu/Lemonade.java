package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing fresh homemade lemonade.
 */
public class Lemonade extends BaseMenuItem {

    public Lemonade() {
        super("Lemonade", "Homemade Lemonade", 3.50, 2, MenuCategory.DRINK, Set.of());
    }
}
