package com.quickbite.ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import com.quickbite.config.AppConfig;

/** Shared colors, typography, image loading, vector icons, and animated mobile-style UI components. */
public class Design {

    // Color Palette
    public static final Color NAVY = new Color(25, 39, 58);
    public static final Color NAVY_HOVER = new Color(39, 59, 86);
    public static final Color NAVY_SOFT = new Color(237, 241, 247);
    public static final Color ORANGE = new Color(242, 118, 46);
    public static final Color ORANGE_HOVER = new Color(252, 138, 70);
    public static final Color ORANGE_PRESSED = new Color(216, 98, 30);
    public static final Color ORANGE_SOFT = new Color(255, 241, 232);
    public static final Color BACKGROUND = new Color(246, 247, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(250, 251, 253);
    public static final Color MUTED = new Color(110, 122, 138);
    public static final Color LINE = new Color(226, 231, 238);
    public static final Color LINE_STRONG = new Color(203, 211, 222);
    public static final Color SUCCESS = new Color(34, 160, 107);
    public static final Color SUCCESS_SOFT = new Color(230, 248, 239);
    public static final Color DANGER = new Color(220, 68, 68);
    public static final Color DANGER_SOFT = new Color(254, 236, 236);
    public static final Color PILL_HOVER = new Color(236, 240, 246);
    public static final Color CARD_SHADOW = new Color(15, 23, 42, 12);
    public static final Color CARD_SHADOW_DEEP = new Color(15, 23, 42, 20);
    public static final Color PAINT_CARD_SHADOW = new Color(15, 23, 42, 26);
    public static final Color WHITE_SOFT = new Color(255, 255, 255, 225);
    public static final Color WHITE_GLOW = new Color(255, 255, 255, 48);

    private static final int CARD_SHADOW_SIZE = 5;
    private static final int SMALL_RADIUS = 14;
    private static final int MEDIUM_RADIUS = 18;
    private static final int LARGE_RADIUS = 22;
    private static final int PILL_BUTTON_HEIGHT = 48;
    private static final int CARD_HEIGHT = 108;
    private static final int COMBO_BOX_WIDTH = 128;
    private static final int COMBO_BOX_HEIGHT = 38;
    private static final int THUMB_FALLBACK_FONT_DIVISOR = 2;
    private static final String THUMB_FALLBACK_TEXT = "\uD83C\uDF7D";
    private static final Map<String, ImageIcon> IMAGE_CACHE = new HashMap<>();
    private static final String RESOLVED_FONT_FAMILY = resolveFontFamily();

    private Design() {
    }

    private static String resolveFontFamily() {
        try {
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : new String[] { "Segoe UI", "Inter", "SF Pro Text", AppConfig.FONT_FAMILY }) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Exception ignored) {
        }
        return AppConfig.FONT_FAMILY;
    }

    public static Font font(int style, int size) {
        return new Font(RESOLVED_FONT_FAMILY, style, size);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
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

    /** Pill badge label for tags like "Popular", "Dine In", or order statuses. */
    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(font(Font.BOLD, 10));
        badge.setForeground(fg);
        badge.setBorder(new EmptyBorder(3, 9, 3, 9));
        return badge;
    }

