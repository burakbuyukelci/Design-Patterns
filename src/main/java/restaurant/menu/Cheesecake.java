package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing a New York style cheesecake dessert.
 */
public class Cheesecake extends BaseMenuItem {

    public Cheesecake() {
        super("Cheesecake", "New York Cheesecake", 7.00, 4, MenuCategory.DESSERT, Set.of("milk", "eggs", "gluten"));
    }
}
