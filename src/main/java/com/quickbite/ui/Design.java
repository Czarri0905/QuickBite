package com.quickbite.ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;

/** Shared colors, typography, image loading, and mobile-style UI components. */
public class Design {

    // Color Palette
    public static final Color NAVY = new Color(25, 39, 58);
    public static final Color NAVY_HOVER = new Color(40, 60, 88);
    public static final Color ORANGE = new Color(242, 118, 46);
    public static final Color ORANGE_HOVER = new Color(252, 138, 70);
    public static final Color ORANGE_SOFT = new Color(255, 241, 232);
    public static final Color BACKGROUND = new Color(246, 247, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color MUTED = new Color(110, 122, 138);
    public static final Color LINE = new Color(226, 231, 238);
    public static final Color SUCCESS = new Color(34, 160, 107);
    public static final Color SUCCESS_SOFT = new Color(230, 248, 239);
    public static final Color DANGER = new Color(220, 68, 68);

    private static final int CARD_SHADOW = 4;
    private static final Map<String, ImageIcon> IMAGE_CACHE = new HashMap<>();

    private Design() {
    }

    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static JLabel createLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    public static JLabel createLeftLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JComponent createLogo(int size) {
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                GradientPaint gp = new GradientPaint(0, 0, ORANGE_HOVER, size, size, ORANGE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, size, size, size / 2, size / 2);

                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, size / 2));
                FontMetrics fm = g2.getFontMetrics();
                int x = (size - fm.stringWidth("Q")) / 2;
                int y = (size - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString("Q", x, y);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(size, size);
        logo.setPreferredSize(d);
        logo.setMinimumSize(d);
        logo.setMaximumSize(d);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        return logo;
    }

    public static JComponent createLogo() {
        return createLogo(64);
    }

    /** Modern rounded primary button. */
    public static JButton createPrimaryButton(String text, Color bg, Color hover) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();
                Color c = !isEnabled() ? LINE
                        : getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? hover : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, w, h, 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        removeDefaultLook(btn);
        btn.setFont(font(Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(200, 48));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return btn;
    }

    /** Modern rounded secondary / outline pill button. */
    public static JButton createPillButton(String text) {
        JButton pill = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                g2.setColor(getModel().isRollover() ? new Color(236, 240, 246) : SURFACE);
                g2.fillRoundRect(0, 0, w, h, h, h);
                g2.setColor(hasFocus() ? ORANGE : LINE);
                g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, w, h, h, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        removeDefaultLook(pill);
        pill.setFont(font(Font.BOLD, 13));
        pill.setForeground(NAVY);
        pill.setBorder(new EmptyBorder(8, 16, 8, 16));
        return pill;
    }

    /** Filter chip / category pill button with active state. */
    public static JButton createChipButton(String text, boolean active) {
        JButton chip = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                boolean isSelected = Boolean.TRUE.equals(getClientProperty("active"));
                Color fill = isSelected ? ORANGE : (getModel().isRollover() ? ORANGE_SOFT : SURFACE);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, h, h);
                if (!isSelected) {
                    g2.setColor(LINE);
                    g2.drawRoundRect(0, 0, w, h, h, h);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        removeDefaultLook(chip);
        chip.putClientProperty("active", active);
        chip.setFont(font(Font.BOLD, 12));
        chip.setForeground(active ? Color.WHITE : NAVY);
        chip.setBorder(new EmptyBorder(7, 14, 7, 14));
        return chip;
    }

    public static void setChipActive(JButton chip, boolean active) {
        chip.putClientProperty("active", active);
        chip.setForeground(active ? Color.WHITE : NAVY);
        chip.repaint();
    }

    /** Large tactile card button used for Dine In / Take Out and primary actions. */
    public static JButton createCardButton(String title, String detail, Color normalColor, Color hoverColor) {
        JButton card = new JButton(title) {
            @Override
            protected void paintComponent(Graphics g) {
                paintCard(g, this, detail, normalColor, hoverColor);
            }
        };
        removeDefaultLook(card);
        card.setPreferredSize(new Dimension(0, 108));
        card.setMinimumSize(new Dimension(0, 108));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        return card;
    }

