package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing freshly brewed artisan coffee.
 */
public class Coffee extends BaseMenuItem {

    public Coffee() {
        super("Coffee", "Artisan Espresso Coffee", 4.00, 3, MenuCategory.DRINK, Set.of());
    }
}
