package restaurant.menu;

import restaurant.menu.addon.BbqSauce;
import restaurant.menu.addon.CrispyBacon;
import restaurant.menu.addon.ExtraCheese;
import restaurant.menu.addon.Jalapeno;
import restaurant.menu.addon.LargeSize;
import restaurant.menu.addon.OatMilk;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * In-memory catalog of all base {@link MenuItem}s and available {@link restaurant.menu.addon.AddOnDecorator}s.
 */
public class MenuCatalog {

    public record AddOnSpec(String key, String label, double price, int prepTimeMinutes, String allergens) {
    }

    private final Map<String, Supplier<MenuItem>> items = new LinkedHashMap<>();
    private final Map<String, UnaryOperator<MenuItem>> addOnFactories = new LinkedHashMap<>();
    private final Map<String, AddOnSpec> addOnSpecs = new LinkedHashMap<>();

    public MenuCatalog() {
        registerItem("caesar-salad", CaesarSalad::new);
        registerItem("burger", Burger::new);
        registerItem("pizza", Pizza::new);
        registerItem("coffee", Coffee::new);
        registerItem("lemonade", Lemonade::new);
        registerItem("cheesecake", Cheesecake::new);

        registerAddOn("extra-cheese", "Extra Cheese", 1.50, 1, "milk", ExtraCheese::new);
        registerAddOn("bbq-sauce", "BBQ Sauce", 0.75, 1, "none", BbqSauce::new);
        registerAddOn("large-size", "Large Size", 2.50, 2, "none", LargeSize::new);
        registerAddOn("bacon", "Crispy Bacon", 2.00, 2, "none", CrispyBacon::new);
        registerAddOn("jalapeno", "Jalapeno", 1.00, 1, "none", Jalapeno::new);
        registerAddOn("oat-milk", "Oat Milk", 1.00, 1, "oats", OatMilk::new);
    }

    private void registerItem(String key, Supplier<MenuItem> supplier) {
        items.put(key, supplier);
    }

    private void registerAddOn(
            String key,
            String label,
            double price,
            int prepMinutes,
            String allergens,
            UnaryOperator<MenuItem> wrapper) {
        addOnFactories.put(key, wrapper);
        addOnSpecs.put(key, new AddOnSpec(key, label, price, prepMinutes, allergens));
    }

    public MenuItem createItem(String itemKey) {
        String normalized = normalizeKey(itemKey);
        Supplier<MenuItem> supplier = items.get(normalized);
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown menu item: '" + itemKey + "'. Available: " + items.keySet());
        }
        return supplier.get();
    }

    public MenuItem applyAddOn(MenuItem item, String addOnKey) {
        String normalized = normalizeKey(addOnKey);
        UnaryOperator<MenuItem> wrapper = addOnFactories.get(normalized);
        if (wrapper == null) {
            throw new IllegalArgumentException("Unknown add-on: '" + addOnKey + "'. Available: " + addOnFactories.keySet());
        }
        return wrapper.apply(item);
    }

    public MenuItem createCustomizedItem(String itemKey, List<String> addOnKeys) {
        MenuItem item = createItem(itemKey);
        if (addOnKeys != null) {
            for (String addOnKey : addOnKeys) {
                item = applyAddOn(item, addOnKey);
            }
        }
        return item;
    }

    public Map<String, MenuItem> getBaseItemsByKey() {
        Map<String, MenuItem> snapshot = new LinkedHashMap<>();
        for (Map.Entry<String, Supplier<MenuItem>> entry : items.entrySet()) {
            snapshot.put(entry.getKey(), entry.getValue().get());
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public Map<String, AddOnSpec> getAddOnSpecs() {
        return Collections.unmodifiableMap(addOnSpecs);
    }

    public String formatMenu() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESTAURANT MENU ===\n");
        Map<String, MenuItem> baseItems = getBaseItemsByKey();

        for (MenuCategory category : MenuCategory.values()) {
            sb.append("\n[").append(category.getDisplayName()).append("]\n");
            for (Map.Entry<String, MenuItem> entry : baseItems.entrySet()) {
                MenuItem item = entry.getValue();
                if (item.getCategory() == category) {
                    String allergenText = item.getAllergens().isEmpty()
                            ? "none"
                            : String.join(", ", item.getAllergens());
                    sb.append(String.format(
                            Locale.US,
                            "  %-14s | %-23s | $%5.2f | %2d min | allergens: %s%n",
                            entry.getKey(),
                            item.getDescription(),
                            item.getPrice(),
                            item.getPrepTimeMinutes(),
                            allergenText));
                }
            }
        }

        sb.append("\n[Available Add-Ons (--addon <key>)]\n");
        for (AddOnSpec spec : addOnSpecs.values()) {
            sb.append(String.format(
                    Locale.US,
                    "  %-14s | %-15s | +$%4.2f | +%d min | allergens: %s%n",
                    spec.key(),
                    spec.label(),
                    spec.price(),
                    spec.prepTimeMinutes(),
                    spec.allergens()));
        }
        return sb.toString();
    }

    private String normalizeKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return "";
        }
        return rawKey.trim().toLowerCase(Locale.ROOT);
    }
}
