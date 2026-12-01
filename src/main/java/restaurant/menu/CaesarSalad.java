package restaurant.menu;

import java.util.Set;

/**
 * ConcreteComponent representing a fresh Caesar salad starter.
 */
public class CaesarSalad extends BaseMenuItem {

    public CaesarSalad() {
        super("Caesar Salad", "Crisp Caesar Salad", 8.50, 5, MenuCategory.STARTER, Set.of("eggs"));
    }
}
