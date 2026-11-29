package com.quickbite.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.ui.MobileApp.ReceiptRecord;

/** Mobile Profile & Order History screen. */
class ProfilePanel extends JPanel {

    private final MobileApp app;
    private final JLabel nameLabel = Design.createLeftLabel("Guest", Font.BOLD, 18, Design.NAVY);
    private final JLabel emailLabel = Design.createLeftLabel("guest@quickbite.app", Font.PLAIN, 12, Design.MUTED);
    private final JLabel avatarLabel = Design.createLabel("G", Font.BOLD, 22, Color.WHITE);
    private final JPanel historyList = new JPanel();

    ProfilePanel(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 14));
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 16, 18));

        add(buildProfileCard(), BorderLayout.NORTH);
        add(buildHistorySection(), BorderLayout.CENTER);
        add(buildSignOutFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildProfileCard() {
        JPanel card = Design.createRoundedCard(new BorderLayout(14, 0), 20);
        card.setBorder(new EmptyBorder(16, 16, 20, 16));

        JPanel avatar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(Design.ORANGE);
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

    private JPanel buildHistorySection() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);

        section.add(Design.createLeftLabel("Recent Orders", Font.BOLD, 16, Design.NAVY), BorderLayout.NORTH);

        historyList.setLayout(new BoxLayout(historyList, BoxLayout.Y_AXIS));
        historyList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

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

    public void refresh() {
        String name = app.getUserName();
        nameLabel.setText(name);
        emailLabel.setText(app.getUserEmail());
        avatarLabel.setText(name.isEmpty() ? "G" : name.substring(0, 1).toUpperCase());

        historyList.removeAll();
        if (app.getOrderHistory().isEmpty()) {
            JLabel empty = Design.createLabel("No orders placed yet in this session.",
                    Font.PLAIN, 13, Design.MUTED);
            empty.setBorder(new EmptyBorder(36, 0, 36, 0));
            historyList.add(empty);
        } else {
            for (ReceiptRecord rec : app.getOrderHistory()) {
                JPanel row = Design.createRoundedCard(new BorderLayout(10, 0), 16);
                row.setBorder(new EmptyBorder(12, 14, 16, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

                JPanel left = new JPanel();
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                left.setOpaque(false);
                left.add(Design.createLeftLabel("Order #" + rec.orderNo + " • " + rec.orderType,
                        Font.BOLD, 14, Design.NAVY));
                left.add(Box.createVerticalStrut(3));
                left.add(Design.createLeftLabel(rec.itemCount + " items • " + rec.paymentMethod,
                        Font.PLAIN, 11, Design.MUTED));

                JLabel total = Design.createLabel(Design.formatPrice(rec.total), Font.BOLD, 14, Design.ORANGE);

                row.add(left, BorderLayout.CENTER);
                row.add(total, BorderLayout.EAST);
                historyList.add(row);
                historyList.add(Box.createVerticalStrut(8));
            }
        }
        historyList.revalidate();
        historyList.repaint();
    }
}
