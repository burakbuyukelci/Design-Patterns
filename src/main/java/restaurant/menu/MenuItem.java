package restaurant.menu;

import java.util.Set;

/**
 * Component interface in the Decorator pattern representing any orderable menu item
 * or decorated customization chain.
 */
public interface MenuItem {

    /**
     * Returns the base item name.
     */
    String getName();

    /**
     * Returns the full description including any applied add-ons.
     */
    String getDescription();

    /**
     * Returns the total unit price in USD including add-ons.
     */
    double getPrice();

    /**
     * Returns the estimated preparation time in minutes including add-ons.
     */
    int getPrepTimeMinutes();

    /**
     * Returns an unmodifiable set of allergen tags associated with this item and its add-ons.
     */
    Set<String> getAllergens();

    /**
     * Returns the category of the underlying menu item.
     */
    MenuCategory getCategory();
}
