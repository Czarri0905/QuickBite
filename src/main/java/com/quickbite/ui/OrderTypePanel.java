package com.quickbite.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Mobile Home / Order Type selection screen. */
class OrderTypePanel extends JPanel {

    private final MobileApp app;
    private final JLabel greetingLabel = Design.createLeftLabel("Hello, Guest!", Font.BOLD, 24, Design.NAVY);

    OrderTypePanel(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 18));
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(22, 20, 16, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(greetingLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(Design.createLeftLabel("How would you like your order?", Font.PLAIN, 14, Design.MUTED));

        header.add(text, BorderLayout.CENTER);
        header.add(Design.createLogo(44), BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);

        // Featured promo banner
        JPanel banner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                GradientPaint gp = new GradientPaint(0, 0, Design.NAVY, getWidth(), getHeight(), Design.NAVY_HOVER);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bannerText = new JPanel();
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        bannerText.setOpaque(false);
        bannerText.add(Design.createLeftLabel("QUICKBITE EXPRESS", Font.BOLD, 11, Design.ORANGE_HOVER));
        bannerText.add(Box.createVerticalStrut(4));
        bannerText.add(Design.createLeftLabel("Skip the line & order ahead", Font.BOLD, 16, Color.WHITE));
        bannerText.add(Box.createVerticalStrut(2));
        bannerText.add(Design.createLeftLabel("Freshly cooked Filipino classics", Font.PLAIN, 12, new Color(210, 218, 230)));

        banner.add(bannerText, BorderLayout.CENTER);
        banner.add(Design.createFoodThumbnail("chicken inasal.jpg", 62), BorderLayout.EAST);

        // Order type selection section
        JPanel orderSection = new JPanel(new BorderLayout(0, 12));
        orderSection.setOpaque(false);

        JLabel sectionTitle = Design.createLeftLabel("Start your order", Font.BOLD, 16, Design.NAVY);
        orderSection.add(sectionTitle, BorderLayout.NORTH);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 1, 0, 14));
        cardsGrid.setOpaque(false);

        JButton dineIn = Design.createCardButton(
                "Dine In", "Enjoy your meal at a table", Design.NAVY, Design.NAVY_HOVER);
        dineIn.addActionListener(e -> {
            app.setOrderType("Dine In");
            app.navigateTo(MobileApp.SCREEN_MENU);
        });

        JButton takeOut = Design.createCardButton(
                "Take Out", "Packed fresh to go", Design.ORANGE, Design.ORANGE_HOVER);
        takeOut.addActionListener(e -> {
            app.setOrderType("Take Out");
            app.navigateTo(MobileApp.SCREEN_MENU);
        });

        cardsGrid.add(dineIn);
        cardsGrid.add(takeOut);

        JPanel cardsWrapper = new JPanel(new BorderLayout());
        cardsWrapper.setOpaque(false);
        cardsWrapper.add(cardsGrid, BorderLayout.NORTH);

        orderSection.add(cardsWrapper, BorderLayout.CENTER);

        body.add(banner, BorderLayout.NORTH);
        body.add(orderSection, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));

        JComboBox<String> language = Design.createComboBox("English", "Filipino", "Español");
        JButton help = Design.createPillButton("Help");
        help.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Choose Dine In or Take Out to browse the menu, customize your order, and pay.",
                "QuickBite Help",
                JOptionPane.INFORMATION_MESSAGE));

        footer.add(language, BorderLayout.WEST);
        footer.add(help, BorderLayout.EAST);
        return footer;
    }

    public void refresh() {
        greetingLabel.setText("Hello, " + app.getUserName() + "!");
    }
}