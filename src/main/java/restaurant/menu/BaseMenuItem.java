package restaurant.menu;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Shared base implementation for concrete {@link MenuItem} entries.
 */
public abstract class BaseMenuItem implements MenuItem {

    private final String name;
    private final String description;
    private final double price;
    private final int prepTimeMinutes;
    private final MenuCategory category;
    private final Set<String> allergens;

    protected BaseMenuItem(
            String name,
            String description,
            double price,
            int prepTimeMinutes,
            MenuCategory category,
            Set<String> allergens) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.prepTimeMinutes = prepTimeMinutes;
        this.category = category;
        this.allergens = Collections.unmodifiableSet(new LinkedHashSet<>(allergens));
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    @Override
    public Set<String> getAllergens() {
        return allergens;
    }

    @Override
    public MenuCategory getCategory() {
        return category;
    }
}
