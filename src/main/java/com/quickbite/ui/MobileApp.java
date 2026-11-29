package com.quickbite.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;

/**
 * Single-window mobile-style app shell with a CardLayout screen router,
 * shared cart/session state, and bottom navigation.
 */
public class MobileApp extends JFrame {

    public static final String SCREEN_LOGIN = "LOGIN";
    public static final String SCREEN_HOME = "HOME";
    public static final String SCREEN_MENU = "MENU";
    public static final String SCREEN_CART = "CART";
    public static final String SCREEN_PROFILE = "PROFILE";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screenContainer = new JPanel(cardLayout);
    private final JPanel bottomNav;

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String currentScreen = SCREEN_LOGIN;

    // Session & Order State
    private String userName = "Guest";
    private String userEmail = "guest@quickbite.app";
    private String orderType = "Dine In";
    private int nextOrderNo = 101;
    private Order currentOrder = new Order(nextOrderNo, orderType);
    private final Map<MenuItem, OrderItem> cartItems = new LinkedHashMap<>();
    private final List<ReceiptRecord> orderHistory = new ArrayList<>();

    // Screens
    private final Login loginScreen;
    private final OrderTypePanel homeScreen;
    private final uiMenu menuScreen;
    private final uiPayment cartScreen;
    private final ProfilePanel profileScreen;

    public static class ReceiptRecord {
        public final int orderNo;
        public final String orderType;
        public final String paymentMethod;
        public final double total;
        public final String txnId;
        public final int itemCount;

        public ReceiptRecord(int orderNo, String orderType, String paymentMethod,
                             double total, String txnId, int itemCount) {
            this.orderNo = orderNo;
            this.orderType = orderType;
            this.paymentMethod = paymentMethod;
            this.total = total;
            this.txnId = txnId;
            this.itemCount = itemCount;
        }
    }

    public MobileApp() {
        super("QuickBite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 820);
        setMinimumSize(new Dimension(380, 700));
        setMaximumSize(new Dimension(480, 960));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Design.BACKGROUND);

        // Initialize screens
        loginScreen = new Login(this);
        homeScreen = new OrderTypePanel(this);
        menuScreen = new uiMenu(this);
        cartScreen = new uiPayment(this);
        profileScreen = new ProfilePanel(this);

        screenContainer.setBackground(Design.BACKGROUND);
        screenContainer.add(loginScreen, SCREEN_LOGIN);
        screenContainer.add(homeScreen, SCREEN_HOME);
        screenContainer.add(menuScreen, SCREEN_MENU);
        screenContainer.add(cartScreen, SCREEN_CART);
        screenContainer.add(profileScreen, SCREEN_PROFILE);

        root.add(screenContainer, BorderLayout.CENTER);

        bottomNav = buildBottomNav();
        bottomNav.setVisible(false);
        root.add(bottomNav, BorderLayout.SOUTH);

        setContentPane(root);
        navigateTo(SCREEN_LOGIN);
    }

    private JPanel buildBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, 4, 0, 0));
        nav.setBackground(Design.SURFACE);
        nav.setPreferredSize(new Dimension(0, 64));
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Design.LINE),
                new EmptyBorder(6, 8, 6, 8)));

        addNavTab(nav, SCREEN_HOME, "Home", "⌂");
        addNavTab(nav, SCREEN_MENU, "Menu", "☰");
        addNavTab(nav, SCREEN_CART, "Cart", "🛒");
        addNavTab(nav, SCREEN_PROFILE, "Profile", "☺");
        return nav;
    }

    private void addNavTab(JPanel nav, String screenKey, String label, String iconChar) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                boolean active = screenKey.equals(currentScreen);
                Color fg = active ? Design.ORANGE : Design.MUTED;

                if (active) {
                    g2.setColor(Design.ORANGE_SOFT);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 16, 16);
                }

                g2.setColor(fg);
                g2.setFont(Design.font(Font.BOLD, 17));
                FontMetrics im = g2.getFontMetrics();
                int ix = (getWidth() - im.stringWidth(iconChar)) / 2;
                g2.drawString(iconChar, ix, 24);

                String text = label;
                if (SCREEN_CART.equals(screenKey)) {
                    int count = getTotalItemCount();
                    if (count > 0) {
                        text = "Cart (" + count + ")";
                    }
                }
                g2.setFont(Design.font(active ? Font.BOLD : Font.PLAIN, 11));
                FontMetrics lm = g2.getFontMetrics();
                int lx = (getWidth() - lm.stringWidth(text)) / 2;
                g2.drawString(text, lx, 44);
                g2.dispose();
            }
        };
        Design.removeDefaultLook(btn);
        btn.addActionListener(e -> navigateTo(screenKey));
        navButtons.put(screenKey, btn);
        nav.add(btn);
    }

    public void navigateTo(String screen) {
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
        refreshNav();
    }

    public void refreshNav() {
        for (JButton b : navButtons.values()) {
            b.repaint();
        }
    }

    // Session & Cart helpers

    public void signIn(String name, String email) {
        this.userName = (name == null || name.isBlank()) ? "Guest" : name.trim();
        this.userEmail = (email == null || email.isBlank()) ? "guest@quickbite.app" : email.trim();
        navigateTo(SCREEN_HOME);
    }

    public void signOut() {
        clearCart();
        this.userName = "Guest";
        this.userEmail = "guest@quickbite.app";
        loginScreen.resetFields();
        navigateTo(SCREEN_LOGIN);
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
        this.currentOrder = new Order(nextOrderNo, orderType);
        for (OrderItem oi : cartItems.values()) {
            this.currentOrder.addItem(oi);
        }
    }

    public Order getCurrentOrder() {
        return currentOrder;
    }

    public Map<MenuItem, OrderItem> getCartItems() {
        return cartItems;
    }

    public int getQuantity(MenuItem item) {
        OrderItem oi = cartItems.get(item);
        return oi == null ? 0 : oi.getQuantity();
    }

    public void incrementItem(MenuItem item) {
        OrderItem oi = cartItems.get(item);
        if (oi == null) {
            oi = new OrderItem(item, 1, "Regular", "");
            cartItems.put(item, oi);
            currentOrder.addItem(oi);
        } else {
            oi.updateQuantity(oi.getQuantity() + 1);
        }
        refreshNav();
    }

    public void decrementItem(MenuItem item) {
        OrderItem oi = cartItems.get(item);
        if (oi == null) {
            return;
        }
        if (oi.getQuantity() <= 1) {
            cartItems.remove(item);
            currentOrder.removeItem(oi);
        } else {
            oi.updateQuantity(oi.getQuantity() - 1);
        }
        refreshNav();
    }

    public void clearCart() {
        cartItems.clear();
        currentOrder = new Order(nextOrderNo, orderType);
        refreshNav();
    }

    public int getTotalItemCount() {
        int count = 0;
        for (OrderItem oi : cartItems.values()) {
            count += oi.getQuantity();
        }
        return count;
    }

    public double getCartTotal() {
        return currentOrder.computeTotal();
    }

    public ReceiptRecord completeOrder(String paymentMethod) {
        currentOrder.checkout();
        int count = getTotalItemCount();
        double total = getCartTotal();
        ReceiptRecord rec = new ReceiptRecord(nextOrderNo, orderType, paymentMethod, total,
                "TXN" + nextOrderNo, count);
        orderHistory.add(0, rec);
        nextOrderNo++;
        clearCart();
        return rec;
    }

    public List<ReceiptRecord> getOrderHistory() {
        return orderHistory;
    }

    public void showUi() {
        setVisible(true);
    }
}