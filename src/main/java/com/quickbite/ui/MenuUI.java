package com.quickbite.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.quickbite.config.AppConfig;
import com.quickbite.model.DiningTable;
import com.quickbite.model.MenuItem;
import com.quickbite.repository.CategoryRepository;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.service.MenuCatalog;

/** Mobile food menu screen with search, data-driven category chips, customization, and floating cart bar. */
class MenuUI extends JPanel {

    private static final String ALL_CATEGORY = "All";

    private final MobileApp app;

    private String selectedCategory = ALL_CATEGORY;
    private String searchQuery = "";
    private String categoryLoadError = null;

    private final JButton orderTypeBadge = createOrderTypeBadge();

    private JButton createOrderTypeBadge() {
        JButton badge = Design.createPillButton(AppConfig.ORDER_TYPE_DINE_IN);
        badge.setIcon(Design.createChevronDownIcon(Design.NAVY));
        badge.setHorizontalTextPosition(SwingConstants.LEFT);
        badge.setIconTextGap(6);
        return badge;
    }
    private final JTextField searchField = createSearchField();
    private final JButton clearSearchBtn = new JButton("✕");
    private final JPanel categoryBarHolder = new JPanel(new BorderLayout());
    private JScrollPane chipScroll;
    private final JLabel customizeHintLabel = Design.createLeftLabel("", Font.ITALIC, 11, Design.MUTED);
    private final JPanel menuList = new JPanel();
    private final JPanel floatingCartBar = new JPanel(new BorderLayout(10, 0));
    private final JLabel cartSummaryLabel = Design.createLeftLabel(
            "0 items • " + AppConfig.CURRENCY_CODE + " 0.00", Font.BOLD, 14, Color.WHITE);

    private JTextField createSearchField() {
        JTextField field = Design.createTextField("Search dishes, drinks...");
        field.setBorder(new EmptyBorder(10, 38, 10, 34));
        return field;
    }

