package com.quickbite.ui;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.quickbite.config.AppConfig;
import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.Staff;
import com.quickbite.model.enums.OrderStatus;
import com.quickbite.report.SalesReport;
import com.quickbite.repository.CategoryRepository;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.MenuItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.StaffRepository;

/**
 * Staff-only management dashboard styled with QuickBite's FlatLaf/Design palette.
 * Provides Incoming Orders, Menu Management (CRUD), and Database Sales Reports.
 */
public class StaffDashboard extends JFrame {

    private final Staff loggedInStaff;
    private final OrderRepository orderRepository = new OrderRepository();
    private final MenuItemRepository menuItemRepository = new MenuItemRepository();
    private final CategoryRepository categoryRepository = new CategoryRepository();
    private final SalesReport salesReport = new SalesReport();

    private DefaultTableModel ordersModel;
    private JTable ordersTable;

    private DefaultTableModel menuModel;
    private JTable menuTable;

    private DefaultTableModel dailySalesModel;
    private DefaultTableModel bestSellersModel;
    private JLabel overallOrdersLabel;
    private JLabel overallRevenueLabel;

    public StaffDashboard(Staff staff) {
        this.loggedInStaff = staff;

        setTitle(AppConfig.APP_NAME + " — Staff Dashboard");
        setSize(860, 620);
        setMinimumSize(new Dimension(720, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Design.BACKGROUND);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildTabs(), BorderLayout.CENTER);
        setContentPane(root);

        refreshAll();
    }

    /** Prompts for active staff credentials via StaffRepository and opens the dashboard on success. */
    public static void showStaffLogin(Component parent) {
        if (!DatabaseConnection.isConfigured()) {
            JOptionPane.showMessageDialog(parent,
                    "Database is not configured. Copy db.properties.example to db.properties to use the Staff Portal.",
                    "Database Not Configured",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField usernameField = new JTextField(16);
        JPasswordField passwordField = new JPasswordField(16);

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 6));
        form.add(new JLabel("Staff Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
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

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(Design.createLeftLabel("Staff Dashboard", Font.BOLD, 22, Design.NAVY));
        left.add(Design.createLeftLabel(
                "Signed in as " + loggedInStaff.getFullName() + " (" + loggedInStaff.getRole() + ")",
                Font.PLAIN, 12, Design.MUTED));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton refreshBtn = Design.createPillButton("Refresh All");
        refreshBtn.addActionListener(e -> refreshAll());
        JButton closeBtn = Design.createPillButton("Close");
        closeBtn.addActionListener(e -> dispose());

        right.add(refreshBtn);
        right.add(closeBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Design.font(Font.BOLD, 13));
        tabs.addTab("Incoming Orders", buildOrdersTab());
        tabs.addTab("Menu Management", buildMenuTab());
        tabs.addTab("Sales Reports", buildSalesTab());
        return tabs;
    }

    // --- Tab 1: Incoming Orders ---

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Design.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 4, 4, 4));

