package com.quickbite.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;
import com.quickbite.config.AppConfig.OrderTypeOption;

/** Mobile Home / Order Type selection screen with data-driven cards and localization. */
class OrderTypePanel extends JPanel {

    private final MobileApp app;
    private final JLabel greetingLabel = Design.createLeftLabel("", Font.BOLD, 24, Design.NAVY);
    private final JLabel subtitleLabel = Design.createLeftLabel("How would you like your order?", Font.PLAIN, 14, Design.MUTED);
    private final JLabel bannerEyebrow = Design.createLeftLabel("QUICKBITE EXPRESS", Font.BOLD, 11, Design.ORANGE_HOVER);
    private final JLabel bannerTitle = Design.createLeftLabel("Skip the line & order ahead", Font.BOLD, 16, Color.WHITE);
    private final JLabel bannerSub = Design.createLeftLabel("Freshly cooked Filipino classics", Font.PLAIN, 12, new Color(210, 218, 230));
    private final JLabel sectionTitle = Design.createLeftLabel("Start your order", Font.BOLD, 16, Design.NAVY);
    private final JButton helpBtn = Design.createPillButton("Help");

    OrderTypePanel(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 18));
        setBackground(Design.BACKGROUND);
        setBorder(new EmptyBorder(22, 20, 16, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(greetingLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitleLabel);

        header.add(text, BorderLayout.CENTER);
        header.add(Design.createLogo(44), BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);

        // Featured promo banner
        JPanel banner = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Design.PAINT_CARD_SHADOW);
                g2.fillRoundRect(2, 4, w - 4, h - 4, 22, 22);
                GradientPaint gp = new GradientPaint(0, 0, Design.NAVY, w, h, Design.NAVY_HOVER);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h - 3, 22, 22);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(w - 92, -26, 120, 120);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(18, 18, 20, 18));

        JPanel bannerText = new JPanel();
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        bannerText.setOpaque(false);
        bannerText.add(bannerEyebrow);
        bannerText.add(Box.createVerticalStrut(5));
        bannerText.add(bannerTitle);
        bannerText.add(Box.createVerticalStrut(3));
        bannerText.add(bannerSub);

        JPanel thumbFrame = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(new Color(255, 255, 255, 32));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        thumbFrame.setOpaque(false);
        thumbFrame.setBorder(new EmptyBorder(3, 3, 3, 3));
        thumbFrame.add(Design.createFoodThumbnail(AppConfig.getBannerImage(), 64), BorderLayout.CENTER);

        banner.add(bannerText, BorderLayout.CENTER);
        banner.add(thumbFrame, BorderLayout.EAST);

        // Data-driven order type selection cards
        JPanel orderSection = new JPanel(new BorderLayout(0, 12));
        orderSection.setOpaque(false);
        orderSection.add(sectionTitle, BorderLayout.NORTH);

        List<OrderTypeOption> options = AppConfig.getOrderTypeOptions();
        JPanel cardsGrid = new JPanel(new GridLayout(0, 1, 0, 14));
        cardsGrid.setOpaque(false);

        if (options.isEmpty()) {
            cardsGrid.add(Design.createLeftLabel(
                    "Order options unavailable. Check db.properties.", Font.PLAIN, 13, Design.DANGER));
        } else {
            for (OrderTypeOption option : options) {
                Color normal = option.primaryAccent() ? Design.ORANGE : Design.NAVY;
                Color hover = option.primaryAccent() ? Design.ORANGE_HOVER : Design.NAVY_HOVER;
                JButton card = Design.createCardButton(option.title(), option.subtitle(), normal, hover);
                card.addActionListener(e -> {
                    app.setOrderType(option.type());
                    if (AppConfig.ORDER_TYPE_DINE_IN.equals(option.type())) {
                        app.promptTableSelectionIfNeeded();
                    }
                    app.navigateTo(MobileApp.SCREEN_MENU);
                });
                cardsGrid.add(card);
            }
        }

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

        List<String> languages = AppConfig.getSupportedLanguages();
        JComboBox<String> languageCombo = Design.createComboBox(languages.toArray(new String[0]));
        if (!languages.isEmpty()) {
            languageCombo.setSelectedItem(app.getLanguage());
        } else {
            languageCombo.setVisible(false);
        }
        languageCombo.addActionListener(e -> {
            String selected = (String) languageCombo.getSelectedItem();
            if (selected != null) {
                app.setLanguage(selected);
            }
        });

        helpBtn.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                AppConfig.text(app.getLanguage(), "help_msg"),
                AppConfig.APP_NAME + " " + AppConfig.text(app.getLanguage(), "help"),
                JOptionPane.INFORMATION_MESSAGE));

        footer.add(languageCombo, BorderLayout.WEST);
        footer.add(helpBtn, BorderLayout.EAST);
        return footer;
    }

    public void refresh() {
        String lang = app.getLanguage();
        greetingLabel.setText(String.format(AppConfig.text(lang, "greeting"), app.getUserName()));
        subtitleLabel.setText(AppConfig.text(lang, "how_order"));
        bannerEyebrow.setText(AppConfig.text(lang, "banner_eyebrow"));
        bannerTitle.setText(AppConfig.text(lang, "banner_title"));
        bannerSub.setText(AppConfig.text(lang, "banner_sub"));
        sectionTitle.setText(AppConfig.text(lang, "start_order"));
        helpBtn.setText(AppConfig.text(lang, "help"));
    }
}