    MenuUI(MobileApp app) {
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

        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel title = Design.createLeftLabel("Our Menu", Font.BOLD, 24, Design.NAVY);
        orderTypeBadge.addActionListener(e -> {
            String next = AppConfig.ORDER_TYPE_DINE_IN.equals(app.getOrderType())
                    ? AppConfig.ORDER_TYPE_TAKE_OUT
                    : AppConfig.ORDER_TYPE_DINE_IN;
            app.setOrderType(next);
            if (AppConfig.ORDER_TYPE_DINE_IN.equals(next)) {
                app.promptTableSelectionIfNeeded();
            }
            updateOrderTypeBadge();
        });

        headerRow.add(title, BorderLayout.WEST);
        headerRow.add(orderTypeBadge, BorderLayout.EAST);

        JPanel searchRow = new JPanel(new BorderLayout()) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                Graphics2D g2 = Design.smooth(g);
                Design.drawSearchIcon(g2, 18, getHeight() / 2, Design.MUTED);
                g2.dispose();
            }
        };
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchRow.add(searchField, BorderLayout.CENTER);

        Design.removeDefaultLook(clearSearchBtn);
        clearSearchBtn.setFont(Design.font(Font.BOLD, 12));
        clearSearchBtn.setForeground(Design.MUTED);
        clearSearchBtn.setVisible(false);
        clearSearchBtn.setBorder(new EmptyBorder(0, 8, 0, 12));
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            searchField.requestFocusInWindow();
        });
        searchRow.add(clearSearchBtn, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        categoryBarHolder.setOpaque(false);
        chipScroll = new JScrollPane(categoryBarHolder,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        chipScroll.setBorder(BorderFactory.createEmptyBorder());
        chipScroll.setOpaque(false);
        chipScroll.getViewport().setOpaque(false);
        chipScroll.setPreferredSize(new Dimension(0, 38));
        chipScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        customizeHintLabel.setBorder(new EmptyBorder(0, 2, 0, 2));
        rebuildCategoryChips();
        updateCustomizeHint();

        top.add(headerRow);
        top.add(Box.createVerticalStrut(10));
        top.add(searchRow);
        top.add(Box.createVerticalStrut(10));
        top.add(chipScroll);
        top.add(Box.createVerticalStrut(6));
        top.add(customizeHintLabel);
        return top;
    }

    private void rebuildCategoryChips() {
        List<String> categories = loadCategories();
        categoryBarHolder.removeAll();
        if (categories.isEmpty()) {
            selectedCategory = ALL_CATEGORY;
            chipScroll.setVisible(false);
        } else {
            if (!categories.contains(selectedCategory)) {
                selectedCategory = categories.get(0);
            }
            JPanel categoryBar = Design.createChipGroup(
                    categories,
                    selectedCategory,
                    cat -> {
                        selectedCategory = cat;
                        renderMenuItems();
                    });
            categoryBarHolder.add(categoryBar, BorderLayout.WEST);
            chipScroll.setVisible(true);
        }
        categoryBarHolder.revalidate();
        categoryBarHolder.repaint();
    }

    private void updateCustomizeHint() {
        List<com.quickbite.model.AddOn> addOns = app.getMenuCatalog().loadAddOns();
        String addOnExample = addOns.isEmpty() ? "add-ons" : addOns.get(0).getName();
        List<AppConfig.SizeOption> sizes = AppConfig.getSizeOptions();
        String sizeExample = sizes.size() > 1
                ? sizes.get(1).label()
                : (!sizes.isEmpty() ? sizes.get(0).label() : "size");
        customizeHintLabel.setText(
                "Tip: Tap any dish to customize (" + sizeExample + ", " + addOnExample + ", notes)");
        customizeHintLabel.setVisible(categoryLoadError == null && !app.getMenuCatalog().getItems().isEmpty());
    }

    private List<String> loadCategories() {
        if (!DatabaseConnection.isConfigured()) {
            categoryLoadError = DatabaseConnection.getConfigError();
            return List.of();
        }
        try {
            List<String> dbCategories = new CategoryRepository().findAll();
            categoryLoadError = null;
            if (dbCategories.isEmpty()) {
                return List.of();
            }
            List<String> all = new ArrayList<>();
            all.add(ALL_CATEGORY);
            all.addAll(dbCategories);
            return all;
        } catch (SQLException ex) {
            categoryLoadError = "Unable to load menu from database: " + ex.getMessage();
            return List.of();
        }
    }

    private JScrollPane buildMenuScroll() {
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(menuList);
        Design.styleScrollPane(scroll);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel buildFloatingCartBar() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Design.PAINT_CARD_SHADOW);
                g2.fillRoundRect(2, 3, w - 4, h - 3, 20, 20);
                g2.setColor(Design.NAVY);
                g2.fillRoundRect(0, 0, w, h - 2, 20, 20);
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
        clearSearchBtn.setVisible(!searchQuery.isEmpty());
        renderMenuItems();
    }

    private void renderMenuItems() {
        menuList.removeAll();
        if (categoryLoadError != null) {
            String safeErr = categoryLoadError
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
            JPanel errCard = Design.createRoundedCard(new BorderLayout(0, 6), 16);
            errCard.setBorder(new EmptyBorder(16, 16, 18, 16));
            errCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
            errCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            errCard.add(Design.createLeftLabel("Menu Unavailable", Font.BOLD, 15, Design.DANGER),
                    BorderLayout.NORTH);
            errCard.add(Design.createLeftLabel("<html><body style='width:300px'>" + safeErr + "</body></html>",
                    Font.PLAIN, 12, Design.MUTED), BorderLayout.CENTER);
            menuList.add(Box.createVerticalStrut(10));
            menuList.add(errCard);
            menuList.revalidate();
            menuList.repaint();
            return;
        }

        MenuCatalog catalog = app.getMenuCatalog();
        List<MenuItem> filtered = catalog.filter(selectedCategory, searchQuery);

        if (ALL_CATEGORY.equalsIgnoreCase(selectedCategory) && searchQuery.isEmpty()) {
            List<MenuItem> bestSellers = catalog.getBestSellers(3);
            if (!bestSellers.isEmpty()) {
                JLabel bestTitle = Design.createLeftLabel("Best-Selling Items", Font.BOLD, 16, Design.NAVY);
                bestTitle.setBorder(new EmptyBorder(4, 2, 6, 2));
                bestTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                menuList.add(bestTitle);

                for (MenuItem item : bestSellers) {
                    menuList.add(buildMenuItemCard(item, catalog, true));
                    menuList.add(Box.createVerticalStrut(10));
                }

                JLabel allTitle = Design.createLeftLabel("All Menu Items", Font.BOLD, 16, Design.NAVY);
                allTitle.setBorder(new EmptyBorder(8, 2, 6, 2));
                allTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                menuList.add(allTitle);
            }
        }

        for (MenuItem item : filtered) {
            menuList.add(buildMenuItemCard(item, catalog, false));
            menuList.add(Box.createVerticalStrut(10));
        }

        if (filtered.isEmpty()) {
            String msg;
            if (!searchQuery.isEmpty()) {
                msg = "No dishes match \"" + searchQuery + "\"";
            } else if (catalog.getItems().isEmpty()) {
                msg = "No menu items available.";
            } else {
                msg = "No dishes in " + selectedCategory;
            }
            JLabel empty = Design.createLeftLabel(msg, Font.PLAIN, 14, Design.MUTED);
            empty.setBorder(new EmptyBorder(40, 4, 40, 4));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            menuList.add(empty);
        }

        menuList.revalidate();
        menuList.repaint();
    }

    private JPanel buildMenuItemCard(MenuItem item, MenuCatalog catalog, boolean popular) {
        JPanel card = Design.createInteractiveCard(new BorderLayout(10, 0), 18);
        card.setBorder(new EmptyBorder(10, 10, 14, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        String imageFile = catalog.getImageName(item.getItemId());
        String description = catalog.getDescription(item);

        JLabel thumb = Design.createFoodThumbnail(imageFile, 68);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JPanel nameRow = new JPanel();
        nameRow.setLayout(new BoxLayout(nameRow, BoxLayout.X_AXIS));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameRow.add(Design.createLeftLabel(item.getName(), Font.BOLD, 14, Design.NAVY));
        if (popular) {
            nameRow.add(Box.createHorizontalStrut(6));
            nameRow.add(Design.createBadge("Popular", Design.ORANGE_SOFT, Design.ORANGE));
        }

        JLabel desc = Design.createLeftLabel(description, Font.PLAIN, 11, Design.MUTED);
        desc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        JPanel priceRow = new JPanel();
        priceRow.setLayout(new BoxLayout(priceRow, BoxLayout.X_AXIS));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        priceRow.add(Design.createLeftLabel(Design.formatPrice(item.getPrice()),
                Font.BOLD, 13, Design.ORANGE));
        if (item.isAvailable()) {
            priceRow.add(Box.createHorizontalStrut(8));
            priceRow.add(Design.createLeftLabel("• Tap to customize", Font.PLAIN, 10, Design.MUTED));
        }

        details.add(nameRow);
        details.add(Box.createVerticalStrut(2));
        details.add(desc);
        details.add(Box.createVerticalGlue());
        details.add(priceRow);

        if (item.isAvailable()) {
            MouseAdapter customizeListener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    openCustomizeDialog(item, description, imageFile);
                }
            };
            thumb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            details.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            thumb.addMouseListener(customizeListener);
            details.addMouseListener(customizeListener);
        }

        JPanel actionPanel = buildItemAction(item);

        card.add(thumb, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }

    private void openCustomizeDialog(MenuItem item, String description, String imageFile) {
        CustomizeItemDialog dialog = new CustomizeItemDialog(app, app.getMenuCatalog(), item, description, imageFile);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            app.addCustomizedItem(
                    item,
                    dialog.getQuantity(),
                    dialog.getSelectedSize(),
                    dialog.getSelectedAddOns(),
                    dialog.getRemarks());
            refresh();
        }
    }

    private JPanel buildItemAction(MenuItem item) {
        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);

        if (!item.isAvailable()) {
            container.add(Design.createBadge("Unavailable", Design.DANGER_SOFT, Design.DANGER));
            return container;
        }

        int qty = app.getQuantity(item);
        if (qty == 0) {
            JButton addBtn = Design.createPrimaryButton("+ Add", Design.ORANGE, Design.ORANGE_HOVER);
            addBtn.setPreferredSize(new Dimension(70, 32));
            addBtn.setBorder(new EmptyBorder(0, 8, 0, 8));
            addBtn.setFont(Design.font(Font.BOLD, 12));
            addBtn.addActionListener(e -> {
                app.incrementItem(item);
                refresh();
            });
            container.add(addBtn);
        } else {
            container.add(Design.createQuantityStepper(
                    qty,
                    () -> {
                        app.decrementItem(item);
                        refresh();
                    },
                    () -> {
                        app.incrementItem(item);
                        refresh();
                    }));
        }
        return container;
    }

    private void updateOrderTypeBadge() {
        DiningTable table = app.getSelectedTable();
        if (AppConfig.ORDER_TYPE_DINE_IN.equals(app.getOrderType()) && table != null) {
            orderTypeBadge.setText(app.getOrderType() + " • T" + table.getTableNo());
        } else {
            orderTypeBadge.setText(app.getOrderType());
        }
    }

    public void refresh() {
        app.reloadMenuCatalog();
        rebuildCategoryChips();
        updateCustomizeHint();
        updateOrderTypeBadge();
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
}
