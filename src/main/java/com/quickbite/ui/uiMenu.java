package com.quickbite.ui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.quickbite.model.MenuItem;
import com.quickbite.service.MenuCatalog;

/** Mobile food menu screen with search, category chips, food images, and floating cart bar. */
class uiMenu extends JPanel {

    private final MobileApp app;
    private final MenuCatalog catalog = createCatalog();
    private final Map<Integer, String> imageMap = createImageMap();
    private final Map<Integer, String> descMap = createDescMap();

    private String selectedCategory = "All";
    private String searchQuery = "";

    private final JButton orderTypeBadge = Design.createPillButton("Dine In ▾");
    private final JTextField searchField = Design.createTextField("Search dishes, drinks...");
    private final JPanel categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel menuList = new JPanel();
    private final JPanel floatingCartBar = new JPanel(new BorderLayout(10, 0));
    private final JLabel cartSummaryLabel = Design.createLeftLabel("0 items • PHP 0.00", Font.BOLD, 14, Color.WHITE);

    uiMenu(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 10));
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(14, 16, 10, 16));

        add(buildTopSection(), BorderLayout.NORTH);
        add(buildMenuScroll(), BorderLayout.CENTER);
        add(buildFloatingCartBar(), BorderLayout.SOUTH);

        renderMenuItems();
    }

    private JPanel buildTopSection() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        // Header row
        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel title = Design.createLeftLabel("Our Menu", Font.BOLD, 24, Design.NAVY);
        orderTypeBadge.addActionListener(e -> {
            String next = "Dine In".equals(app.getOrderType()) ? "Take Out" : "Dine In";
            app.setOrderType(next);
            orderTypeBadge.setText(next + " ▾");
        });

        headerRow.add(title, BorderLayout.WEST);
        headerRow.add(orderTypeBadge, BorderLayout.EAST);

        // Search input
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        // Category chips
        categoryBar.setOpaque(false);
        String[] categories = { "All", "Meals", "Snacks", "Drinks", "Desserts" };
        for (String cat : categories) {
            JButton chip = Design.createChipButton(cat, cat.equals(selectedCategory));
            chip.addActionListener(e -> {
                selectedCategory = cat;
                for (Component c : categoryBar.getComponents()) {
                    if (c instanceof JButton b) {
                        Design.setChipActive(b, b.getText().equals(selectedCategory));
                    }
                }
                renderMenuItems();
            });
            categoryBar.add(chip);
        }

        JScrollPane chipScroll = new JScrollPane(categoryBar,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        chipScroll.setBorder(BorderFactory.createEmptyBorder());
        chipScroll.setOpaque(false);
        chipScroll.getViewport().setOpaque(false);
        chipScroll.setPreferredSize(new Dimension(0, 38));
        chipScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        top.add(headerRow);
        top.add(Box.createVerticalStrut(10));
        top.add(searchField);
        top.add(Box.createVerticalStrut(10));
        top.add(chipScroll);
        return top;
    }

    private JScrollPane buildMenuScroll() {
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(menuList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel buildFloatingCartBar() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(Design.NAVY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(10, 16, 10, 12));

        JButton viewCart = Design.createPrimaryButton("View Cart →", Design.ORANGE, Design.ORANGE_HOVER);
        viewCart.setPreferredSize(new Dimension(122, 36));
        viewCart.setFont(Design.font(Font.BOLD, 13));
        viewCart.addActionListener(e -> app.navigateTo(MobileApp.SCREEN_CART));

        wrapper.add(cartSummaryLabel, BorderLayout.WEST);
        wrapper.add(viewCart, BorderLayout.EAST);

        floatingCartBar.setOpaque(false);
        floatingCartBar.add(wrapper, BorderLayout.CENTER);
        floatingCartBar.setVisible(false);
        return floatingCartBar;
    }

    private void onSearchChanged() {
        searchQuery = searchField.getText().trim().toLowerCase();
        renderMenuItems();
    }

    private void renderMenuItems() {
        menuList.removeAll();
        int shown = 0;

        for (MenuItem item : catalog.getItems()) {
            boolean matchesCat = "All".equals(selectedCategory)
                    || item.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesQuery = searchQuery.isEmpty()
                    || item.getName().toLowerCase().contains(searchQuery)
                    || item.getCategory().toLowerCase().contains(searchQuery);
            if (!matchesCat || !matchesQuery) {
                continue;
            }
            menuList.add(buildMenuItemCard(item));
            menuList.add(Box.createVerticalStrut(10));
            shown++;
        }

        if (shown == 0) {
            JLabel empty = Design.createLabel("No dishes match \"" + searchQuery + "\"",
                    Font.PLAIN, 14, Design.MUTED);
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            menuList.add(empty);
        }

        menuList.revalidate();
        menuList.repaint();
    }

    private JPanel buildMenuItemCard(MenuItem item) {
        JPanel card = Design.createRoundedCard(new BorderLayout(12, 0), 18);
        card.setBorder(new EmptyBorder(10, 10, 14, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        JLabel thumb = Design.createFoodThumbnail(imageMap.get(item.getItemId()), 74);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JLabel name = Design.createLeftLabel(item.getName(), Font.BOLD, 15, Design.NAVY);
        JLabel desc = Design.createLeftLabel(
                descMap.getOrDefault(item.getItemId(), item.getCategory()),
                Font.PLAIN, 11, Design.MUTED);
        JLabel price = Design.createLeftLabel(Design.formatPrice(item.getPrice()), Font.BOLD, 14, Design.ORANGE);

        details.add(name);
        details.add(Box.createVerticalStrut(2));
        details.add(desc);
        details.add(Box.createVerticalGlue());
        details.add(price);

        JPanel actionPanel = buildStepper(item);

        card.add(thumb, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }

    private JPanel buildStepper(MenuItem item) {
        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);

        int qty = app.getQuantity(item);
        if (qty == 0) {
            JButton addBtn = Design.createPrimaryButton("+ Add", Design.ORANGE, Design.ORANGE_HOVER);
            addBtn.setPreferredSize(new Dimension(74, 34));
            addBtn.setFont(Design.font(Font.BOLD, 12));
            addBtn.addActionListener(e -> {
                app.incrementItem(item);
                refresh();
            });
            container.add(addBtn);
        } else {
            JPanel stepper = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            stepper.setOpaque(false);

            JButton minus = Design.createPillButton("-");
            minus.setBorder(new EmptyBorder(4, 10, 4, 10));
            minus.addActionListener(e -> {
                app.decrementItem(item);
                refresh();
            });

            JLabel qtyLabel = Design.createLabel(String.valueOf(qty), Font.BOLD, 14, Design.NAVY);
            qtyLabel.setPreferredSize(new Dimension(20, 28));

            JButton plus = Design.createPillButton("+");
            plus.setBorder(new EmptyBorder(4, 10, 4, 10));
            plus.addActionListener(e -> {
                app.incrementItem(item);
                refresh();
            });

            stepper.add(minus);
            stepper.add(qtyLabel);
            stepper.add(plus);
            container.add(stepper);
        }
        return container;
    }

    public void refresh() {
        orderTypeBadge.setText(app.getOrderType() + " ▾");
        int count = app.getTotalItemCount();
        if (count > 0) {
            cartSummaryLabel.setText(count + (count == 1 ? " item • " : " items • ")
                    + Design.formatPrice(app.getCartTotal()));
            floatingCartBar.setVisible(true);
        } else {
            floatingCartBar.setVisible(false);
        }
        renderMenuItems();
    }

    private static MenuCatalog createCatalog() {
        MenuCatalog c = new MenuCatalog();
        c.addItem(createItem(1, "Chicken Adobo", "Meals", 149.00));
        c.addItem(createItem(2, "Chicken Inasal", "Meals", 159.00));
        c.addItem(createItem(3, "Sisig with Egg", "Meals", 165.00));
        c.addItem(createItem(4, "Beef Kaldereta", "Meals", 179.00));
        c.addItem(createItem(5, "Lumpiang Shanghai", "Snacks", 75.00));
        c.addItem(createItem(6, "Kwek-Kwek (6 pcs)", "Snacks", 55.00));
        c.addItem(createItem(7, "Beef Empanada", "Snacks", 65.00));
        c.addItem(createItem(8, "Calamansi Juice", "Drinks", 45.00));
        c.addItem(createItem(9, "Sago't Gulaman", "Drinks", 49.00));
        c.addItem(createItem(10, "Iced Tea", "Drinks", 39.00));
        c.addItem(createItem(11, "Leche Flan", "Desserts", 69.00));
        c.addItem(createItem(12, "Ube Halaya", "Desserts", 79.00));
        return c;
    }

    private static Map<Integer, String> createImageMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "chicken adobo.jpg");
        map.put(2, "chicken inasal.jpg");
        map.put(3, "sisegg.jpg");
        map.put(4, "kaldereta.jpg");
        map.put(5, "lumpia.jpg");
        map.put(6, "kwekwek.jpg");
        map.put(7, "empanada.jpg");
        map.put(8, "calamansi.jpg");
        map.put(9, "gulaman.jpg");
        map.put(10, "tea.jpg");
        map.put(11, "leche.jpg");
        map.put(12, "ube.jpg");
        return map;
    }

    private static Map<Integer, String> createDescMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "Savory braised chicken with garlic rice");
        map.put(2, "Grilled annatto chicken with java rice");
        map.put(3, "Crispy pork sisig topped with egg");
        map.put(4, "Rich tomato beef stew with veggies");
        map.put(5, "Crispy golden pork spring rolls");
        map.put(6, "Orange-battered quail eggs with dip");
        map.put(7, "Flaky pastry filled with spiced beef");
        map.put(8, "Refreshing freshly squeezed citrus");
        map.put(9, "Sweet brown sugar drink with pearls");
        map.put(10, "Chilled house-brewed iced tea");
        map.put(11, "Creamy caramel custard dessert");
        map.put(12, "Velvety purple yam delicacy");
        return map;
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
}
