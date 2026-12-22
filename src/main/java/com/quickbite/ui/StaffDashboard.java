package com.quickbite.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import com.quickbite.config.AppConfig;
import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.Staff;
import com.quickbite.model.enums.OrderStatus;
import com.quickbite.model.enums.TableStatus;
import com.quickbite.report.SalesReport;
import com.quickbite.repository.CategoryRepository;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.DiningTableRepository;
import com.quickbite.repository.MenuItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.StaffRepository;

/**
 * Staff-only management dashboard styled with QuickBite's Design palette.
 * Provides Incoming Orders, Menu Management (CRUD), and Sales Reports with charts.
 */
public class StaffDashboard extends JFrame {

    private static final String CARD_ORDERS = "orders";
    private static final String CARD_MENU = "menu";
    private static final String CARD_SALES = "sales";

    private final Staff loggedInStaff;
    private final OrderRepository orderRepository = new OrderRepository();
    private final DiningTableRepository diningTableRepository = new DiningTableRepository();
    private final MenuItemRepository menuItemRepository = new MenuItemRepository();
    private final CategoryRepository categoryRepository = new CategoryRepository();
    private final SalesReport salesReport = new SalesReport();

    private CardLayout contentCards;
    private JPanel contentPanel;
    private JButton ordersTabBtn;
    private JButton menuTabBtn;
    private JButton salesTabBtn;

    private DefaultTableModel ordersModel;
    private JTable ordersTable;
    private JComboBox<OrderStatus> statusCombo;
    private final Map<OrderStatus, JLabel> statusCountLabels = new EnumMap<>(OrderStatus.class);

    private DefaultTableModel menuModel;
    private JTable menuTable;
    private TableRowSorter<DefaultTableModel> menuSorter;
    private JLabel menuCountLabel;

    private DefaultTableModel dailySalesModel;
    private DefaultTableModel bestSellersModel;
    private JLabel overallOrdersLabel;
    private JLabel overallRevenueLabel;
    private JLabel avgOrderLabel;
    private DailySalesChartPanel dailySalesChart;
    private BestSellersChartPanel bestSellersChart;

    public StaffDashboard(Staff staff) {
        this.loggedInStaff = staff;

        setTitle(AppConfig.STAFF_TITLE);
        setSize(AppConfig.responsiveSize(0.88, 0.88, AppConfig.STAFF_MIN_WIDTH, AppConfig.STAFF_MIN_HEIGHT));
        setMinimumSize(new Dimension(AppConfig.STAFF_MIN_WIDTH, AppConfig.STAFF_MIN_HEIGHT));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Design.BACKGROUND);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(buildHeader(), BorderLayout.NORTH);
        topSection.add(buildTabBar(), BorderLayout.SOUTH);

        root.add(topSection, BorderLayout.NORTH);
        root.add(buildContentCards(), BorderLayout.CENTER);
        setContentPane(root);

