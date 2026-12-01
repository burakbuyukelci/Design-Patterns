package restaurant.menu;

import org.junit.jupiter.api.Test;
import restaurant.menu.addon.BbqSauce;
import restaurant.menu.addon.ExtraCheese;
import restaurant.menu.addon.LargeSize;
import restaurant.menu.addon.OatMilk;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuDecoratorTest {

    @Test
    void catalogContainsAllFourCategories() {
        MenuCatalog catalog = new MenuCatalog();
        EnumSet<MenuCategory> found = EnumSet.noneOf(MenuCategory.class);
        catalog.getBaseItemsByKey().values().forEach(item -> found.add(item.getCategory()));
        assertEquals(EnumSet.allOf(MenuCategory.class), found);
    }

    @Test
    void decoratorAccumulatesPriceDescriptionPrepTimeAndAllergens() {
        MenuItem item = new BbqSauce(new ExtraCheese(new Burger()));

        assertEquals("Burger", item.getName());
        assertEquals(MenuCategory.MAIN, item.getCategory());
        assertEquals("Classic House Burger + Extra Cheese + BBQ Sauce", item.getDescription());
        assertEquals(14.25, item.getPrice(), 0.001);
        assertEquals(8, item.getPrepTimeMinutes());
        assertEquals(Set.of("milk"), item.getAllergens());
    }

    @Test
    void catalogAppliesMultipleAddOnsAndPreservesAllergens() {
        MenuCatalog catalog = new MenuCatalog();
        MenuItem coffee = catalog.createCustomizedItem("coffee", List.of("oat-milk", "large-size"));

        assertEquals(7.50, coffee.getPrice(), 0.001);
        assertEquals(6, coffee.getPrepTimeMinutes());
        assertEquals(Set.of("oats"), coffee.getAllergens());
        assertTrue(coffee.getDescription().contains("Oat Milk"));
        assertTrue(coffee.getDescription().contains("Large Size"));
    }

    @Test
    void manualStackingLargeSizeOnOatMilkMatchesCatalog() {
        MenuItem direct = new LargeSize(new OatMilk(new Coffee()));
        assertEquals(7.50, direct.getPrice(), 0.001);
        assertEquals(Set.of("oats"), direct.getAllergens());
    }

    @Test
    void unknownItemOrAddOnThrowsIllegalArgumentException() {
        MenuCatalog catalog = new MenuCatalog();
        assertThrows(IllegalArgumentException.class, () -> catalog.createItem("sushi"));
        assertThrows(IllegalArgumentException.class, () -> catalog.applyAddOn(new Burger(), "truffle"));
    }
}
