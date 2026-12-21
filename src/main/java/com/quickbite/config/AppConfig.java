package com.quickbite.config;

import java.util.List;
import java.util.Map;

import com.quickbite.model.AddOn;
import com.quickbite.model.DiningTable;

/**
 * Centralized application configuration, shared constants, options, and localization strings.
 */
public final class AppConfig {

    private AppConfig() {
    }

    // Window & Brand
    public static final String APP_NAME = "QuickBite";
    public static final String APP_TAGLINE = "Fresh Filipino favorites, fast.";
    public static final String CURRENCY_CODE = "PHP";
    public static final int WINDOW_WIDTH = 420;
    public static final int WINDOW_HEIGHT = 820;
    public static final int WINDOW_MIN_WIDTH = 380;
    public static final int WINDOW_MIN_HEIGHT = 700;
    public static final int WINDOW_MAX_WIDTH = 480;
    public static final int WINDOW_MAX_HEIGHT = 960;
    public static final String FONT_FAMILY = "SansSerif";
    public static final String IMAGE_DIRECTORY = "images";

    // Order & Kitchen defaults
    public static final String ORDER_TYPE_DINE_IN = "Dine In";
    public static final String ORDER_TYPE_TAKE_OUT = "Take Out";
    public static final int INITIAL_ORDER_NO = 101;
    public static final int AVG_PREP_MINUTES_PER_ITEM = 5;

    // Default Guest & Demo Account
    public static final String GUEST_NAME = "Guest";
    public static final String GUEST_EMAIL = "guest@quickbite.app";
    public static final String DEMO_USERNAME = "demo";
    public static final String DEMO_PASSWORD = "1234";
    public static final String DEMO_FULL_NAME = "Cedji";
    public static final String DEMO_EMAIL = "demo@quickbite.app";

    // Categories & Options
    public static final List<String> MENU_CATEGORIES = List.of(
            "All", "Meals", "Snacks", "Drinks", "Desserts");

    public static final List<String> EWALLET_PROVIDERS = List.of(
            "GCash", "Maya", "GrabPay");

    public static final List<String> SUPPORTED_LANGUAGES = List.of(
            "English", "Filipino", "Español");

    public record OrderTypeOption(String type, String title, String subtitle, boolean primaryAccent) {
    }

    public static final List<OrderTypeOption> ORDER_TYPE_OPTIONS = List.of(
            new OrderTypeOption(ORDER_TYPE_DINE_IN, "Dine In", "Enjoy your meal at a table", false),
            new OrderTypeOption(ORDER_TYPE_TAKE_OUT, "Take Out", "Packed fresh to go", true));

    public record SizeOption(String label, double extraPrice) {
    }

    public static final List<SizeOption> SIZE_OPTIONS = List.of(
            new SizeOption("Regular", 0.0),
            new SizeOption("Large", 25.0));

    public static final List<AddOn> DEFAULT_ADD_ONS = List.of(
            new AddOn("Extra rice", 15.00),
            new AddOn("Extra sauce", 10.00),
            new AddOn("Egg", 20.00));

    public static List<DiningTable> createDefaultTables() {
        DiningTable t4 = new DiningTable(4, 4);
        t4.occupy();
        return List.of(
                new DiningTable(1, 2),
                new DiningTable(2, 2),
                new DiningTable(3, 4),
                t4,
                new DiningTable(5, 6),
                new DiningTable(6, 8));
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
        Map<String, String> langMap = STRINGS.getOrDefault(language, STRINGS.get("English"));
        return langMap.getOrDefault(key, STRINGS.get("English").getOrDefault(key, key));
    }
}
