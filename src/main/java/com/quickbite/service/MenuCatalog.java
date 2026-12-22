package com.quickbite.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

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

    private static final Logger LOGGER = Logger.getLogger(MenuCatalog.class.getName());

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

    /** Loads available add-ons from MySQL via AddOnRepository. */
    public List<AddOn> loadAddOns() {
        if (!DatabaseConnection.isConfigured()) {
            return List.of();
        }
        return new AddOnRepository().findAll();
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

    /** Loads available menu items from MySQL when configured; leaves catalog empty on failure. */
    public static MenuCatalog loadDefault() {
        MenuCatalog catalog = new MenuCatalog();
        catalog.reloadFromDatabase();
        return catalog;
    }

    /** Reloads available menu items from MySQL when configured so admin updates apply immediately. */
    public void reloadFromDatabase() {
        items.clear();
        imageMap.clear();
        descMap.clear();
        if (!DatabaseConnection.isConfigured()) {
            return;
        }
        try {
            MenuItemRepository repo = new MenuItemRepository();
            List<MenuItem> dbItems = repo.findAvailableItems();
            for (MenuItem item : dbItems) {
                addItem(item, item.getImagePath(), item.getCategory());
            }
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Failed to reload menu items from database", ex);
        }
    }
}
