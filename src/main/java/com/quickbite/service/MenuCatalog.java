package com.quickbite.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.quickbite.model.MenuItem;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.MenuItemRepository;

/**
 * Manages the restaurant menu catalog, item metadata (descriptions & images),
 * and category/search filtering.
 */
public class MenuCatalog {

    private List<MenuItem> items = new ArrayList<>();
    private final Map<Integer, String> imageMap = new LinkedHashMap<>();
    private final Map<Integer, String> descMap = new LinkedHashMap<>();

    public List<MenuItem> getItems() {
        return items;
    }

    public void setItems(List<MenuItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void addItem(MenuItem item) {
        if (item != null) {
            items.add(item);
        }
    }

    public void addItem(MenuItem item, String imageFileName, String description) {
        if (item != null) {
            items.add(item);
            if (imageFileName != null) {
                imageMap.put(item.getItemId(), imageFileName);
            }
            if (description != null) {
                descMap.put(item.getItemId(), description);
            }
        }
    }

    public MenuItem getItem(int id) {
        for (MenuItem item : items) {
            if (item.getItemId() == id) {
                return item;
            }
        }
        return null;
    }

    public String getImageName(int itemId) {
        return imageMap.get(itemId);
    }

    public String getDescription(MenuItem item) {
        if (item == null) {
            return "";
        }
        return descMap.getOrDefault(item.getItemId(), item.getCategory());
    }

    public void updatePrice(int id, double newPrice) {
        MenuItem item = getItem(id);
        if (item != null) {
            item.setPrice(newPrice);
        }
    }

    public List<MenuItem> filter(String category, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        boolean allCategories = category == null || "All".equalsIgnoreCase(category);

        List<MenuItem> filtered = new ArrayList<>();
        for (MenuItem item : items) {
            if (!item.isAvailable()) {
                continue;
            }
            boolean matchesCat = allCategories
                    || (item.getCategory() != null && item.getCategory().equalsIgnoreCase(category));
            boolean matchesQuery = normalizedQuery.isEmpty()
                    || (item.getName() != null && item.getName().toLowerCase().contains(normalizedQuery))
                    || (item.getCategory() != null && item.getCategory().toLowerCase().contains(normalizedQuery))
                    || getDescription(item).toLowerCase().contains(normalizedQuery);
            if (matchesCat && matchesQuery) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    /**
     * Loads the menu from MySQL when configured and reachable; otherwise seeds
     * the built-in Filipino favorites catalog so the app always works offline.
     */
    public static MenuCatalog loadDefault() {
        MenuCatalog catalog = new MenuCatalog();
        if (DatabaseConnection.isConfigured()) {
            try {
                MenuItemRepository repo = new MenuItemRepository();
                List<MenuItem> dbItems = repo.findAvailableItems();
                if (!dbItems.isEmpty()) {
                    for (MenuItem item : dbItems) {
                        catalog.addItem(item, guessImageForName(item.getName()), item.getCategory());
                    }
                    return catalog;
                }
            } catch (Exception ignored) {
                // Fall back to built-in catalog if DB is unreachable
            }
        }
        seedBuiltInItems(catalog);
        return catalog;
    }

    private static void seedBuiltInItems(MenuCatalog c) {
        c.addItem(createItem(1, "Chicken Adobo", "Meals", 149.00), "chicken adobo.jpg",
                "Savory braised chicken with garlic rice");
        c.addItem(createItem(2, "Chicken Inasal", "Meals", 159.00), "chicken inasal.jpg",
                "Grilled annatto chicken with java rice");
        c.addItem(createItem(3, "Sisig with Egg", "Meals", 165.00), "sisegg.jpg",
                "Crispy pork sisig topped with egg");
        c.addItem(createItem(4, "Beef Kaldereta", "Meals", 179.00), "kaldereta.jpg",
                "Rich tomato beef stew with veggies");
        c.addItem(createItem(5, "Lumpiang Shanghai", "Snacks", 75.00), "lumpia.jpg",
                "Crispy golden pork spring rolls");
        c.addItem(createItem(6, "Kwek-Kwek (6 pcs)", "Snacks", 55.00), "kwekwek.jpg",
                "Orange-battered quail eggs with dip");
        c.addItem(createItem(7, "Beef Empanada", "Snacks", 65.00), "empanada.jpg",
                "Flaky pastry filled with spiced beef");
        c.addItem(createItem(8, "Calamansi Juice", "Drinks", 45.00), "calamansi.jpg",
                "Refreshing freshly squeezed citrus");
        c.addItem(createItem(9, "Sago't Gulaman", "Drinks", 49.00), "gulaman.jpg",
                "Sweet brown sugar drink with pearls");
        c.addItem(createItem(10, "Iced Tea", "Drinks", 39.00), "tea.jpg",
                "Chilled house-brewed iced tea");
        c.addItem(createItem(11, "Leche Flan", "Desserts", 69.00), "leche.jpg",
                "Creamy caramel custard dessert");
        c.addItem(createItem(12, "Ube Halaya", "Desserts", 79.00), "ube.jpg",
                "Velvety purple yam delicacy");
    }

    private static MenuItem createItem(int id, String name, String category, double price) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setAvailability(true);
        return item;
    }

    private static String guessImageForName(String name) {
        if (name == null) {
            return null;
        }
        String n = name.toLowerCase();
        if (n.contains("adobo")) return "chicken adobo.jpg";
        if (n.contains("inasal") || n.contains("chicken")) return "chicken inasal.jpg";
        if (n.contains("sisig")) return "sisegg.jpg";
        if (n.contains("kaldereta")) return "kaldereta.jpg";
        if (n.contains("lumpia")) return "lumpia.jpg";
        if (n.contains("kwek")) return "kwekwek.jpg";
        if (n.contains("empanada")) return "empanada.jpg";
        if (n.contains("calamansi")) return "calamansi.jpg";
        if (n.contains("gulaman")) return "gulaman.jpg";
        if (n.contains("tea")) return "tea.jpg";
        if (n.contains("flan")) return "leche.jpg";
        if (n.contains("ube")) return "ube.jpg";
        return null;
    }
}