    /** Rounded white surface card panel with subtle shadow. */
    public static JPanel createRoundedCard(LayoutManager layout, int radius) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(15, 23, 42, 14));
                g2.fillRoundRect(1, 3, w - 2, h - 3, radius, radius);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, w - 1, h - 4, radius, radius);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, w - 1, h - 4, radius, radius);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    /** Styled rounded text field with placeholder text. */
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D pg = smooth(g);
                    pg.setColor(MUTED);
                    pg.setFont(getFont());
                    FontMetrics fm = pg.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    pg.drawString(placeholder, 14, y);
                    pg.dispose();
                }
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(isFocusOwner() ? ORANGE : LINE);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        field.setOpaque(false);
        field.setFont(font(Font.PLAIN, 14));
        field.setForeground(NAVY);
        field.setCaretColor(ORANGE);
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        field.setPreferredSize(new Dimension(200, 44));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { field.repaint(); }

            @Override
            public void focusLost(FocusEvent e) { field.repaint(); }
        });
        return field;
    }

    /** Styled rounded password field with placeholder text. */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D pg = smooth(g);
                    pg.setColor(MUTED);
                    pg.setFont(getFont());
                    FontMetrics fm = pg.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    pg.drawString(placeholder, 14, y);
                    pg.dispose();
                }
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(isFocusOwner() ? ORANGE : LINE);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        field.setOpaque(false);
        field.setFont(font(Font.PLAIN, 14));
        field.setForeground(NAVY);
        field.setCaretColor(ORANGE);
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        field.setPreferredSize(new Dimension(200, 44));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { field.repaint(); }

            @Override
            public void focusLost(FocusEvent e) { field.repaint(); }
        });
        return field;
    }

    public static JComboBox<String> createComboBox(String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(font(Font.PLAIN, 13));
        box.setBackground(SURFACE);
        box.setForeground(NAVY);
        box.setPreferredSize(new Dimension(120, 36));
        return box;
    }

    /** Loads and caches a rounded thumbnail from the project images/ directory. */
    public static JLabel createFoodThumbnail(String imageFileName, int size) {
        JLabel thumb = new JLabel();
        thumb.setPreferredSize(new Dimension(size, size));
        thumb.setMinimumSize(new Dimension(size, size));
        thumb.setMaximumSize(new Dimension(size, size));
        ImageIcon icon = loadRoundedIcon(imageFileName, size);
        if (icon != null) {
            thumb.setIcon(icon);
        } else {
            thumb.setHorizontalAlignment(SwingConstants.CENTER);
            thumb.setText("🍽");
            thumb.setFont(font(Font.PLAIN, size / 2));
            thumb.setOpaque(true);
            thumb.setBackground(ORANGE_SOFT);
        }
        return thumb;
    }

    private static ImageIcon loadRoundedIcon(String fileName, int size) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        String key = fileName + "_" + size;
        if (IMAGE_CACHE.containsKey(key)) {
            return IMAGE_CACHE.get(key);
        }
        File file = new File("images", fileName);
        if (!file.exists()) {
            file = new File(System.getProperty("user.dir"), "images" + File.separator + fileName);
        }
        if (!file.exists()) {
            return null;
        }
        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) {
                return null;
            }
            BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setClip(new RoundRectangle2D.Float(0, 0, size, size, 18, 18));

            int minDim = Math.min(src.getWidth(), src.getHeight());
            int sx = (src.getWidth() - minDim) / 2;
            int sy = (src.getHeight() - minDim) / 2;
            g2.drawImage(src, 0, 0, size, size, sx, sy, sx + minDim, sy + minDim, null);
            g2.dispose();

            ImageIcon icon = new ImageIcon(out);
            IMAGE_CACHE.put(key, icon);
            return icon;
        } catch (Exception e) {
            return null;
        }
    }

    public static void removeDefaultLook(JButton button) {
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void paintCard(Graphics g, JButton card, String detail, Color normalColor, Color hoverColor) {
        Graphics2D g2 = smooth(g);
        int width = card.getWidth();
        int height = card.getHeight() - CARD_SHADOW;

        g2.setColor(new Color(0, 0, 0, 20));
        g2.fillRoundRect(2, CARD_SHADOW, width - 4, height, 22, 22);

        Color color = card.getModel().isPressed() ? normalColor.darker()
                : card.getModel().isRollover() ? hoverColor : normalColor;
        g2.setColor(color);
        g2.fillRoundRect(0, 0, width, height, 22, 22);

        Font titleFont = font(Font.BOLD, 21);
        Font detailFont = font(Font.PLAIN, 13);
        FontMetrics tm = g2.getFontMetrics(titleFont);
        FontMetrics dm = g2.getFontMetrics(detailFont);
        int textH = tm.getHeight() + 4 + dm.getHeight();
        int top = (height - textH) / 2;

        g2.setFont(titleFont);
        g2.setColor(Color.WHITE);
        g2.drawString(card.getText(), 22, top + tm.getAscent());

        g2.setFont(detailFont);
        g2.setColor(new Color(255, 255, 255, 220));
        g2.drawString(detail, 22, top + tm.getHeight() + 4 + dm.getAscent());

        int d = 38;
        int ax = width - 22 - d;
        int ay = (height - d) / 2;
        g2.setColor(new Color(255, 255, 255, 45));
        g2.fillOval(ax, ay, d, d);

        int cx = ax + d / 2;
        int cy = ay + d / 2;
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 3, cy - 6, cx + 4, cy);
        g2.drawLine(cx + 4, cy, cx - 3, cy + 6);
        g2.dispose();
    }

    /** Reusable - qty + stepper pill component. */
    public static JPanel createQuantityStepper(int qty, Runnable onDecrement, Runnable onIncrement) {
        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        stepper.setOpaque(false);

        JButton minus = createPillButton("-");
        minus.setBorder(new EmptyBorder(4, 10, 4, 10));
        minus.addActionListener(e -> onDecrement.run());

        JLabel qtyLabel = createLabel(String.valueOf(qty), Font.BOLD, 14, NAVY);
        qtyLabel.setPreferredSize(new Dimension(22, 26));

        JButton plus = createPillButton("+");
        plus.setBorder(new EmptyBorder(4, 10, 4, 10));
        plus.addActionListener(e -> onIncrement.run());

        stepper.add(minus);
        stepper.add(qtyLabel);
        stepper.add(plus);
        return stepper;
    }

    /** Builds a horizontal row of selectable filter/option chips from a list of labels. */
    public static JPanel createChipGroup(java.util.List<String> labels, String activeLabel,
            java.util.function.Consumer<String> onSelect) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        for (String label : labels) {
            JButton chip = createChipButton(label, label.equals(activeLabel));
            chip.addActionListener(e -> {
                for (Component c : bar.getComponents()) {
                    if (c instanceof JButton b) {
                        setChipActive(b, b.getText().equals(label));
                    }
                }
                onSelect.accept(label);
            });
            bar.add(chip);
        }
        return bar;
    }

    public static String formatPrice(double price) {
        return String.format("%s %,.2f", AppConfig.CURRENCY_CODE, price);
    }

    public static String formatPrice(BigDecimal price) {
        return String.format("%s %,.2f", AppConfig.CURRENCY_CODE, price);
    }
}