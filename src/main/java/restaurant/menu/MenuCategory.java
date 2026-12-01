package restaurant.menu;

/**
 * Menu categories required by FR1 (starter, main, drink, dessert).
 */
public enum MenuCategory {
    STARTER("Starter"),
    MAIN("Main Course"),
    DRINK("Drink"),
    DESSERT("Dessert");

    private final String displayName;

    MenuCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
