package com.quickbite.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.quickbite.config.AppConfig;
import com.quickbite.model.DiningTable;
import com.quickbite.model.MenuItem;
import com.quickbite.service.MenuCatalog;

/** Mobile food menu screen with search, data-driven category chips, customization, and floating cart bar. */
class MenuUI extends JPanel {

    private final MobileApp app;

    private String selectedCategory = AppConfig.MENU_CATEGORIES.get(0);
    private String searchQuery = "";

    private final JButton orderTypeBadge = Design.createPillButton(AppConfig.ORDER_TYPE_DINE_IN + " ▾");
    private final JTextField searchField = Design.createTextField("Search dishes, drinks...");
    private final JPanel menuList = new JPanel();
    private final JPanel floatingCartBar = new JPanel(new BorderLayout(10, 0));
    private final JLabel cartSummaryLabel = Design.createLeftLabel("0 items • PHP 0.00", Font.BOLD, 14, Color.WHITE);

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

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        JPanel categoryBar = Design.createChipGroup(
                AppConfig.MENU_CATEGORIES,
                selectedCategory,
                cat -> {
                    selectedCategory = cat;
                    renderMenuItems();
                });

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
        MenuCatalog catalog = app.getMenuCatalog();
        List<MenuItem> filtered = catalog.filter(selectedCategory, searchQuery);

        if ("All".equalsIgnoreCase(selectedCategory) && searchQuery.isEmpty()) {
            List<MenuItem> bestSellers = catalog.getBestSellers(3);
            if (!bestSellers.isEmpty()) {
                JLabel bestTitle = Design.createLeftLabel("Best-Selling Items", Font.BOLD, 16, Design.NAVY);
                bestTitle.setBorder(new EmptyBorder(4, 2, 6, 2));
                bestTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                menuList.add(bestTitle);

                for (MenuItem item : bestSellers) {
                    menuList.add(buildMenuItemCard(item, catalog));
                    menuList.add(Box.createVerticalStrut(10));
                }

                JLabel allTitle = Design.createLeftLabel("All Menu Items", Font.BOLD, 16, Design.NAVY);
                allTitle.setBorder(new EmptyBorder(8, 2, 6, 2));
                allTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                menuList.add(allTitle);
            }
        }

        for (MenuItem item : filtered) {
            menuList.add(buildMenuItemCard(item, catalog));
            menuList.add(Box.createVerticalStrut(10));
        }

        if (filtered.isEmpty()) {
            String msg = searchQuery.isEmpty()
                    ? "No dishes in " + selectedCategory
                    : "No dishes match \"" + searchQuery + "\"";
            JLabel empty = Design.createLabel(msg, Font.PLAIN, 14, Design.MUTED);
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            menuList.add(empty);
        }

        menuList.revalidate();
        menuList.repaint();
    }

    private JPanel buildMenuItemCard(MenuItem item, MenuCatalog catalog) {
        JPanel card = Design.createRoundedCard(new BorderLayout(12, 0), 18);
        card.setBorder(new EmptyBorder(10, 10, 14, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        String imageFile = catalog.getImageName(item.getItemId());
        String description = catalog.getDescription(item);

        JLabel thumb = Design.createFoodThumbnail(imageFile, 74);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JLabel name = Design.createLeftLabel(item.getName(), Font.BOLD, 15, Design.NAVY);
        JLabel desc = Design.createLeftLabel(description, Font.PLAIN, 11, Design.MUTED);
        JLabel price = Design.createLeftLabel(Design.formatPrice(item.getPrice()) + " • Tap to customize",
                Font.BOLD, 13, Design.ORANGE);

        details.add(name);
        details.add(Box.createVerticalStrut(2));
        details.add(desc);
        details.add(Box.createVerticalGlue());
        details.add(price);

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

        JPanel actionPanel = buildItemAction(item);

        card.add(thumb, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }

    private void openCustomizeDialog(MenuItem item, String description, String imageFile) {
        CustomizeItemDialog dialog = new CustomizeItemDialog(app, item, description, imageFile);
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
            orderTypeBadge.setText(app.getOrderType() + " • T" + table.getTableNo() + " ▾");
        } else {
            orderTypeBadge.setText(app.getOrderType() + " ▾");
        }
    }

    public void refresh() {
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