        ordersModel = new DefaultTableModel(
                new Object[] { "Order #", "User ID", "Type", "Table", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JComboBox<OrderStatus> statusCombo = new JComboBox<>(OrderStatus.values());
        statusCombo.setFont(Design.font(Font.BOLD, 12));
        JButton updateBtn = Design.createPrimaryButton("Update Status", Design.ORANGE, Design.ORANGE_HOVER);
        updateBtn.setPreferredSize(new Dimension(140, 34));
        updateBtn.addActionListener(e -> handleUpdateOrderStatus((OrderStatus) statusCombo.getSelectedItem()));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("New Status:"));
        controls.add(statusCombo);
        controls.add(updateBtn);

        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        Design.styleScrollPane(ordersScroll);
        ordersScroll.getViewport().setBackground(Design.SURFACE);
        panel.add(ordersScroll, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        try {
            List<Order> orders = orderRepository.findAll();
            for (Order order : orders) {
                String tableText = order.getTable() != null ? "Table " + order.getTable().getTableNo() : "—";
                ordersModel.addRow(new Object[] {
                        order.getOrderNo(),
                        order.getUserId(),
                        order.getOrderType(),
                        tableText,
                        order.getStatus().name()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load orders: " + ex.getMessage());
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
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Design.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 4, 4, 4));

        menuModel = new DefaultTableModel(
                new Object[] { "ID", "Name", "Category", "Price (PHP)", "Available", "Image Path" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton addBtn = Design.createPrimaryButton("Add Item", Design.ORANGE, Design.ORANGE_HOVER);
        addBtn.setPreferredSize(new Dimension(110, 34));
        addBtn.addActionListener(e -> openMenuItemDialog(null));

        JButton editBtn = Design.createPillButton("Edit Selected");
        editBtn.addActionListener(e -> handleEditMenuItem());

        JButton deleteBtn = Design.createPillButton("Delete Selected");
        deleteBtn.addActionListener(e -> handleDeleteMenuItem());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(addBtn);
        controls.add(editBtn);
        controls.add(deleteBtn);

        JScrollPane menuScroll = new JScrollPane(menuTable);
        Design.styleScrollPane(menuScroll);
        menuScroll.getViewport().setBackground(Design.SURFACE);
        panel.add(menuScroll, BorderLayout.CENTER);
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
    }

    private void handleEditMenuItem() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item to edit.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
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
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a menu item to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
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
        List<String> categories;
        try {
            categories = categoryRepository.findAll();
        } catch (SQLException ex) {
            categories = AppConfig.MENU_CATEGORIES.subList(1, AppConfig.MENU_CATEGORIES.size());
        }
        if (categories.isEmpty()) {
            showError("No categories found in the database.");
            return;
        }

        JTextField nameField = new JTextField(existing != null ? existing.getName() : "");
        JComboBox<String> categoryBox = new JComboBox<>(categories.toArray(new String[0]));
        if (existing != null && existing.getCategory() != null) {
            categoryBox.setSelectedItem(existing.getCategory());
        }
        JTextField priceField = new JTextField(existing != null ? String.format("%.2f", existing.getPrice()) : "");
        JTextField imageField = new JTextField(
                existing != null && existing.getImagePath() != null ? existing.getImagePath() : "");
        JCheckBox availableBox = new JCheckBox("Available", existing == null || existing.isAvailable());

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 6));
        form.add(new JLabel("Item Name:"));
        form.add(nameField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Price (PHP):"));
        form.add(priceField);
        form.add(new JLabel("Image File (in images/):"));
        form.add(imageField);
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

        int categoryId = categoryBox.getSelectedIndex() + 1;
        MenuItem item = existing != null ? existing : new MenuItem();
        item.setName(name);
        item.setCategory((String) categoryBox.getSelectedItem());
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

    // --- Tab 3: Sales Reports ---

    private JPanel buildSalesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Design.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 4, 4, 4));

        JPanel summaryRow = new JPanel(new GridLayout(1, 2, 12, 0));
        summaryRow.setOpaque(false);

        JPanel ordersCard = Design.createRoundedCard(new BorderLayout(), 16);
        ordersCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        overallOrdersLabel = Design.createLeftLabel("0", Font.BOLD, 22, Design.NAVY);
        ordersCard.add(Design.createLeftLabel("Total Orders", Font.PLAIN, 12, Design.MUTED), BorderLayout.NORTH);
        ordersCard.add(overallOrdersLabel, BorderLayout.CENTER);

        JPanel revenueCard = Design.createRoundedCard(new BorderLayout(), 16);
        revenueCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        overallRevenueLabel = Design.createLeftLabel("PHP 0.00", Font.BOLD, 22, Design.ORANGE);
        revenueCard.add(Design.createLeftLabel("Total Revenue", Font.PLAIN, 12, Design.MUTED), BorderLayout.NORTH);
        revenueCard.add(overallRevenueLabel, BorderLayout.CENTER);

        summaryRow.add(ordersCard);
        summaryRow.add(revenueCard);

        dailySalesModel = new DefaultTableModel(
                new Object[] { "Date", "Transactions", "Total Sales (PHP)" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dailyTable = new JTable(dailySalesModel);
        styleTable(dailyTable);

        bestSellersModel = new DefaultTableModel(
                new Object[] { "Item Name", "Units Sold" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable bestTable = new JTable(bestSellersModel);
        styleTable(bestTable);

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setOpaque(false);

        JPanel dailyWrap = new JPanel(new BorderLayout(0, 6));
        dailyWrap.setOpaque(false);
        dailyWrap.add(Design.createLeftLabel("Daily Sales", Font.BOLD, 14, Design.NAVY), BorderLayout.NORTH);
        JScrollPane dailyScroll = new JScrollPane(dailyTable);
        Design.styleScrollPane(dailyScroll);
        dailyScroll.getViewport().setBackground(Design.SURFACE);
        dailyWrap.add(dailyScroll, BorderLayout.CENTER);

        JPanel bestWrap = new JPanel(new BorderLayout(0, 6));
        bestWrap.setOpaque(false);
        bestWrap.add(Design.createLeftLabel("Best Sellers", Font.BOLD, 14, Design.NAVY), BorderLayout.NORTH);
        JScrollPane bestScroll = new JScrollPane(bestTable);
        Design.styleScrollPane(bestScroll);
        bestScroll.getViewport().setBackground(Design.SURFACE);
        bestWrap.add(bestScroll, BorderLayout.CENTER);

        tables.add(dailyWrap);
        tables.add(bestWrap);

        panel.add(summaryRow, BorderLayout.NORTH);
        panel.add(tables, BorderLayout.CENTER);
        return panel;
    }

    private void loadSalesReports() {
        dailySalesModel.setRowCount(0);
        bestSellersModel.setRowCount(0);
        int totalOrders = 0;
        double totalRevenue = 0.0;

        try {
            for (SalesReport.DailySales ds : salesReport.fetchDailySales()) {
                totalOrders += ds.transactions();
                totalRevenue += ds.totalSales();
                dailySalesModel.addRow(new Object[] {
                        ds.saleDate() != null ? ds.saleDate().toString() : "—",
                        ds.transactions(),
                        String.format("%.2f", ds.totalSales())
                });
            }
            for (SalesReport.BestSeller bs : salesReport.fetchBestSellers()) {
                bestSellersModel.addRow(new Object[] { bs.itemName(), bs.unitsSold() });
            }
        } catch (SQLException ex) {
            showError("Failed to load sales reports: " + ex.getMessage());
        }

        overallOrdersLabel.setText(String.valueOf(totalOrders));
        overallRevenueLabel.setText(String.format("PHP %.2f", totalRevenue));
    }

    private void refreshAll() {
        loadOrders();
        loadMenuItems();
        loadSalesReports();
    }

    private void styleTable(JTable table) {
        table.setFont(Design.font(Font.PLAIN, 13));
        table.setForeground(Design.NAVY);
        table.setBackground(Design.SURFACE);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(Design.LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(Design.ORANGE_SOFT);
        table.setSelectionForeground(Design.NAVY);

        var header = table.getTableHeader();
        header.setFont(Design.font(Font.BOLD, 12));
        header.setBackground(Design.NAVY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Design.SURFACE : Design.SURFACE_ALT);
                    lbl.setForeground(Design.NAVY);
                }
                return lbl;
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
