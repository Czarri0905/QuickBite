package com.quickbite.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;
import com.quickbite.model.MenuItem;
import com.quickbite.model.enums.OrderStatus;
import com.quickbite.report.SalesReport;
import com.quickbite.ui.MobileApp.ReceiptRecord;

/** Mobile Profile, Live Sales Summary, and Order Tracking / History screen. */
class ProfilePanel extends JPanel {

    private final MobileApp app;
    private final JLabel nameLabel = Design.createLeftLabel("", Font.BOLD, 18, Design.NAVY);
    private final JLabel emailLabel = Design.createLeftLabel("", Font.PLAIN, 12, Design.MUTED);
    private final JLabel avatarLabel = Design.createLabel("", Font.BOLD, 22, Color.WHITE);
    private final JLabel salesSummaryLabel = Design.createLeftLabel(
            "0 orders • " + AppConfig.CURRENCY_CODE + " 0.00", Font.BOLD, 13, Design.NAVY);
    private final JLabel bestSellerLabel = Design.createLeftLabel("Top dish: —", Font.PLAIN, 12, Design.MUTED);
    private final JPanel historyList = new JPanel();

    ProfilePanel(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 16, 18));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(buildProfileCard());
        top.add(Box.createVerticalStrut(10));
        top.add(buildSalesSummaryCard());

        add(top, BorderLayout.NORTH);
        add(buildHistorySection(), BorderLayout.CENTER);
        add(buildSignOutFooter(), BorderLayout.SOUTH);
        updateUserLabels();
    }

    private JPanel buildProfileCard() {
        JPanel card = Design.createRoundedCard(new BorderLayout(14, 0), 20);
        card.setBorder(new EmptyBorder(14, 16, 18, 16));

        JPanel avatar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                GradientPaint gp = new GradientPaint(0, 0, Design.ORANGE_HOVER, getWidth(), getHeight(), Design.ORANGE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(52, 52));
        avatar.add(avatarLabel, BorderLayout.CENTER);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(nameLabel);
        info.add(Box.createVerticalStrut(3));
        info.add(emailLabel);

        card.add(avatar, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSalesSummaryCard() {
        JPanel card = Design.createRoundedCard(new BorderLayout(8, 0), 18);
        card.setBorder(new EmptyBorder(12, 16, 14, 16));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        salesSummaryLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        bestSellerLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        left.add(Design.createLeftLabel("SESSION REPORT", Font.BOLD, 10, Design.ORANGE));
        left.add(Box.createVerticalStrut(3));
        left.add(salesSummaryLabel);
        left.add(Box.createVerticalStrut(2));
        left.add(bestSellerLabel);

        card.add(left, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildHistorySection() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);

        section.add(Design.createLeftLabel("Recent Orders & Kitchen Status", Font.BOLD, 16, Design.NAVY),
                BorderLayout.NORTH);

        historyList.setLayout(new BoxLayout(historyList, BoxLayout.Y_AXIS));
        historyList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(historyList);
        Design.styleScrollPane(scroll);

        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildSignOutFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JButton signOut = Design.createPrimaryButton("Sign Out", Design.NAVY, Design.NAVY_HOVER);
        signOut.addActionListener(e -> app.signOut());
        footer.add(signOut, BorderLayout.CENTER);
        return footer;
    }

    private void updateUserLabels() {
        String name = app.getUserName() != null ? app.getUserName() : "";
        String email = app.getUserEmail() != null ? app.getUserEmail() : "";
        nameLabel.setText(name);
        emailLabel.setText(email);
        avatarLabel.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
    }

    public void refresh() {
        app.refreshUserOrderHistory();
        updateUserLabels();

        double totalSpent = 0.0;
        for (ReceiptRecord rec : app.getOrderHistory()) {
            totalSpent += rec.total;
        }
        int txnCount = app.getOrderHistory().size();
        salesSummaryLabel.setText(txnCount + (txnCount == 1 ? " order • " : " orders • ")
                + Design.formatPrice(totalSpent));

        SalesReport report = app.getSalesReport();
        List<MenuItem> bestSellers = report.getBestSellers();
        if (bestSellers.isEmpty()) {
            bestSellerLabel.setText(app.getCurrentUser() != null ? "Account order history synced" : "Top dish: —");
        } else {
            MenuItem top = bestSellers.get(0);
            bestSellerLabel.setText("Top dish: " + top.getName() + " (" + report.getUnitsSold(top) + " sold)");
        }

        historyList.removeAll();
        if (app.getOrderHistory().isEmpty()) {
            JLabel empty = Design.createLabel("No orders placed yet in this session.",
                    Font.PLAIN, 13, Design.MUTED);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            empty.setBorder(new EmptyBorder(36, 0, 36, 0));
            historyList.add(empty);
        } else {
            for (ReceiptRecord rec : app.getOrderHistory()) {
                historyList.add(buildOrderRow(rec));
                historyList.add(Box.createVerticalStrut(8));
            }
        }
        historyList.revalidate();
        historyList.repaint();
    }

    private JPanel buildOrderRow(ReceiptRecord rec) {
        JPanel row = Design.createRoundedCard(new BorderLayout(10, 0), 16);
        row.setBorder(new EmptyBorder(10, 14, 14, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        String tableInfo = rec.tableNo != null ? " • T" + rec.tableNo : "";
        left.add(Design.createLeftLabel("Order #" + rec.orderNo + " • " + rec.orderType + tableInfo,
                Font.BOLD, 14, Design.NAVY));
        left.add(Box.createVerticalStrut(2));
        left.add(Design.createLeftLabel(rec.itemCount + " items • " + rec.paymentMethod,
                Font.PLAIN, 11, Design.MUTED));
        left.add(Box.createVerticalStrut(3));

        OrderStatus status = rec.order.getStatus();
        boolean done = status == OrderStatus.COMPLETED || status == OrderStatus.READY;
        Color statusColor = done ? Design.SUCCESS : Design.ORANGE;
        Color statusBg = done ? Design.SUCCESS_SOFT : Design.ORANGE_SOFT;

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusRow.add(Design.createBadge(status.name(), statusBg, statusColor));
        statusRow.add(Design.createLeftLabel(Design.formatPrice(rec.total), Font.BOLD, 12, Design.NAVY));
        left.add(statusRow);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(Design.createLabel(statusDisplayLabel(status), Font.BOLD, 11, statusColor));

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private String statusDisplayLabel(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Waiting";
            case PREPARING -> "Preparing";
            case READY -> "Ready for Pickup";
            case COMPLETED -> "✓ Done";
        };
    }
}