    public static JComponent createLogo(int size) {
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int arc = Math.round(size * 0.36f);
                g2.setColor(new Color(242, 118, 46, 36));
                g2.fillRoundRect(1, 3, size - 2, size - 2, arc, arc);

                GradientPaint gp = new GradientPaint(0, 0, ORANGE_HOVER, size, size, ORANGE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, size, size - 2, arc, arc);

                g2.setColor(new Color(255, 255, 255, 45));
                g2.drawRoundRect(0, 0, size - 1, size - 3, arc, arc);

                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, Math.round(size * 0.52f)));
                FontMetrics fm = g2.getFontMetrics();
                int x = (size - fm.stringWidth("Q")) / 2;
                int y = (size - 2 - fm.getHeight()) / 2 + fm.getAscent();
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

    /** Modern rounded primary button with animated hover/press transitions and focus ring. */
    public static JButton createPrimaryButton(String text, Color bg, Color hover) {
        JButton btn = new JButton(text) {
            private float hoverProgress = 0f;
            private float pressProgress = 0f;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            Motion.animate(this, Motion.DURATION_FAST, p -> {
                                hoverProgress = (float) p;
                                repaint();
                            }, null);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (isEnabled()) {
                            pressProgress = 1f;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressProgress = 0f;
                        repaint();
                    }
                });
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) { repaint(); }

                    @Override
                    public void focusLost(FocusEvent e) { repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();

                double scale = 1.0 - (0.022 * pressProgress);
                if (scale < 0.999) {
                    g2.translate(w / 2.0, h / 2.0);
                    g2.scale(scale, scale);
                    g2.translate(-w / 2.0, -h / 2.0);
                }

                Color c;
                if (!isEnabled()) {
                    c = LINE;
                } else if (getModel().isPressed()) {
                    c = bg.darker();
                } else {
                    c = Motion.lerpColor(bg, hover, hoverProgress);
                }

                if (isEnabled() && !getModel().isPressed()) {
                    g2.setColor(new Color(15, 23, 42, 18));
                    g2.fillRoundRect(1, 2, w - 2, h - 2, LARGE_RADIUS, LARGE_RADIUS);
                }

                g2.setColor(c);
                g2.fillRoundRect(0, 0, w, h - 1, LARGE_RADIUS, LARGE_RADIUS);

                if (hasFocus()) {
                    g2.setColor(Motion.withAlpha(Color.WHITE, 180));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(2, 2, w - 5, h - 6, LARGE_RADIUS - 2, LARGE_RADIUS - 2);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };
        removeDefaultLook(btn);
        btn.setFont(font(Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(200, PILL_BUTTON_HEIGHT));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, PILL_BUTTON_HEIGHT));
        return btn;
    }

    /** Modern rounded secondary / outline pill button with smooth hover transition. */
    public static JButton createPillButton(String text) {
        JButton pill = new JButton(text) {
            private float hoverProgress = 0f;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            Motion.animate(this, Motion.DURATION_FAST, p -> {
                                hoverProgress = (float) p;
                                repaint();
                            }, null);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) { repaint(); }

                    @Override
                    public void focusLost(FocusEvent e) { repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth() - 1;
                int h = getHeight() - 1;

                Color bg = getModel().isPressed()
                        ? LINE
                        : Motion.lerpColor(SURFACE, PILL_HOVER, hoverProgress);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w, h, h, h);

                Color borderColor = hasFocus() ? ORANGE : Motion.lerpColor(LINE, LINE_STRONG, hoverProgress);
                g2.setColor(borderColor);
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

    /** Filter chip / category pill button with animated active & hover state. */
    public static JButton createChipButton(String text, boolean active) {
        JButton chip = new JButton(text) {
            private float activeProgress = active ? 1f : 0f;
            private float hoverProgress = 0f;
            private final Object hoverKey = new Object();
            private final Object activeKey = new Object();

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        Motion.animate(hoverKey, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        Motion.animate(hoverKey, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
                addPropertyChangeListener("active", evt -> {
                    boolean target = Boolean.TRUE.equals(evt.getNewValue());
                    float start = activeProgress;
                    float end = target ? 1f : 0f;
                    if (Math.abs(start - end) > 0.01f) {
                        Motion.animate(activeKey, Motion.DURATION_FAST, p -> {
                            activeProgress = (float) (start + (end - start) * p);
                            setForeground(Motion.lerpColor(NAVY, Color.WHITE, activeProgress));
                            repaint();
                        }, null);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth() - 1;
                int h = getHeight() - 1;

                Color inactiveBg = Motion.lerpColor(SURFACE, ORANGE_SOFT, hoverProgress);
                Color fill = Motion.lerpColor(inactiveBg, ORANGE, activeProgress);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, h, h);

                if (activeProgress < 0.99f) {
                    Color borderColor = Motion.lerpColor(LINE, ORANGE, activeProgress);
                    g2.setColor(borderColor);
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

    /** Large tactile card button used for Dine In / Take Out with smooth hover & arrow nudge. */
    public static JButton createCardButton(String title, String detail, Color normalColor, Color hoverColor) {
        JButton card = new JButton(title) {
            private float hoverProgress = 0f;
            private float pressProgress = 0f;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_NORMAL, p -> {
                            hoverProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_NORMAL, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressProgress = 1f;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressProgress = 0f;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                paintCard(g, this, detail, normalColor, hoverColor, hoverProgress, pressProgress);
            }
        };
        removeDefaultLook(card);
        card.setPreferredSize(new Dimension(0, CARD_HEIGHT));
        card.setMinimumSize(new Dimension(0, CARD_HEIGHT));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, CARD_HEIGHT));
        return card;
    }

    /** Rounded white surface card panel with layered soft shadow. */
    public static JPanel createRoundedCard(LayoutManager layout, int radius) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(CARD_SHADOW);
                g2.fillRoundRect(1, 3, w - 2, h - 3, radius, radius);
                g2.setColor(CARD_SHADOW_DEEP);
                g2.fillRoundRect(2, 4, w - 4, h - 5, radius, radius);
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

    /** Interactive rounded card with smooth hover border & subtle tint highlight. */
    public static JPanel createInteractiveCard(LayoutManager layout, int radius) {
        JPanel panel = new JPanel(layout) {
            private float hoverProgress = 0f;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            hoverProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(CARD_SHADOW);
                g2.fillRoundRect(1, 3, w - 2, h - 3, radius, radius);
                g2.setColor(CARD_SHADOW_DEEP);
                g2.fillRoundRect(2, 4, w - 4, h - 5, radius, radius);
                g2.setColor(Motion.lerpColor(SURFACE, SURFACE_ALT, hoverProgress));
                g2.fillRoundRect(0, 0, w - 1, h - 4, radius, radius);
                g2.setColor(Motion.lerpColor(LINE, ORANGE_HOVER, hoverProgress * 0.65f));
                g2.drawRoundRect(0, 0, w - 1, h - 4, radius, radius);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    /** Styled rounded text field with placeholder text and animated focus ring. */
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            private float focusProgress = 0f;

            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            focusProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            focusProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SMALL_RADIUS, SMALL_RADIUS);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D pg = smooth(g);
                    pg.setColor(MUTED);
                    pg.setFont(getFont());
                    FontMetrics fm = pg.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    pg.drawString(placeholder, getInsets().left, y);
                    pg.dispose();
                }
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = smooth(g);
                if (focusProgress > 0.05f) {
                    g2.setColor(Motion.withAlpha(ORANGE, Math.round(35 * focusProgress)));
                    g2.setStroke(new BasicStroke(3.2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, SMALL_RADIUS, SMALL_RADIUS);
                }
                g2.setColor(Motion.lerpColor(LINE, ORANGE, focusProgress));
                g2.setStroke(new BasicStroke(1.0f + 0.8f * focusProgress));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SMALL_RADIUS, SMALL_RADIUS);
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
        return field;
    }

    /** Styled rounded password field with placeholder text and animated focus ring. */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            private float focusProgress = 0f;

            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            focusProgress = (float) p;
                            repaint();
                        }, null);
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        Motion.animate(this, Motion.DURATION_FAST, p -> {
                            focusProgress = (float) (1.0 - p);
                            repaint();
                        }, null);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SMALL_RADIUS, SMALL_RADIUS);
                g2.dispose();
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D pg = smooth(g);
                    pg.setColor(MUTED);
                    pg.setFont(getFont());
                    FontMetrics fm = pg.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    pg.drawString(placeholder, getInsets().left, y);
                    pg.dispose();
                }
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = smooth(g);
                if (focusProgress > 0.05f) {
                    g2.setColor(Motion.withAlpha(ORANGE, Math.round(35 * focusProgress)));
                    g2.setStroke(new BasicStroke(3.2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, SMALL_RADIUS, SMALL_RADIUS);
                }
                g2.setColor(Motion.lerpColor(LINE, ORANGE, focusProgress));
                g2.setStroke(new BasicStroke(1.0f + 0.8f * focusProgress));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SMALL_RADIUS, SMALL_RADIUS);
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
        return field;
    }

    public static JComboBox<String> createComboBox(String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(font(Font.BOLD, 13));
        box.setBackground(SURFACE);
        box.setForeground(NAVY);
        box.setPreferredSize(new Dimension(COMBO_BOX_WIDTH, COMBO_BOX_HEIGHT));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(font(isSelected ? Font.BOLD : Font.PLAIN, 13));
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    lbl.setBackground(ORANGE_SOFT);
                    lbl.setForeground(ORANGE);
                } else {
                    lbl.setBackground(SURFACE);
                    lbl.setForeground(NAVY);
                }
                return lbl;
            }
        });
        return box;
    }

    /** Custom-drawn rounded checkbox for add-ons and settings. */
    public static JCheckBox createCheckBox(String text, boolean selected) {
        JCheckBox cb = new JCheckBox(text, selected);
        cb.setOpaque(false);
        cb.setFont(font(Font.PLAIN, 13));
        cb.setForeground(NAVY);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setFocusPainted(false);
        cb.setIconTextGap(10);
        cb.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = smooth(g);
                boolean isSel = ((AbstractButton) c).isSelected();
                g2.setColor(isSel ? ORANGE : SURFACE);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                g2.setColor(isSel ? ORANGE : LINE_STRONG);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x, y, 18, 18, 6, 6);
                if (isSel) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 4, y + 9, x + 8, y + 13);
                    g2.drawLine(x + 8, y + 13, x + 14, y + 5);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 19; }

            @Override
            public int getIconHeight() { return 19; }
        });
        return cb;
    }

    /** Applies a sleek modern rounded scrollbar style to any JScrollPane. */
    public static void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setOpaque(false);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(165, 176, 192, 130);
                trackColor = new Color(0, 0, 0, 0);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                // Transparent track
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = smooth(g);
                g2.setColor(isDragging || isThumbRollover() ? MUTED : thumbColor);
                g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 2,
                        Math.max(4, thumbBounds.width - 2), Math.max(20, thumbBounds.height - 4), 6, 6);
                g2.dispose();
            }
        });
    }

    /** Loads and caches a crisp rounded thumbnail from the project images/ directory. */
    public static JLabel createFoodThumbnail(String imageFileName, int size) {
        ImageIcon icon = loadRoundedIcon(imageFileName, size);
        JLabel thumb = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                if (getIcon() != null) {
                    super.paintComponent(g);
                    return;
                }
                Graphics2D g2 = smooth(g);
                g2.setColor(ORANGE_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), MEDIUM_RADIUS, MEDIUM_RADIUS);
                g2.setColor(ORANGE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int r = Math.max(10, size / 4);
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                g2.drawOval(cx - r / 2, cy - r / 2, r, r);
                g2.dispose();
            }
        };
        thumb.setPreferredSize(new Dimension(size, size));
        thumb.setMinimumSize(new Dimension(size, size));
        thumb.setMaximumSize(new Dimension(size, size));
        if (icon != null) {
            thumb.setIcon(icon);
        }
        return thumb;
    }

    /** Strips any directory prefix so only the filename is resolved inside images/. */
    public static String normalizeImageFileName(String rawPath) {
        if (rawPath == null) {
            return null;
        }
        String trimmed = rawPath.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        int lastSlash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        return lastSlash >= 0 ? trimmed.substring(lastSlash + 1) : trimmed;
    }

    private static ImageIcon loadRoundedIcon(String fileName, int size) {
        String normalized = normalizeImageFileName(fileName);
        if (normalized == null || normalized.isEmpty()) {
            return null;
        }
        String key = normalized + "_" + size;
        if (IMAGE_CACHE.containsKey(key)) {
            return IMAGE_CACHE.get(key);
        }
        BufferedImage src = null;
        try {
            File file = new File(AppConfig.IMAGE_DIRECTORY, normalized);
            if (!file.exists()) {
                file = new File(System.getProperty("user.dir"),
                        AppConfig.IMAGE_DIRECTORY + File.separator + normalized);
            }
            if (!file.exists()) {
                file = new File(".." + File.separator + AppConfig.IMAGE_DIRECTORY, normalized);
            }
            if (file.exists()) {
                src = ImageIO.read(file);
            } else {
                try (java.io.InputStream in = Design.class.getResourceAsStream(
                        "/" + AppConfig.IMAGE_DIRECTORY + "/" + normalized)) {
                    if (in != null) {
                        src = ImageIO.read(in);
                    }
                }
            }
            if (src == null) {
                return null;
            }
            BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setClip(new RoundRectangle2D.Float(0, 0, size, size, MEDIUM_RADIUS, MEDIUM_RADIUS));

            int minDim = Math.min(src.getWidth(), src.getHeight());
            int sx = (src.getWidth() - minDim) / 2;
            int sy = (src.getHeight() - minDim) / 2;
            g2.drawImage(src, 0, 0, size, size, sx, sy, sx + minDim, sy + minDim, null);

            g2.setClip(null);
            g2.setColor(new Color(0, 0, 0, 18));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, size - 1, size - 1, MEDIUM_RADIUS, MEDIUM_RADIUS);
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

    private static void paintCard(Graphics g, JButton card, String detail, Color normalColor, Color hoverColor,
            float hoverProgress, float pressProgress) {
        Graphics2D g2 = smooth(g);
        int width = card.getWidth();
        int height = card.getHeight() - CARD_SHADOW_SIZE;

        double scale = 1.0 - (0.018 * pressProgress);
        if (scale < 0.999) {
            g2.translate(width / 2.0, height / 2.0);
            g2.scale(scale, scale);
            g2.translate(-width / 2.0, -height / 2.0);
        }

        g2.setColor(PAINT_CARD_SHADOW);
        g2.fillRoundRect(2, CARD_SHADOW_SIZE, width - 4, height, LARGE_RADIUS, LARGE_RADIUS);

        Color color = card.getModel().isPressed()
                ? normalColor.darker()
                : Motion.lerpColor(normalColor, hoverColor, hoverProgress);
        g2.setColor(color);
        g2.fillRoundRect(0, 0, width, height, LARGE_RADIUS, LARGE_RADIUS);

        // Subtle top sheen
        g2.setColor(new Color(255, 255, 255, 24));
        g2.drawRoundRect(0, 0, width - 1, height - 1, LARGE_RADIUS, LARGE_RADIUS);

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
        g2.setColor(WHITE_SOFT);
        g2.drawString(detail, 22, top + tm.getHeight() + 4 + dm.getAscent());

        int d = 38;
        int nudge = Math.round(hoverProgress * 3.5f);
        int ax = width - 22 - d + nudge;
        int ay = (height - d) / 2;
        g2.setColor(WHITE_GLOW);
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

    // Crisp Vector Icons for Navigation & UI

    public static void drawNavIcon(Graphics2D g2, String screenKey, int cx, int cy, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (screenKey) {
            case MobileApp.SCREEN_HOME -> {
                int[] xs = { cx - 8, cx, cx + 8 };
                int[] ys = { cy - 1, cy - 8, cy - 1 };
                g2.drawPolyline(xs, ys, 3);
                g2.drawRoundRect(cx - 6, cy - 1, 12, 9, 2, 2);
            }
            case MobileApp.SCREEN_MENU -> {
                g2.drawLine(cx - 7, cy - 5, cx + 7, cy - 5);
                g2.drawLine(cx - 7, cy, cx + 7, cy);
                g2.drawLine(cx - 7, cy + 5, cx + 4, cy + 5);
            }
            case MobileApp.SCREEN_CART -> {
                g2.drawLine(cx - 9, cy - 6, cx - 6, cy - 6);
                g2.drawLine(cx - 6, cy - 6, cx - 3, cy + 4);
                g2.drawLine(cx - 3, cy + 4, cx + 7, cy + 4);
                g2.drawLine(cx + 7, cy + 4, cx + 9, cy - 3);
                g2.drawLine(cx - 5, cy - 3, cx + 9, cy - 3);
                g2.fillOval(cx - 4, cy + 6, 3, 3);
                g2.fillOval(cx + 4, cy + 6, 3, 3);
            }
            case MobileApp.SCREEN_PROFILE -> {
                g2.drawOval(cx - 4, cy - 8, 8, 8);
                g2.drawArc(cx - 7, cy + 1, 14, 10, 0, 180);
            }
            default -> {
            }
        }
    }

    public static void drawSearchIcon(Graphics2D g2, int cx, int cy, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(cx - 6, cy - 6, 10, 10);
        g2.drawLine(cx + 2, cy + 2, cx + 6, cy + 6);
    }

    public static Icon createChevronDownIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = smooth(g);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 2, y + 4, x + 6, y + 8);
                g2.drawLine(x + 6, y + 8, x + 10, y + 4);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 12; }

            @Override
            public int getIconHeight() { return 12; }
        };
    }

    public static void drawEmptyCartIcon(Graphics2D g2, int cx, int cy, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 16, cy - 11, cx - 11, cy - 11);
        g2.drawLine(cx - 11, cy - 11, cx - 5, cy + 7);
        g2.drawLine(cx - 5, cy + 7, cx + 13, cy + 7);
        g2.drawLine(cx + 13, cy + 7, cx + 17, cy - 6);
        g2.drawLine(cx - 9, cy - 6, cx + 17, cy - 6);
        g2.fillOval(cx - 7, cy + 11, 5, 5);
        g2.fillOval(cx + 8, cy + 11, 5, 5);
    }

    public static String formatPrice(double price) {
        return String.format(Locale.ROOT, "%s %,.2f", AppConfig.CURRENCY_CODE, price);
    }

    public static String formatPrice(BigDecimal price) {
        return String.format(Locale.ROOT, "%s %,.2f", AppConfig.CURRENCY_CODE, price);
    }
}
