package com.quickbite.ui;

import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;
import com.quickbite.config.AppConfig.SizeOption;
import com.quickbite.model.AddOn;
import com.quickbite.model.DiningTable;
import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.model.TransactionRecord;
import com.quickbite.model.User;
import com.quickbite.model.enums.OrderStatus;
import com.quickbite.report.SalesReport;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.OrderItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.PaymentRepository;
import com.quickbite.repository.TransactionRecordRepository;
import com.quickbite.service.KitchenQueue;
import com.quickbite.service.MenuCatalog;
import com.quickbite.service.Payment;
import com.quickbite.service.TableManager;

/**
 * Single-window mobile-style app shell with a CardLayout screen router,
 * shared cart/session state, integrated services, and data-driven bottom navigation.
 */
public class MobileApp extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(MobileApp.class.getName());

    public static final String SCREEN_LOGIN = "LOGIN";
    public static final String SCREEN_HOME = "HOME";
    public static final String SCREEN_MENU = "MENU";
    public static final String SCREEN_CART = "CART";
    public static final String SCREEN_PROFILE = "PROFILE";

    private record NavTab(String screenKey, String label, String icon) {
    }

    private static final List<NavTab> NAV_TABS = List.of(
            new NavTab(SCREEN_HOME, "Home", "⌂"),
            new NavTab(SCREEN_MENU, "Menu", "☰"),
            new NavTab(SCREEN_CART, "Cart", "🛒"),
            new NavTab(SCREEN_PROFILE, "Profile", "☺"));

    private final CardLayout cardLayout = new CardLayout();
    private final Motion.TransitionPanel transitionWrapper = new Motion.TransitionPanel(new BorderLayout());
    private final JPanel screenContainer = new JPanel(cardLayout);
    private final JPanel bottomNav;
    private float cartBadgeScale = 1.0f;
    private String toastMessage = null;
    private float toastAlpha = 0f;
    private float toastSlide = 0f;
    private Timer toastHideTimer;

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String currentScreen = SCREEN_LOGIN;

    // Integrated Domain Services & Repositories
    private final MenuCatalog menuCatalog = MenuCatalog.loadDefault();
    private final TableManager tableManager = createTableManager();
    private final KitchenQueue kitchenQueue = new KitchenQueue(
            new ArrayList<>(), AppConfig.getAvgPrepMinutesPerItem());
    private final SalesReport salesReport = new SalesReport();
    private final OrderRepository orderRepository = new OrderRepository();
    private final OrderItemRepository orderItemRepository = new OrderItemRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final TransactionRecordRepository transactionRecordRepository = new TransactionRecordRepository();

    // Session & Order State
    private User currentUser;
    private String userName = AppConfig.getGuestName();
    private String userEmail = AppConfig.getGuestEmail();
    private String language = AppConfig.getDefaultLanguage();
    private String orderType = AppConfig.ORDER_TYPE_DINE_IN;
    private DiningTable selectedTable;
    private int partySize = 2;
    private int nextOrderNo = AppConfig.getInitialOrderNo();
    private Order currentOrder = new Order(nextOrderNo, orderType);
    private final List<ReceiptRecord> orderHistory = new ArrayList<>();

    // Screens
    private final Login loginScreen;
    private final OrderTypePanel homeScreen;
    private final MenuUI menuScreen;
    private final PaymentUI cartScreen;
    private final ProfilePanel profileScreen;

    public static class ReceiptRecord {
        public final Order order;
        public final TransactionRecord transaction;
        public final int orderNo;
        public final String orderType;
        public final String paymentMethod;
        public final double total;
        public final String txnId;
        public final int itemCount;
        public final long estimatedMinutes;
        public final Integer tableNo;

        public ReceiptRecord(Order order, TransactionRecord transaction, String paymentMethod,
                int itemCount, long estimatedMinutes) {
            this.order = order;
            this.transaction = transaction;
            this.orderNo = order.getOrderNo();
            this.orderType = order.getOrderType();
            this.paymentMethod = paymentMethod;
            this.total = transaction.getTotal();
            this.txnId = transaction.getTransactionNo();
            this.itemCount = itemCount;
            this.estimatedMinutes = estimatedMinutes;
            this.tableNo = order.getTable() != null ? order.getTable().getTableNo() : null;
        }
    }

    public MobileApp() {
        super(AppConfig.APP_NAME);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(AppConfig.responsiveMobileSize());
        setMinimumSize(new Dimension(AppConfig.WINDOW_MIN_WIDTH, AppConfig.WINDOW_MIN_HEIGHT));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Design.BACKGROUND);

        // Initialize screens
        loginScreen = new Login(this);
        homeScreen = new OrderTypePanel(this);
        menuScreen = new MenuUI(this);
        cartScreen = new PaymentUI(this);
        profileScreen = new ProfilePanel(this);

        screenContainer.setBackground(Design.BACKGROUND);
        screenContainer.add(loginScreen, SCREEN_LOGIN);
        screenContainer.add(homeScreen, SCREEN_HOME);
        screenContainer.add(menuScreen, SCREEN_MENU);
        screenContainer.add(cartScreen, SCREEN_CART);
        screenContainer.add(profileScreen, SCREEN_PROFILE);

        transitionWrapper.add(screenContainer, BorderLayout.CENTER);
        root.add(transitionWrapper, BorderLayout.CENTER);

        bottomNav = buildBottomNav();
        bottomNav.setVisible(false);
        root.add(bottomNav, BorderLayout.SOUTH);

        setGlassPane(buildToastGlassPane());
        setContentPane(root);
        navigateTo(SCREEN_LOGIN);
    }

    private static TableManager createTableManager() {
        TableManager manager = new TableManager();
        manager.loadFromDatabase();
        return manager;
    }

    private JComponent buildToastGlassPane() {
        JComponent glass = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                if (toastMessage == null || toastAlpha <= 0.01f) {
                    return;
                }
                Graphics2D g2 = Design.smooth(g);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        Math.max(0f, Math.min(1f, toastAlpha))));
                g2.setFont(Design.font(Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(toastMessage);
                int pillW = Math.min(getWidth() - 40, textW + 36);
                int pillH = 34;
                int x = (getWidth() - pillW) / 2;
                int targetY = Math.max(14, getInsets().top + 10);
                int y = (int) Math.round(-pillH + (targetY + pillH) * toastSlide);

                g2.setColor(new Color(15, 23, 42, 36));
                g2.fillRoundRect(x + 1, y + 3, pillW, pillH, pillH, pillH);
                g2.setColor(Design.NAVY);
                g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);

                g2.setColor(Design.SUCCESS);
                g2.fillOval(x + 12, y + (pillH - 8) / 2, 8, 8);

                g2.setColor(Color.WHITE);
                g2.drawString(toastMessage, x + 26, y + (pillH - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        glass.setOpaque(false);
        return glass;
    }

    /** Shows a subtle, non-blocking floating toast pill at the top-center of the window. */
    public void showToast(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        this.toastMessage = message;
        getGlassPane().setVisible(true);
        if (toastHideTimer != null) {
            toastHideTimer.stop();
        }
        Motion.animate("toast_fade", Motion.DURATION_NORMAL, p -> {
            double eased = Motion.easeOutCubic(p);
            toastAlpha = (float) eased;
            toastSlide = (float) eased;
            getGlassPane().repaint();
        }, () -> {
            toastHideTimer = new Timer(1400, e -> Motion.animate("toast_fade", Motion.DURATION_NORMAL, p -> {
                double inv = 1.0 - Motion.easeInOutCubic(p);
                toastAlpha = (float) inv;
                toastSlide = (float) inv;
                getGlassPane().repaint();
            }, () -> {
                toastAlpha = 0f;
                toastSlide = 0f;
                toastMessage = null;
                getGlassPane().setVisible(false);
            }));
            toastHideTimer.setRepeats(false);
            toastHideTimer.start();
        });
    }

    /** Pulses the cart badge briefly when an item is added. */
    public void pulseCartBadge() {
        if (Motion.isReducedMotion()) {
            refreshNav();
            return;
        }
        Motion.animate("cart_pulse", 240, p -> {
            double wave = Math.sin(p * Math.PI);
            cartBadgeScale = (float) (1.0 + 0.28 * wave);
            refreshNav();
        }, () -> {
            cartBadgeScale = 1.0f;
            refreshNav();
        });
    }

    private JPanel buildBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, NAV_TABS.size(), 4, 0));
        nav.setBackground(Design.SURFACE);
        nav.setPreferredSize(new Dimension(0, 66));
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Design.LINE),
                new EmptyBorder(6, 10, 6, 10)));

        for (NavTab tab : NAV_TABS) {
            addNavTab(nav, tab.screenKey(), tab.label(), tab.icon());
        }
        return nav;
    }

    private void addNavTab(JPanel nav, String screenKey, String label, String iconChar) {
        JButton btn = new JButton() {
            private float hoverProgress = 0f;

            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                boolean active = screenKey.equals(currentScreen);
                Color fg = active ? Design.ORANGE : Motion.lerpColor(Design.MUTED, Design.NAVY, hoverProgress);

                if (active) {
                    g2.setColor(Design.ORANGE_SOFT);
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 16, 16);
                    g2.setColor(Design.ORANGE);
                    g2.fillRoundRect((getWidth() - 24) / 2, 2, 24, 3, 3, 3);
                } else if (hoverProgress > 0.02f) {
                    g2.setColor(Motion.withAlpha(Design.PILL_HOVER, Math.round(180 * hoverProgress)));
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 16, 16);
                }

                int cx = getWidth() / 2;
                Design.drawNavIcon(g2, screenKey, cx, 19, fg);

                if (SCREEN_CART.equals(screenKey)) {
                    int count = getTotalItemCount();
                    if (count > 0) {
                        String badgeText = count > 99 ? "99+" : String.valueOf(count);
                        g2.setFont(Design.font(Font.BOLD, 9));
                        FontMetrics bm = g2.getFontMetrics();
                        int bw = Math.max(15, bm.stringWidth(badgeText) + 8);
                        int bh = 15;
                        int bx = cx + 6;
                        int by = 5;

                        Graphics2D bg2 = (Graphics2D) g2.create();
                        bg2.translate(bx + bw / 2.0, by + bh / 2.0);
                        bg2.scale(cartBadgeScale, cartBadgeScale);
                        bg2.translate(-(bx + bw / 2.0), -(by + bh / 2.0));
                        bg2.setColor(Design.ORANGE);
                        bg2.fillRoundRect(bx, by, bw, bh, bh, bh);
                        bg2.setColor(Color.WHITE);
                        bg2.drawString(badgeText, bx + (bw - bm.stringWidth(badgeText)) / 2,
                                by + (bh - bm.getHeight()) / 2 + bm.getAscent());
                        bg2.dispose();
                    }
                }

                g2.setColor(fg);
                g2.setFont(Design.font(active ? Font.BOLD : Font.PLAIN, 11));
                FontMetrics lm = g2.getFontMetrics();
                int lx = (getWidth() - lm.stringWidth(label)) / 2;
                g2.drawString(label, lx, 46);
                g2.dispose();
            }
        };
        Design.removeDefaultLook(btn);
        btn.addActionListener(e -> navigateTo(screenKey));
        navButtons.put(screenKey, btn);
        nav.add(btn);
    }

    public void navigateTo(String screen) {
        boolean changed = !screen.equals(this.currentScreen);
        this.currentScreen = screen;
        boolean showNav = !SCREEN_LOGIN.equals(screen);
        bottomNav.setVisible(showNav);

        if (SCREEN_HOME.equals(screen)) {
            homeScreen.refresh();
        } else if (SCREEN_MENU.equals(screen)) {
            menuScreen.refresh();
        } else if (SCREEN_CART.equals(screen)) {
            cartScreen.refresh();
        } else if (SCREEN_PROFILE.equals(screen)) {
            profileScreen.refresh();
        }

        cardLayout.show(screenContainer, screen);
        if (changed) {
            transitionWrapper.triggerTransition();
        }
        refreshNav();
    }

    public void refreshNav() {
        for (JButton b : navButtons.values()) {
            b.repaint();
        }
    }

    // Service Accessors

    public MenuCatalog getMenuCatalog() {
        return menuCatalog;
    }

    public void reloadMenuCatalog() {
        menuCatalog.reloadFromDatabase();
    }

    public TableManager getTableManager() {
        return tableManager;
    }

    public KitchenQueue getKitchenQueue() {
        return kitchenQueue;
    }

    public SalesReport getSalesReport() {
        return salesReport;
    }

    // Session & Localization helpers

    public void signIn(User user) {
        this.currentUser = user;
        this.userName = (user == null || user.getFullName() == null || user.getFullName().isBlank())
                ? AppConfig.getGuestName() : user.getFullName().trim();
        this.userEmail = (user == null || user.getEmail() == null || user.getEmail().isBlank())
                ? AppConfig.getGuestEmail() : user.getEmail().trim();
        refreshUserOrderHistory();
        navigateTo(SCREEN_HOME);
    }

    public void signIn(String name, String email) {
        this.currentUser = null;
        this.userName = (name == null || name.isBlank()) ? AppConfig.getGuestName() : name.trim();
        this.userEmail = (email == null || email.isBlank()) ? AppConfig.getGuestEmail() : email.trim();
        this.orderHistory.clear();
        navigateTo(SCREEN_HOME);
    }

    public void signOut() {
        clearCart();
        this.currentUser = null;
        this.userName = AppConfig.getGuestName();
        this.userEmail = AppConfig.getGuestEmail();
        this.selectedTable = null;
        this.orderHistory.clear();
        loginScreen.resetFields();
        navigateTo(SCREEN_LOGIN);
    }

    /** Loads persisted orders for the signed-in user so recent purchases survive restarts. */
    public void refreshUserOrderHistory() {
        if (currentUser == null || !DatabaseConnection.isConfigured()) {
            return;
        }
        try {
            List<OrderRepository.UserOrderSummary> rows = orderRepository.findUserOrderSummaries(currentUser.getUserId());
            orderHistory.clear();
            for (OrderRepository.UserOrderSummary row : rows) {
                Order order = new Order(row.orderNo(), row.orderType());
                order.setUserId(currentUser.getUserId());
                order.setStatus(row.status());
                if (row.tableNo() != null) {
                    order.setTable(new DiningTable(row.tableNo(), 0));
                }
                String txnNo = row.transactionNo() != null ? row.transactionNo() : "TXN" + row.orderNo();
                TransactionRecord txn = new TransactionRecord(txnNo, row.dateTime(), row.total());
                String payMethod = "EWALLET".equalsIgnoreCase(row.paymentType()) ? "E-Wallet" : "Cash";
                orderHistory.add(new ReceiptRecord(order, txn, payMethod, row.itemCount(), 0));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Failed to load user order history", ex);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        if (language != null && !language.isBlank()) {
            this.language = language;
            homeScreen.refresh();
        }
    }

    // Order Type & Table helpers

    public String getOrderType() {
        return orderType;
    }

    public DiningTable getSelectedTable() {
        return selectedTable;
    }

    public void setSelectedTable(DiningTable table, int partySize) {
        this.selectedTable = table;
        this.partySize = Math.max(1, partySize);
        if (table != null && AppConfig.ORDER_TYPE_DINE_IN.equals(orderType)) {
            currentOrder.setTable(table);
        }
    }

    public void promptTableSelectionIfNeeded() {
        if (!AppConfig.ORDER_TYPE_DINE_IN.equals(orderType)) {
            return;
        }
        tableManager.loadFromDatabase();
        TableSelectionDialog dialog = new TableSelectionDialog(this, tableManager, selectedTable);
        dialog.setVisible(true);
        if (dialog.getSelectedTable() != null) {
            setSelectedTable(dialog.getSelectedTable(), dialog.getPartySize());
        }
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
        if (!AppConfig.ORDER_TYPE_DINE_IN.equals(orderType)) {
            this.selectedTable = null;
        }
        Order updated = new Order(nextOrderNo, orderType);
        for (OrderItem oi : currentOrder.getItems()) {
            updated.addItem(oi);
        }
        if (AppConfig.ORDER_TYPE_DINE_IN.equals(orderType) && selectedTable != null) {
            updated.setTable(selectedTable);
        }
        this.currentOrder = updated;
    }

    // Cart & OrderItem helpers

    public Order getCurrentOrder() {
        return currentOrder;
    }

    public List<OrderItem> getCartOrderItems() {
        return currentOrder.getItems();
    }

    public int getQuantity(MenuItem item) {
        int qty = 0;
        for (OrderItem oi : currentOrder.getItems()) {
            if (oi.getItem() != null && oi.getItem().getItemId() == item.getItemId()) {
                qty += oi.getQuantity();
            }
        }
        return qty;
    }

    public void addCustomizedItem(MenuItem item, int qty, SizeOption size, List<AddOn> addOns, String remarks) {
        if (item == null || !item.isAvailable()) {
            showToast("This item is currently unavailable.");
            return;
        }
        String sizeLabel = size != null ? size.label() : AppConfig.getDefaultSizeLabel();
        double extra = size != null ? size.extraPrice() : 0.0;

        OrderItem oi = new OrderItem(item, qty, sizeLabel, remarks == null ? "" : remarks);
        oi.setUnitPrice(java.math.BigDecimal.valueOf(item.getPrice() + extra));
        if (addOns != null) {
            for (AddOn addOn : addOns) {
                oi.addAddOn(addOn);
            }
        }
        currentOrder.addItem(oi);
        pulseCartBadge();
        showToast("Added " + item.getName() + " to cart");
    }

    public void incrementItem(MenuItem item) {
        if (item == null || !item.isAvailable()) {
            showToast("This item is currently unavailable.");
            return;
        }
        OrderItem existing = findDefaultOrderItem(item);
        if (existing == null) {
            existing = new OrderItem(item, 1, AppConfig.getDefaultSizeLabel(), "");
            currentOrder.addItem(existing);
            showToast("Added " + item.getName() + " to cart");
        } else {
            existing.updateQuantity(existing.getQuantity() + 1);
        }
        pulseCartBadge();
    }

    public void decrementItem(MenuItem item) {
        List<OrderItem> items = currentOrder.getItems();
        for (int i = items.size() - 1; i >= 0; i--) {
            OrderItem oi = items.get(i);
            if (oi.getItem() != null && oi.getItem().getItemId() == item.getItemId()) {
                decrementOrderItem(oi);
                return;
            }
        }
    }

    public void incrementOrderItem(OrderItem orderItem) {
        if (orderItem != null) {
            orderItem.updateQuantity(orderItem.getQuantity() + 1);
            refreshNav();
        }
    }

    public void decrementOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            return;
        }
        if (orderItem.getQuantity() <= 1) {
            currentOrder.removeItem(orderItem);
        } else {
            orderItem.updateQuantity(orderItem.getQuantity() - 1);
        }
        refreshNav();
    }

    private OrderItem findDefaultOrderItem(MenuItem item) {
        String defaultSize = AppConfig.getDefaultSizeLabel();
        for (OrderItem oi : currentOrder.getItems()) {
            String itemSize = oi.getSize() != null ? oi.getSize() : "";
            if (oi.getItem() != null
                    && oi.getItem().getItemId() == item.getItemId()
                    && !oi.hasAddOn()
                    && defaultSize.equals(itemSize)
                    && (oi.getRemarks() == null || oi.getRemarks().isEmpty())) {
                return oi;
            }
        }
        return null;
    }

    public void clearCart() {
        currentOrder = new Order(nextOrderNo, orderType);
        if (AppConfig.ORDER_TYPE_DINE_IN.equals(orderType) && selectedTable != null) {
            currentOrder.setTable(selectedTable);
        }
        refreshNav();
    }

    public int getTotalItemCount() {
        int count = 0;
        for (OrderItem oi : currentOrder.getItems()) {
            count += oi.getQuantity();
        }
        return count;
    }

    public double getCartTotal() {
        return currentOrder.computeTotal().doubleValue();
    }

    public ReceiptRecord completeOrder(String paymentMethod, Payment payment) {
        if (!DatabaseConnection.isConfigured()) {
            JOptionPane.showMessageDialog(this,
                    DatabaseConnection.getConfigError(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        Order placedOrder = currentOrder;
        if (currentUser != null) {
            placedOrder.setUserId(currentUser.getUserId());
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please sign in with a registered account to place an order.",
                    "Sign In Required",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (payment != null) {
            try {
                persistOrderTransaction(placedOrder, payment);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Order could not be saved and was rolled back:\n" + ex.getMessage(),
                        "Order Save Failed",
                        JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }

        if (AppConfig.ORDER_TYPE_DINE_IN.equals(orderType) && selectedTable != null) {
            try {
                tableManager.assignTable(placedOrder, selectedTable, partySize);
            } catch (IllegalArgumentException ignored) {
                placedOrder.setTable(selectedTable);
                selectedTable.occupy();
            }
        }

        TransactionRecord txn = placedOrder.checkout();
        int count = getTotalItemCount();
        Duration estPrep = kitchenQueue.estimateOrderTime(placedOrder);
        kitchenQueue.receiveOrder(placedOrder);
        salesReport.recordOrder(placedOrder, txn);

        ReceiptRecord rec = new ReceiptRecord(
                placedOrder,
                txn,
                paymentMethod,
                count,
                Math.max(AppConfig.getMinPrepMinutes(), estPrep.toMinutes()));
        orderHistory.add(0, rec);

        nextOrderNo++;
        selectedTable = null;
        clearCart();
        return rec;
    }

    /**
     * Saves the order, its items/add-ons, and the payment inside one JDBC transaction.
     * If any step fails, the entire order is rolled back so the database stays consistent.
     */
    private void persistOrderTransaction(Order order, Payment payment) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Order saved = orderRepository.save(order, conn);
                orderItemRepository.saveAll(saved.getOrderNo(), order.getItems(), conn);
                payment.setAmount(order.computeTotal());
                paymentRepository.saveForOrder(saved.getOrderNo(), order.getUserId(), payment, conn);
                transactionRecordRepository.save(saved.getOrderNo(), saved.checkout(), conn);
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void advanceOrderStatus(Order order) {
        if (order == null) {
            return;
        }
        OrderStatus previous = order.getStatus();
        order.advanceStatus();
        if (DatabaseConnection.isConfigured()) {
            try {
                orderRepository.updateStatus(order.getOrderNo(), order.getStatus());
            } catch (SQLException ex) {
                order.setStatus(previous);
                JOptionPane.showMessageDialog(this,
                        "Could not update order status:\n" + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        if (order.getStatus() == OrderStatus.READY) {
            kitchenQueue.markReady(order);
        } else if (order.getStatus() == OrderStatus.COMPLETED && order.getTable() != null) {
            tableManager.releaseTable(order.getTable());
        }
    }

    public List<ReceiptRecord> getOrderHistory() {
        return orderHistory;
    }

    public void showUi() {
        setVisible(true);
    }
}
