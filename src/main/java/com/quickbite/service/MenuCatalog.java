package com.quickbite.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.quickbite.config.AppConfig;
import com.quickbite.model.AddOn;
import com.quickbite.model.MenuItem;
import com.quickbite.repository.AddOnRepository;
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
            String resolvedImage = (imageFileName != null && !imageFileName.isBlank())
                    ? imageFileName.trim()
                    : item.getImagePath();
            if (resolvedImage != null && !resolvedImage.isBlank()) {
                item.setImagePath(resolvedImage);
                imageMap.put(item.getItemId(), resolvedImage);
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

    /** Returns the explicit image_path for an item, or null so Design renders a safe placeholder. */
    public String getImageName(int itemId) {
        String mapped = imageMap.get(itemId);
        if (mapped != null && !mapped.isBlank()) {
            return mapped;
        }
        MenuItem item = getItem(itemId);
        return (item != null && item.getImagePath() != null && !item.getImagePath().isBlank())
                ? item.getImagePath()
                : null;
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

    /**
     * Returns top-selling available items from order_item sales counts when MySQL is configured,
     * falling back to the first available items when no orders exist yet.
     */
    public List<MenuItem> getBestSellers(int limit) {
        int cap = Math.max(1, limit);
        if (DatabaseConnection.isConfigured()) {
            MenuItemRepository repo = new MenuItemRepository();
            List<MenuItem> bestSellers = repo.findBestSellers(cap);
            if (!bestSellers.isEmpty()) {
                return bestSellers;
            }
        }
        List<MenuItem> fallback = new ArrayList<>();
        for (MenuItem item : items) {
            if (item.isAvailable()) {
                fallback.add(item);
                if (fallback.size() >= cap) {
                    break;
                }
            }
        }
        return fallback;
    }

    /** Loads available add-ons from MySQL via AddOnRepository, falling back to AppConfig defaults. */
    public List<AddOn> loadAddOns() {
        if (DatabaseConnection.isConfigured()) {
            List<AddOn> dbAddOns = new AddOnRepository().findAll();
            if (!dbAddOns.isEmpty()) {
                return dbAddOns;
            }
        }
        return AppConfig.DEFAULT_ADD_ONS;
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
                        catalog.addItem(item, item.getImagePath(), item.getCategory());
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

    /** Reloads available menu items from MySQL when configured so admin updates apply immediately. */
    public void reloadFromDatabase() {
        if (!DatabaseConnection.isConfigured()) {
            return;
        }
        try {
            MenuItemRepository repo = new MenuItemRepository();
            List<MenuItem> dbItems = repo.findAvailableItems();
            items.clear();
            imageMap.clear();
            descMap.clear();
            for (MenuItem item : dbItems) {
                addItem(item, item.getImagePath(), item.getCategory());
            }
        } catch (Exception ignored) {
        }
    }

    private static void seedBuiltInItems(MenuCatalog c) {
        c.addItem(createItem(1, "Chicken Adobo", "Meals", 149.00, "chicken adobo.jpg"), "chicken adobo.jpg",
                "Savory braised chicken with garlic rice");
        c.addItem(createItem(2, "Chicken Inasal", "Meals", 159.00, "chicken inasal.jpg"), "chicken inasal.jpg",
                "Grilled annatto chicken with java rice");
        c.addItem(createItem(3, "Sisig with Egg", "Meals", 165.00, "sisegg.jpg"), "sisegg.jpg",
                "Crispy pork sisig topped with egg");
        c.addItem(createItem(4, "Beef Kaldereta", "Meals", 179.00, "kaldereta.jpg"), "kaldereta.jpg",
                "Rich tomato beef stew with veggies");
        c.addItem(createItem(5, "Lumpiang Shanghai", "Snacks", 75.00, "lumpia.jpg"), "lumpia.jpg",
                "Crispy golden pork spring rolls");
        c.addItem(createItem(6, "Kwek-Kwek (6 pcs)", "Snacks", 55.00, "kwekwek.jpg"), "kwekwek.jpg",
                "Orange-battered quail eggs with dip");
        c.addItem(createItem(7, "Beef Empanada", "Snacks", 65.00, "empanada.jpg"), "empanada.jpg",
                "Flaky pastry filled with spiced beef");
        c.addItem(createItem(8, "Calamansi Juice", "Drinks", 45.00, "calamansi.jpg"), "calamansi.jpg",
                "Refreshing freshly squeezed citrus");
        c.addItem(createItem(9, "Sago't Gulaman", "Drinks", 49.00, "gulaman.jpg"), "gulaman.jpg",
                "Sweet brown sugar drink with pearls");
        c.addItem(createItem(10, "Iced Tea", "Drinks", 39.00, "tea.jpg"), "tea.jpg",
                "Chilled house-brewed iced tea");
        c.addItem(createItem(11, "Leche Flan", "Desserts", 69.00, "leche.jpg"), "leche.jpg",
                "Creamy caramel custard dessert");
        c.addItem(createItem(12, "Ube Halaya", "Desserts", 79.00, "ube.jpg"), "ube.jpg",
                "Velvety purple yam delicacy");
    }

    private static MenuItem createItem(int id, String name, String category, double price, String imagePath) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setImagePath(imagePath);
        item.setAvailability(true);
        return item;
    }
}