        refreshAll();
    }

    /** Prompts for active staff credentials via StaffRepository and opens the dashboard on success. */
    public static void showStaffLogin(Component parent) {
        if (!DatabaseConnection.isConfigured()) {
            JOptionPane.showMessageDialog(parent,
                    DatabaseConnection.getConfigError(),
                    "Database Not Configured",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField usernameField = Design.createTextField("Enter staff username");
        JPasswordField passwordField = Design.createPasswordField("Enter password");

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Design.SURFACE);
        form.setBorder(new EmptyBorder(8, 6, 8, 6));

        JLabel title = Design.createLeftLabel("Staff Portal Sign In", Font.BOLD, 16, Design.NAVY);
        JLabel subtitle = Design.createLeftLabel("Sign in with your staff or admin account.", Font.PLAIN, 12, Design.MUTED);
        form.add(title);
        form.add(Box.createVerticalStrut(2));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(12));

        JLabel userLbl = Design.createLeftLabel("Username", Font.BOLD, 12, Design.NAVY);
        form.add(userLbl);
        form.add(Box.createVerticalStrut(4));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(10));

        JLabel passLbl = Design.createLeftLabel("Password", Font.BOLD, 12, Design.NAVY);
        form.add(passLbl);
        form.add(Box.createVerticalStrut(4));
        form.add(passwordField);

        int choice = JOptionPane.showConfirmDialog(parent, form, "Staff Login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Enter both username and password.",
                    "Missing Credentials", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            StaffRepository staffRepo = new StaffRepository();
            Staff staff = staffRepo.authenticate(username, password);
            if (staff == null) {
                JOptionPane.showMessageDialog(parent, "Invalid staff credentials or inactive account.",
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new StaffDashboard(staff).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, "Database error: " + ex.getMessage(),
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(Design.createLogo(42));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(Design.createLeftLabel("Staff Dashboard", Font.BOLD, 22, Design.NAVY));
        titleRow.add(Design.createBadge(loggedInStaff.getRole(), Design.ORANGE_SOFT, Design.ORANGE));

        titleGroup.add(titleRow);
        titleGroup.add(Design.createLeftLabel(
                "Signed in as " + loggedInStaff.getFullName(),
                Font.PLAIN, 12, Design.MUTED));
        left.add(titleGroup);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);

        JButton refreshBtn = Design.createPillButton(AppConfig.staffText("refresh_all"));
        refreshBtn.addActionListener(e -> refreshAll());
        JButton closeBtn = Design.createPillButton(AppConfig.staffText("close"));
        closeBtn.addActionListener(e -> dispose());

        right.add(refreshBtn);
        right.add(closeBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTabBar() {
        JPanel bar = Design.createRoundedCard(new FlowLayout(FlowLayout.LEFT, 8, 8), 16);
        bar.setBorder(new EmptyBorder(2, 6, 4, 6));

        ordersTabBtn = Design.createChipButton(AppConfig.staffText("tab_orders"), true);
        menuTabBtn = Design.createChipButton(AppConfig.staffText("tab_menu"), false);
        salesTabBtn = Design.createChipButton(AppConfig.staffText("tab_sales"), false);

        ordersTabBtn.addActionListener(e -> switchTab(CARD_ORDERS));
        menuTabBtn.addActionListener(e -> switchTab(CARD_MENU));
        salesTabBtn.addActionListener(e -> switchTab(CARD_SALES));

        bar.add(ordersTabBtn);
        if (canManageMenu()) {
            bar.add(menuTabBtn);
        }
        if (canViewSales()) {
            bar.add(salesTabBtn);
        }
        return bar;
    }

    private boolean canManageMenu() {
        return loggedInStaff != null && "ADMIN".equalsIgnoreCase(loggedInStaff.getRole());
    }

    private boolean canViewSales() {
        return loggedInStaff != null
                && ("ADMIN".equalsIgnoreCase(loggedInStaff.getRole())
                        || "CASHIER".equalsIgnoreCase(loggedInStaff.getRole()));
    }

    private void switchTab(String cardKey) {
        contentCards.show(contentPanel, cardKey);
        Design.setChipActive(ordersTabBtn, CARD_ORDERS.equals(cardKey));
        Design.setChipActive(menuTabBtn, CARD_MENU.equals(cardKey));
        Design.setChipActive(salesTabBtn, CARD_SALES.equals(cardKey));
    }

    private JPanel buildContentCards() {
        contentCards = new CardLayout();
        contentPanel = new JPanel(contentCards);
        contentPanel.setOpaque(false);

        contentPanel.add(buildOrdersTab(), CARD_ORDERS);
        contentPanel.add(buildMenuTab(), CARD_MENU);
        contentPanel.add(buildSalesTab(), CARD_SALES);
        return contentPanel;
    }

    // --- Tab 1: Incoming Orders ---

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel statusStrip = new JPanel(new GridLayout(1, OrderStatus.values().length, 12, 0));
        statusStrip.setOpaque(false);
        for (OrderStatus status : OrderStatus.values()) {
            Color accent = switch (status) {
                case PENDING -> Design.ORANGE;
                case PREPARING -> Design.NAVY;
                case READY -> Design.SUCCESS;
                case COMPLETED -> Design.MUTED;
            };
            Color softBg = switch (status) {
                case PENDING -> Design.ORANGE_SOFT;
                case PREPARING -> Design.NAVY_SOFT;
                case READY -> Design.SUCCESS_SOFT;
                case COMPLETED -> Design.SURFACE_ALT;
            };
            String label = status.name().substring(0, 1) + status.name().substring(1).toLowerCase();
            statusStrip.add(buildStatusKpiCard(status, label, accent, softBg));
        }

        ordersModel = new DefaultTableModel(AppConfig.ORDERS_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && ordersTable.getSelectedRow() >= 0) {
                Object val = ordersModel.getValueAt(ordersTable.getSelectedRow(), 4);
                if (val != null) {
                    try {
                        statusCombo.setSelectedItem(OrderStatus.valueOf(val.toString()));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        });

        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        Design.styleScrollPane(ordersScroll);
        ordersScroll.setBorder(BorderFactory.createEmptyBorder());
        ordersScroll.getViewport().setBackground(Design.SURFACE);

        JPanel tableCard = Design.createRoundedCard(new BorderLayout(), 16);
        tableCard.setBorder(new EmptyBorder(10, 10, 14, 10));
        tableCard.add(ordersScroll, BorderLayout.CENTER);

        statusCombo = new JComboBox<>(OrderStatus.values());
        statusCombo.setFont(Design.font(Font.BOLD, 12));
        statusCombo.setBackground(Design.SURFACE);
        statusCombo.setForeground(Design.NAVY);
        statusCombo.setPreferredSize(new Dimension(150, 36));

        JButton updateBtn = Design.createPrimaryButton(AppConfig.staffText("update_status"), Design.ORANGE, Design.ORANGE_HOVER);
        updateBtn.setFont(Design.font(Font.BOLD, 13));
        updateBtn.setPreferredSize(new Dimension(148, 36));
        updateBtn.addActionListener(e -> handleUpdateOrderStatus((OrderStatus) statusCombo.getSelectedItem()));

        JPanel controls = Design.createRoundedCard(new BorderLayout(), 14);
        controls.setBorder(new EmptyBorder(10, 14, 12, 14));
        controls.add(Design.createLeftLabel(AppConfig.staffText("orders_hint"), Font.PLAIN, 12, Design.MUTED),
                BorderLayout.WEST);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);
        rightControls.add(Design.createLeftLabel(AppConfig.staffText("new_status"), Font.BOLD, 12, Design.NAVY));
        rightControls.add(statusCombo);
        rightControls.add(updateBtn);
        controls.add(rightControls, BorderLayout.EAST);

        panel.add(statusStrip, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusKpiCard(OrderStatus status, String label, Color accent, Color softBg) {
        JPanel card = Design.createRoundedCard(new BorderLayout(0, 4), 14);
        card.setBorder(new EmptyBorder(10, 14, 12, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Design.createLeftLabel(label, Font.BOLD, 12, Design.MUTED), BorderLayout.WEST);
        top.add(Design.createBadge(status.name(), softBg, accent), BorderLayout.EAST);

        JLabel countLbl = Design.createLeftLabel("0", Font.BOLD, 22, Design.NAVY);
        statusCountLabels.put(status, countLbl);

        card.add(top, BorderLayout.NORTH);
        card.add(countLbl, BorderLayout.CENTER);
        return card;
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        Map<OrderStatus, Integer> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) {
            counts.put(s, 0);
        }

        try {
            List<Order> orders = orderRepository.findAll();
            for (Order order : orders) {
                String tableText = order.getTable() != null ? "Table " + order.getTable().getTableNo() : "—";
                OrderStatus status = order.getStatus();
                counts.merge(status, 1, Integer::sum);
                ordersModel.addRow(new Object[] {
                        order.getOrderNo(),
                        order.getUserId(),
                        order.getOrderType(),
                        tableText,
                        status.name()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load orders: " + ex.getMessage());
        }

        for (Map.Entry<OrderStatus, JLabel> entry : statusCountLabels.entrySet()) {
            entry.getValue().setText(String.valueOf(counts.getOrDefault(entry.getKey(), 0)));
        }
    }

    private void handleUpdateOrderStatus(OrderStatus newStatus) {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderNo = (int) ordersModel.getValueAt(row, 0);
        try {
            if (orderRepository.updateStatus(orderNo, newStatus)) {
                if (newStatus == OrderStatus.COMPLETED) {
                    Order order = orderRepository.findByOrderNo(orderNo);
                    if (order != null && order.getTable() != null) {
                        diningTableRepository.updateStatus(
                                order.getTable().getTableNo(), TableStatus.AVAILABLE, null);
                    }
                }
                loadOrders();
            } else {
                showError("Order #" + orderNo + " could not be updated.");
            }
        } catch (SQLException ex) {
            showError("Failed to update order status: " + ex.getMessage());
        }
    }

    // --- Tab 2: Menu Management ---

    private JPanel buildMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel topBar = Design.createRoundedCard(new BorderLayout(12, 0), 14);
        topBar.setBorder(new EmptyBorder(10, 14, 12, 14));

        String filterPlaceholder = AppConfig.staffText("filter_menu");
        JTextField searchField = Design.createTextField(filterPlaceholder);
        searchField.setPreferredSize(new Dimension(280, 36));
        menuCountLabel = Design.createLeftLabel("0 items", Font.BOLD, 12, Design.MUTED);

        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(menuCountLabel, BorderLayout.EAST);

        menuModel = new DefaultTableModel(AppConfig.MENU_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getColumnModel().getColumn(0).setMaxWidth(64);
        menuTable.getColumnModel().getColumn(3).setCellRenderer(new RightAlignedRenderer());
        menuTable.getColumnModel().getColumn(4).setCellRenderer(new AvailabilityCellRenderer());

        menuSorter = new TableRowSorter<>(menuModel);
        menuTable.setRowSorter(menuSorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String text = searchField.getText().trim();
                if (text.isEmpty() || AppConfig.staffText("filter_menu").equals(text)) {
                    menuSorter.setRowFilter(null);
                } else {
                    menuSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1, 2));
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JScrollPane menuScroll = new JScrollPane(menuTable);
        Design.styleScrollPane(menuScroll);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        menuScroll.getViewport().setBackground(Design.SURFACE);

        JPanel tableCard = Design.createRoundedCard(new BorderLayout(), 16);
        tableCard.setBorder(new EmptyBorder(10, 10, 14, 10));
        tableCard.add(menuScroll, BorderLayout.CENTER);

        JButton addBtn = Design.createPrimaryButton(AppConfig.staffText("add_item"), Design.ORANGE, Design.ORANGE_HOVER);
        addBtn.setFont(Design.font(Font.BOLD, 13));
        addBtn.setPreferredSize(new Dimension(126, 36));
        addBtn.addActionListener(e -> openMenuItemDialog(null));

        JButton editBtn = Design.createPillButton(AppConfig.staffText("edit_item"));
        editBtn.addActionListener(e -> handleEditMenuItem());

        JButton deleteBtn = Design.createPillButton(AppConfig.staffText("delete_item"));
        deleteBtn.setForeground(Design.DANGER);
        deleteBtn.addActionListener(e -> handleDeleteMenuItem());

        JPanel controls = Design.createRoundedCard(new FlowLayout(FlowLayout.RIGHT, 10, 0), 14);
        controls.setBorder(new EmptyBorder(10, 14, 12, 14));
        controls.add(deleteBtn);
        controls.add(editBtn);
        controls.add(addBtn);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void loadMenuItems() {
        menuModel.setRowCount(0);
        List<MenuItem> items = menuItemRepository.findAll();
        for (MenuItem item : items) {
            menuModel.addRow(new Object[] {
                    item.getItemId(),
                    item.getName(),
                    item.getCategory(),
                    String.format("%.2f", item.getPrice()),
                    item.isAvailable() ? "Yes" : "No",
                    item.getImagePath() != null ? item.getImagePath() : ""
            });
        }
        menuCountLabel.setText(items.size() + (items.size() == 1 ? " item" : " items"));
    }

    private void handleEditMenuItem() {
        int viewRow = menuTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item to edit.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = menuTable.convertRowIndexToModel(viewRow);
        MenuItem existing = new MenuItem();
        existing.setItemId((int) menuModel.getValueAt(row, 0));
        existing.setName((String) menuModel.getValueAt(row, 1));
        existing.setCategory((String) menuModel.getValueAt(row, 2));
        existing.setPrice(Double.parseDouble((String) menuModel.getValueAt(row, 3)));
        existing.setAvailability("Yes".equals(menuModel.getValueAt(row, 4)));
        existing.setImagePath((String) menuModel.getValueAt(row, 5));
        openMenuItemDialog(existing);
    }

    private void handleDeleteMenuItem() {
        int viewRow = menuTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = menuTable.convertRowIndexToModel(viewRow);
        int itemId = (int) menuModel.getValueAt(row, 0);
        String name = (String) menuModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\"? (If it appears in past orders, it will be marked unavailable instead.)",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (!menuItemRepository.delete(itemId)) {
            menuItemRepository.softDelete(itemId);
        }
        loadMenuItems();
    }

    private void openMenuItemDialog(MenuItem existing) {
        List<CategoryRepository.CategoryItem> categories;
        try {
            categories = categoryRepository.findAllWithIds();
        } catch (SQLException ex) {
            showError("Failed to load categories from database: " + ex.getMessage());
            return;
        }
        if (categories.isEmpty()) {
            showError("No categories found in the database.");
            return;
        }

        JTextField nameField = Design.createTextField("Item name");
        if (existing != null) {
            nameField.setText(existing.getName());
            nameField.setForeground(Design.NAVY);
        }
        JComboBox<CategoryRepository.CategoryItem> categoryBox = new JComboBox<>(
                categories.toArray(new CategoryRepository.CategoryItem[0]));
        categoryBox.setFont(Design.font(Font.BOLD, 13));
        categoryBox.setBackground(Design.SURFACE);
        categoryBox.setForeground(Design.NAVY);
        categoryBox.setPreferredSize(new Dimension(260, 38));
        if (existing != null && existing.getCategory() != null) {
            for (CategoryRepository.CategoryItem cat : categories) {
                if (existing.getCategory().equalsIgnoreCase(cat.name())) {
                    categoryBox.setSelectedItem(cat);
                    break;
                }
            }
        }
        JTextField priceField = Design.createTextField("0.00");
        if (existing != null) {
            priceField.setText(String.format("%.2f", existing.getPrice()));
            priceField.setForeground(Design.NAVY);
        }
        JTextField imageField = Design.createTextField("e.g. chicken adobo.jpg");
        if (existing != null && existing.getImagePath() != null) {
            imageField.setText(existing.getImagePath());
            imageField.setForeground(Design.NAVY);
        }

        JPanel previewSlot = new JPanel(new BorderLayout());
        previewSlot.setOpaque(false);
        previewSlot.add(Design.createFoodThumbnail(
                existing != null ? existing.getImagePath() : null, 52), BorderLayout.CENTER);

        JButton browseImageBtn = Design.createPillButton("Insert Image...");
        browseImageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Menu Item Image");
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Image files (JPG, PNG, GIF, WEBP)", "jpg", "jpeg", "png", "gif", "webp"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                try {
                    Path imagesDir = Path.of(AppConfig.IMAGE_DIRECTORY).toAbsolutePath().normalize();
                    Files.createDirectories(imagesDir);
                    String fileName = selectedFile.getName();
                    Path dest = imagesDir.resolve(fileName).normalize();
                    Path src = selectedFile.toPath().toAbsolutePath().normalize();
                    if (!src.equals(dest)) {
                        Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
                    }
                    imageField.setText(fileName);
                    imageField.setForeground(Design.NAVY);
                    previewSlot.removeAll();
                    previewSlot.add(Design.createFoodThumbnail(fileName, 52), BorderLayout.CENTER);
                    previewSlot.revalidate();
                    previewSlot.repaint();
                } catch (IOException ex) {
                    showError("Could not copy image to " + AppConfig.IMAGE_DIRECTORY + "/: " + ex.getMessage());
                }
            }
        });

        JPanel imagePickerRow = new JPanel(new BorderLayout(8, 0));
        imagePickerRow.setOpaque(false);
        imagePickerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        imagePickerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        imagePickerRow.add(previewSlot, BorderLayout.WEST);
        imagePickerRow.add(imageField, BorderLayout.CENTER);
        imagePickerRow.add(browseImageBtn, BorderLayout.EAST);

        JCheckBox availableBox = Design.createCheckBox("Available for ordering",
                existing == null || existing.isAvailable());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Design.SURFACE);
        form.setBorder(new EmptyBorder(6, 6, 6, 6));

        form.add(Design.createLeftLabel("Item Name", Font.BOLD, 12, Design.NAVY));
        form.add(Box.createVerticalStrut(4));
        form.add(nameField);
        form.add(Box.createVerticalStrut(8));

        form.add(Design.createLeftLabel("Category", Font.BOLD, 12, Design.NAVY));
        form.add(Box.createVerticalStrut(4));
        form.add(categoryBox);
        form.add(Box.createVerticalStrut(8));

        form.add(Design.createLeftLabel("Price (" + AppConfig.CURRENCY_CODE + ")", Font.BOLD, 12, Design.NAVY));
        form.add(Box.createVerticalStrut(4));
        form.add(priceField);
        form.add(Box.createVerticalStrut(8));

        form.add(Design.createLeftLabel("Image (" + AppConfig.IMAGE_DIRECTORY + "/)", Font.BOLD, 12, Design.NAVY));
        form.add(Box.createVerticalStrut(4));
        form.add(imagePickerRow);
        form.add(Box.createVerticalStrut(10));

        availableBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(availableBox);

        int choice = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add Menu Item" : "Edit Menu Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Enter a valid numeric price.");
            return;
        }
        if (name.isEmpty() || price <= 0) {
            showError("Name must be non-empty and price must be greater than 0.");
            return;
        }

        CategoryRepository.CategoryItem selectedCat = (CategoryRepository.CategoryItem) categoryBox.getSelectedItem();
        int categoryId = selectedCat != null ? selectedCat.id() : 1;
        MenuItem item = existing != null ? existing : new MenuItem();
        item.setName(name);
        item.setCategory(selectedCat != null ? selectedCat.name() : "");
        item.setPrice(price);
        item.setImagePath(imageField.getText().trim().isEmpty() ? null : imageField.getText().trim());
        item.setAvailability(availableBox.isSelected());

        if (existing == null) {
            menuItemRepository.save(item, categoryId);
        } else {
            menuItemRepository.update(item, categoryId);
        }
        loadMenuItems();
    }

    // --- Tab 3: Sales Reports & Analytics ---

    private JPanel buildSalesTab() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryRow.setOpaque(false);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        overallOrdersLabel = Design.createLeftLabel("0", Font.BOLD, 24, Design.NAVY);
        overallRevenueLabel = Design.createLeftLabel(AppConfig.CURRENCY_CODE + " 0.00", Font.BOLD, 24, Design.ORANGE);
        avgOrderLabel = Design.createLeftLabel(AppConfig.CURRENCY_CODE + " 0.00", Font.BOLD, 24, Design.SUCCESS);

        summaryRow.add(buildKpiCard(AppConfig.staffText("kpi_orders"), overallOrdersLabel));
        summaryRow.add(buildKpiCard(AppConfig.staffText("kpi_revenue"), overallRevenueLabel));
        summaryRow.add(buildKpiCard(AppConfig.staffText("kpi_avg_order"), avgOrderLabel));

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        chartsRow.setOpaque(false);
        chartsRow.setPreferredSize(new Dimension(0, 240));
        chartsRow.setMinimumSize(new Dimension(0, 210));

        dailySalesChart = new DailySalesChartPanel();
        JPanel dailyChartCard = Design.createRoundedCard(new BorderLayout(0, 8), 16);
        dailyChartCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        dailyChartCard.add(Design.createLeftLabel(AppConfig.staffText("chart_daily"), Font.BOLD, 14, Design.NAVY), BorderLayout.NORTH);
        dailyChartCard.add(dailySalesChart, BorderLayout.CENTER);

        bestSellersChart = new BestSellersChartPanel();
        JPanel bestChartCard = Design.createRoundedCard(new BorderLayout(0, 8), 16);
        bestChartCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        bestChartCard.add(Design.createLeftLabel(AppConfig.staffText("chart_best"), Font.BOLD, 14, Design.NAVY), BorderLayout.NORTH);
        bestChartCard.add(bestSellersChart, BorderLayout.CENTER);

        chartsRow.add(dailyChartCard);
        chartsRow.add(bestChartCard);

        dailySalesModel = new DefaultTableModel(AppConfig.DAILY_SALES_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dailyTable = new JTable(dailySalesModel);
        styleTable(dailyTable);
        dailyTable.getColumnModel().getColumn(1).setCellRenderer(new RightAlignedRenderer());
        dailyTable.getColumnModel().getColumn(2).setCellRenderer(new RightAlignedRenderer());

        bestSellersModel = new DefaultTableModel(AppConfig.BEST_SELLERS_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable bestTable = new JTable(bestSellersModel);
        styleTable(bestTable);
        bestTable.getColumnModel().getColumn(1).setCellRenderer(new RightAlignedRenderer());

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesRow.setOpaque(false);
        tablesRow.setPreferredSize(new Dimension(0, 220));

        tablesRow.add(wrapTableCard(AppConfig.staffText("table_daily"), dailyTable));
        tablesRow.add(wrapTableCard(AppConfig.staffText("table_best"), bestTable));

        content.add(summaryRow);
        content.add(Box.createVerticalStrut(12));
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(12));
        content.add(tablesRow);

        JScrollPane scroll = new JScrollPane(content);
        Design.styleScrollPane(scroll);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Design.BACKGROUND);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildKpiCard(String title, JLabel valueLabel) {
        JPanel card = Design.createRoundedCard(new BorderLayout(0, 4), 16);
        card.setBorder(new EmptyBorder(12, 16, 14, 16));
        card.add(Design.createLeftLabel(title, Font.BOLD, 12, Design.MUTED), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = Design.createRoundedCard(new BorderLayout(0, 8), 16);
        card.setBorder(new EmptyBorder(12, 14, 14, 14));
        card.add(Design.createLeftLabel(title, Font.BOLD, 14, Design.NAVY), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        Design.styleScrollPane(scroll);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Design.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void loadSalesReports() {
        dailySalesModel.setRowCount(0);
        bestSellersModel.setRowCount(0);
        int totalOrders = 0;
        double totalRevenue = 0.0;
        List<SalesReport.DailySales> dailyList = new ArrayList<>();
        List<SalesReport.BestSeller> bestList = new ArrayList<>();

        try {
            dailyList = salesReport.fetchDailySales();
            for (SalesReport.DailySales ds : dailyList) {
                totalOrders += ds.transactions();
                totalRevenue += ds.totalSales();
                dailySalesModel.addRow(new Object[] {
                        ds.saleDate() != null ? ds.saleDate().toString() : "—",
                        ds.transactions(),
                        String.format("%.2f", ds.totalSales())
                });
            }
            bestList = salesReport.fetchBestSellers();
            for (SalesReport.BestSeller bs : bestList) {
                bestSellersModel.addRow(new Object[] { bs.itemName(), bs.unitsSold() });
            }
        } catch (SQLException ex) {
            showError("Failed to load sales reports: " + ex.getMessage());
        }

        double avg = totalOrders > 0 ? totalRevenue / totalOrders : 0.0;
        overallOrdersLabel.setText(String.valueOf(totalOrders));
        overallRevenueLabel.setText(String.format("%s %.2f", AppConfig.CURRENCY_CODE, totalRevenue));
        avgOrderLabel.setText(String.format("%s %.2f", AppConfig.CURRENCY_CODE, avg));

        dailySalesChart.setData(dailyList);
        bestSellersChart.setData(bestList);
    }

    private void refreshAll() {
        loadOrders();
        if (canManageMenu()) {
            loadMenuItems();
        }
        if (canViewSales()) {
            loadSalesReports();
        }
    }

    /**
     * Styles JTable and explicitly renders JTableHeader with an opaque renderer so
     * header text remains crisp and visible on Windows Look and Feel.
     */
    private void styleTable(JTable table) {
        table.setFont(Design.font(Font.PLAIN, 13));
        table.setForeground(Design.NAVY);
        table.setBackground(Design.SURFACE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setGridColor(Design.LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(Design.ORANGE_SOFT);
        table.setSelectionForeground(Design.NAVY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Design.font(Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(Design.NAVY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(Design.font(Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setFont(Design.font(Font.PLAIN, 13));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Design.SURFACE : Design.SURFACE_ALT);
                    lbl.setForeground(Design.NAVY);
                } else {
                    lbl.setBackground(Design.ORANGE_SOFT);
                    lbl.setForeground(Design.NAVY);
                }
                return lbl;
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // --- Custom Table Renderers ---

    private static class RightAlignedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.RIGHT);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            lbl.setFont(Design.font(Font.BOLD, 13));
            if (!isSelected) {
                lbl.setBackground(row % 2 == 0 ? Design.SURFACE : Design.SURFACE_ALT);
                lbl.setForeground(Design.NAVY);
            } else {
                lbl.setBackground(Design.ORANGE_SOFT);
                lbl.setForeground(Design.NAVY);
            }
            return lbl;
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            lbl.setFont(Design.font(Font.BOLD, 12));
            String text = value != null ? value.toString() : "";
            Color fg = Design.NAVY;
            if ("PENDING".equals(text)) {
                fg = Design.ORANGE;
            } else if ("READY".equals(text)) {
                fg = Design.SUCCESS;
            } else if ("COMPLETED".equals(text)) {
                fg = Design.MUTED;
            }
            lbl.setForeground(fg);
            lbl.setBackground(isSelected ? Design.ORANGE_SOFT : (row % 2 == 0 ? Design.SURFACE : Design.SURFACE_ALT));
            return lbl;
        }
    }

    private static class AvailabilityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            lbl.setFont(Design.font(Font.BOLD, 12));
            boolean available = "Yes".equals(value);
            lbl.setForeground(available ? Design.SUCCESS : Design.DANGER);
            lbl.setBackground(isSelected ? Design.ORANGE_SOFT : (row % 2 == 0 ? Design.SURFACE : Design.SURFACE_ALT));
            return lbl;
        }
    }

    // --- Custom Java2D Charts ---

    private static class DailySalesChartPanel extends JPanel {
        private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MM-dd");
        private List<SalesReport.DailySales> data = new ArrayList<>();
        private int hoveredIndex = -1;
        private final List<Rectangle> barBounds = new ArrayList<>();

        DailySalesChartPanel() {
            setOpaque(false);
            ToolTipManager.sharedInstance().registerComponent(this);
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = -1;
                    for (int i = 0; i < barBounds.size(); i++) {
                        if (barBounds.get(i).contains(e.getPoint())) {
                            idx = i;
                            break;
                        }
                    }
                    if (idx != hoveredIndex) {
                        hoveredIndex = idx;
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredIndex = -1;
                    repaint();
                }
            });
        }

        void setData(List<SalesReport.DailySales> raw) {
            List<SalesReport.DailySales> chronological = new ArrayList<>();
            if (raw != null) {
                int start = Math.min(raw.size(), 7);
                for (int i = start - 1; i >= 0; i--) {
                    chronological.add(raw.get(i));
                }
            }
            this.data = chronological;
            this.hoveredIndex = -1;
            repaint();
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (hoveredIndex >= 0 && hoveredIndex < data.size()) {
                SalesReport.DailySales ds = data.get(hoveredIndex);
                String date = ds.saleDate() != null ? ds.saleDate().toString() : "—";
                return String.format("%s: %s %.2f (%d orders)", date, AppConfig.CURRENCY_CODE, ds.totalSales(), ds.transactions());
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Design.smooth(g);
            barBounds.clear();

            int w = getWidth();
            int h = getHeight();

            if (data.isEmpty()) {
                g2.setFont(Design.font(Font.PLAIN, 13));
                g2.setColor(Design.MUTED);
                String msg = "No daily sales data available yet";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }

            int padLeft = 56;
            int padRight = 14;
            int padTop = 18;
            int padBottom = 28;
            int chartW = Math.max(10, w - padLeft - padRight);
            int chartH = Math.max(10, h - padTop - padBottom);

            double maxVal = 1.0;
            for (SalesReport.DailySales ds : data) {
                maxVal = Math.max(maxVal, ds.totalSales());
            }

            g2.setFont(Design.font(Font.PLAIN, 10));
            for (int step = 0; step <= 3; step++) {
                int y = padTop + chartH - (chartH * step / 3);
                g2.setColor(Design.LINE);
                g2.drawLine(padLeft, y, padLeft + chartW, y);
                String tick = String.format("%.0f", maxVal * step / 3.0);
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Design.MUTED);
                g2.drawString(tick, padLeft - fm.stringWidth(tick) - 8, y + 4);
            }

            int count = data.size();
            int slotW = chartW / count;
            int barW = Math.min(36, Math.max(12, slotW - 14));

            for (int i = 0; i < count; i++) {
                SalesReport.DailySales ds = data.get(i);
                int barH = (int) Math.round((ds.totalSales() / maxVal) * chartH);
                barH = Math.max(4, barH);
                int x = padLeft + i * slotW + (slotW - barW) / 2;
                int y = padTop + chartH - barH;

                barBounds.add(new Rectangle(x, padTop, barW, chartH));

                Color topColor = (i == hoveredIndex) ? Design.ORANGE_HOVER : Design.ORANGE;
                Color bottomColor = (i == hoveredIndex) ? Design.ORANGE : Design.ORANGE_PRESSED;
                g2.setPaint(new GradientPaint(x, y, topColor, x, y + barH, bottomColor));
                g2.fill(new RoundRectangle2D.Double(x, y, barW, barH, 8, 8));

                g2.setFont(Design.font(Font.BOLD, 10));
                g2.setColor(Design.NAVY);
                String dateLbl = ds.saleDate() != null ? ds.saleDate().format(SHORT_DATE) : "—";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dateLbl, x + (barW - fm.stringWidth(dateLbl)) / 2, padTop + chartH + 16);
            }

            g2.dispose();
        }
    }

    private static class BestSellersChartPanel extends JPanel {
        private List<SalesReport.BestSeller> data = new ArrayList<>();

        BestSellersChartPanel() {
            setOpaque(false);
        }

        void setData(List<SalesReport.BestSeller> raw) {
            List<SalesReport.BestSeller> top = new ArrayList<>();
            if (raw != null) {
                int limit = Math.min(raw.size(), 5);
                for (int i = 0; i < limit; i++) {
                    top.add(raw.get(i));
                }
            }
            this.data = top;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Design.smooth(g);

            int w = getWidth();
            int h = getHeight();

            if (data.isEmpty()) {
                g2.setFont(Design.font(Font.PLAIN, 13));
                g2.setColor(Design.MUTED);
                String msg = "No best seller data available yet";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }

            int maxUnits = 1;
            for (SalesReport.BestSeller bs : data) {
                maxUnits = Math.max(maxUnits, bs.unitsSold());
            }

            int labelWidth = Math.min(135, w / 3);
            int rightPad = 56;
            int trackW = Math.max(30, w - labelWidth - rightPad - 16);
            int rowH = Math.max(28, (h - 12) / data.size());

            for (int i = 0; i < data.size(); i++) {
                SalesReport.BestSeller bs = data.get(i);
                int y = 6 + i * rowH + (rowH - 18) / 2;

                g2.setFont(Design.font(Font.BOLD, 12));
                g2.setColor(Design.NAVY);
                String name = bs.itemName() != null ? bs.itemName() : "Item";
                FontMetrics fm = g2.getFontMetrics();
                while (fm.stringWidth(name) > labelWidth - 8 && name.length() > 4) {
                    name = name.substring(0, name.length() - 2) + "…";
                }
                g2.drawString(name, 4, y + 13);

                int trackX = labelWidth;
                g2.setColor(Design.NAVY_SOFT);
                g2.fill(new RoundRectangle2D.Double(trackX, y, trackW, 16, 10, 10));

                int fillW = Math.max(8, (int) Math.round((bs.unitsSold() / (double) maxUnits) * trackW));
                g2.setColor(i == 0 ? Design.ORANGE : Design.NAVY);
                g2.fill(new RoundRectangle2D.Double(trackX, y, fillW, 16, 10, 10));

                g2.setFont(Design.font(Font.BOLD, 11));
                g2.setColor(Design.MUTED);
                g2.drawString(bs.unitsSold() + " sold", trackX + trackW + 8, y + 12);
            }

            g2.dispose();
        }
    }
}
