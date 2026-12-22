package com.quickbite.config;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.quickbite.repository.DatabaseConnection;

/**
 * Centralized application configuration, externalized property readers, and localization strings.
 */
public final class AppConfig {

    private AppConfig() {
    }

    // Window & Brand
    public static final String APP_NAME = "QuickBite";
    public static final String APP_TAGLINE = "Fresh Filipino favorites, fast.";
    public static final String CURRENCY_CODE = "PHP";
    public static final int WINDOW_WIDTH = 500;
    public static final int WINDOW_HEIGHT = 860;
    public static final int WINDOW_MIN_WIDTH = 440;
    public static final int WINDOW_MIN_HEIGHT = 720;
    public static final int WINDOW_MAX_WIDTH = 600;
    public static final int WINDOW_MAX_HEIGHT = 980;
    public static final String FONT_FAMILY = "SansSerif";
    public static final String IMAGE_DIRECTORY = "images";

    // Order type identifiers (matching database constraint values)
    public static final String ORDER_TYPE_DINE_IN = "Dine In";
    public static final String ORDER_TYPE_TAKE_OUT = "Take Out";

    public record OrderTypeOption(String type, String title, String subtitle, boolean primaryAccent) {
    }

    public record SizeOption(String label, double extraPrice) {
    }

    public static List<SizeOption> getSizeOptions() {
        String raw = DatabaseConnection.getProperty("app.size_options");
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<SizeOption> options = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(":", 2);
            String label = parts[0].trim();
            if (label.isEmpty()) {
                continue;
            }
            double extra = 0.0;
            if (parts.length > 1) {
                try {
                    extra = Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException ignored) {
                }
            }
            options.add(new SizeOption(label, extra));
        }
        return List.copyOf(options);
    }

    public static SizeOption getDefaultSizeOption() {
        List<SizeOption> options = getSizeOptions();
        return options.isEmpty() ? null : options.get(0);
    }

    public static String getDefaultSizeLabel() {
        SizeOption def = getDefaultSizeOption();
        return def != null ? def.label() : "";
    }

    public static List<String> getEWalletProviders() {
        return parseCsv("app.ewallet_providers");
    }

    public static List<String> getSupportedLanguages() {
        return parseCsv("app.supported_languages");
    }

    public static String getDefaultLanguage() {
        List<String> languages = getSupportedLanguages();
        return languages.isEmpty() ? "" : languages.get(0);
    }

    public static List<OrderTypeOption> getOrderTypeOptions() {
        String raw = DatabaseConnection.getProperty("app.order_type_options");
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<OrderTypeOption> options = new ArrayList<>();
        for (String entry : raw.split(";")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|", 4);
            if (parts.length == 4) {
                options.add(new OrderTypeOption(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Boolean.parseBoolean(parts[3].trim())));
            }
        }
        return List.copyOf(options);
    }

    public static int getInitialOrderNo() {
        return parseInt("app.initial_order_no", 1);
    }

    public static int getAvgPrepMinutesPerItem() {
        return parseInt("app.avg_prep_minutes_per_item", 0);
    }

    public static int getMinPrepMinutes() {
        return parseInt("app.min_prep_minutes", 0);
    }

    public static int getMaxPartySize() {
        return Math.max(1, parseInt("app.max_party_size", 1));
    }

    public static String getGuestName() {
        String val = DatabaseConnection.getProperty("app.guest_name");
        return val != null ? val : "";
    }

    public static String getGuestEmail() {
        String val = DatabaseConnection.getProperty("app.guest_email");
        return val != null ? val : "";
    }

    public static String getBannerImage() {
        String val = DatabaseConnection.getProperty("app.banner_image");
        return (val != null && !val.isBlank()) ? val : null;
    }

    private static List<String> parseCsv(String key) {
        String raw = DatabaseConnection.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return List.copyOf(values);
    }

    private static int parseInt(String key, int fallbackWhenUnset) {
        String raw = DatabaseConnection.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return fallbackWhenUnset;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallbackWhenUnset;
        }
    }

    // Simple localization table for Home screen & shared labels
    private static final Map<String, Map<String, String>> STRINGS = Map.of(
            "English", Map.of(
                    "greeting", "Hello, %s!",
                    "how_order", "How would you like your order?",
                    "start_order", "Start your order",
                    "banner_eyebrow", "QUICKBITE EXPRESS",
                    "banner_title", "Skip the line & order ahead",
                    "banner_sub", "Freshly cooked Filipino classics",
                    "help", "Help",
                    "help_msg", "Choose Dine In or Take Out to browse the menu, customize your order, and pay."),
            "Filipino", Map.of(
                    "greeting", "Kumusta, %s!",
                    "how_order", "Paano mo gusto ang iyong order?",
                    "start_order", "Simulan ang order",
                    "banner_eyebrow", "QUICKBITE EXPRESS",
                    "banner_title", "Iwasan ang pila at mag-order na",
                    "banner_sub", "Bagong lutong pagkaing Pilipino",
                    "help", "Tulong",
                    "help_msg", "Piliin ang Dine In o Take Out para makapili ng pagkain, add-ons, at magbayad."),
            "Español", Map.of(
                    "greeting", "¡Hola, %s!",
                    "how_order", "¿Cómo deseas tu pedido?",
                    "start_order", "Comienza tu pedido",
                    "banner_eyebrow", "QUICKBITE EXPRESS",
                    "banner_title", "Evita la fila y ordena antes",
                    "banner_sub", "Clásicos filipinos recién hechos",
                    "help", "Ayuda",
                    "help_msg", "Elige Dine In o Take Out para ver el menú, personalizar tu pedido y pagar."));

    public static String text(String language, String key) {
        Map<String, String> defaultMap = STRINGS.get("English");
        Map<String, String> langMap = (language == null || language.isBlank())
                ? defaultMap
                : STRINGS.getOrDefault(language, defaultMap);
        return langMap.getOrDefault(key, defaultMap.getOrDefault(key, key));
    }

    /** Computes a screen-relative window size clamped to a minimum dimension. */
    public static Dimension responsiveSize(double widthRatio, double heightRatio, int minW, int minH) {
        try {
            Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int w = Math.max(minW, (int) Math.round(bounds.width * widthRatio));
            int h = Math.max(minH, (int) Math.round(bounds.height * heightRatio));
            return new Dimension(Math.min(w, bounds.width), Math.min(h, bounds.height));
        } catch (Exception ignored) {
            return new Dimension(minW, minH);
        }
    }

    /** Computes a mobile-proportioned window size adapted to the current screen. */
    public static Dimension responsiveMobileSize() {
        try {
            Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int h = Math.max(WINDOW_MIN_HEIGHT, Math.min(WINDOW_MAX_HEIGHT, (int) Math.round(bounds.height * 0.90)));
            int w = Math.max(WINDOW_MIN_WIDTH, Math.min(WINDOW_MAX_WIDTH, (int) Math.round(h * 0.56)));
            return new Dimension(Math.min(w, bounds.width), Math.min(h, bounds.height));
        } catch (Exception ignored) {
            return new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT);
        }
    }

    // Staff / Admin Dashboard Configuration
    public static final int STAFF_MIN_WIDTH = 900;
    public static final int STAFF_MIN_HEIGHT = 640;
    public static final String STAFF_TITLE = APP_NAME + " — Staff Dashboard";
    public static final String[] ORDERS_COLUMNS = { "Order #", "User ID", "Type", "Table", "Status" };
    public static final String[] MENU_COLUMNS = { "ID", "Name", "Category", "Price (" + CURRENCY_CODE + ")", "Available", "Image Path" };
    public static final String[] DAILY_SALES_COLUMNS = { "Date", "Transactions", "Total Sales (" + CURRENCY_CODE + ")" };
    public static final String[] BEST_SELLERS_COLUMNS = { "Item Name", "Units Sold" };

    private static final Map<String, String> STAFF_STRINGS = Map.ofEntries(
            Map.entry("tab_orders", "Incoming Orders"),
            Map.entry("tab_menu", "Menu Management"),
            Map.entry("tab_sales", "Sales Reports & Analytics"),
            Map.entry("refresh_all", "Refresh All"),
            Map.entry("close", "Close"),
            Map.entry("update_status", "Update Status"),
            Map.entry("new_status", "New Status:"),
            Map.entry("orders_hint", "Select an order row above to update its status."),
            Map.entry("filter_menu", "Filter by item name or category..."),
            Map.entry("add_item", "+ Add Item"),
            Map.entry("edit_item", "Edit Selected"),
            Map.entry("delete_item", "Delete Selected"),
            Map.entry("kpi_orders", "Total Orders"),
            Map.entry("kpi_revenue", "Total Revenue"),
            Map.entry("kpi_avg_order", "Average Order Value"),
            Map.entry("chart_daily", "Daily Revenue Trend"),
            Map.entry("chart_best", "Top Best Sellers"),
            Map.entry("table_daily", "Daily Sales Breakdown"),
            Map.entry("table_best", "Best Sellers Breakdown"));

    public static String staffText(String key) {
        return STAFF_STRINGS.getOrDefault(key, key);
    }
}
