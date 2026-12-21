package com.quickbite.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.DoubleConsumer;
import javax.swing.*;

/**
 * Lightweight, 60fps Swing animation engine with consistent easing,
 * overlapping-animation cancellation, and reduced-motion accessibility support.
 */
public final class Motion {

    public static final int DURATION_FAST = 140;
    public static final int DURATION_NORMAL = 220;
    public static final int DURATION_SLOW = 300;
    private static final int FRAME_MS = 16;

    private static final Map<Object, Timer> ACTIVE_TIMERS = new WeakHashMap<>();

    private Motion() {
    }

    /**
     * Checks whether reduced motion is requested via JVM property
     * (-Dquickbite.reducedMotion=true) or desktop toolkit hints.
     */
    public static boolean isReducedMotion() {
        if (Boolean.getBoolean("quickbite.reducedMotion")) {
            return true;
        }
        try {
            Object prop = Toolkit.getDefaultToolkit().getDesktopProperty("win.highContrast.on");
            if (Boolean.TRUE.equals(prop)) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /** Smooth cubic ease-out: fast start, gentle deceleration. */
    public static double easeOutCubic(double t) {
        double clamped = Math.max(0.0, Math.min(1.0, t));
        double inv = 1.0 - clamped;
        return 1.0 - inv * inv * inv;
    }

    /** Smooth cubic ease-in-out for state toggles and modal transitions. */
    public static double easeInOutCubic(double t) {
        double clamped = Math.max(0.0, Math.min(1.0, t));
        return clamped < 0.5
                ? 4.0 * clamped * clamped * clamped
                : 1.0 - Math.pow(-2.0 * clamped + 2.0, 3) / 2.0;
    }

    /** Linearly interpolates between two colors, preserving alpha. */
    public static Color lerpColor(Color from, Color to, double t) {
        double k = Math.max(0.0, Math.min(1.0, t));
        int r = (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * k);
        int g = (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * k);
        int b = (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * k);
        int a = (int) Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * k);
        return new Color(clampByte(r), clampByte(g), clampByte(b), clampByte(a));
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clampByte(alpha));
    }

    private static int clampByte(int v) {
        return Math.max(0, Math.min(255, v));
    }

    /**
     * Runs a timed animation on the EDT, cancelling any previous animation
     * registered under the same key. Respects reduced-motion by jumping to 1.0.
     */
    public static void animate(Object key, int durationMs, DoubleConsumer onProgress, Runnable onComplete) {
        Timer existing = ACTIVE_TIMERS.remove(key);
        if (existing != null) {
            existing.stop();
        }

        if (isReducedMotion() || durationMs <= 0) {
            onProgress.accept(1.0);
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        final long startNanos = System.nanoTime();
        final double durationNanos = durationMs * 1_000_000.0;

        Timer timer = new Timer(FRAME_MS, null);
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                double raw = (System.nanoTime() - startNanos) / durationNanos;
                if (raw >= 1.0) {
                    timer.stop();
                    ACTIVE_TIMERS.remove(key, timer);
                    onProgress.accept(1.0);
                    if (onComplete != null) {
                        onComplete.run();
                    }
                } else {
                    onProgress.accept(easeOutCubic(raw));
                }
            }
        });
        ACTIVE_TIMERS.put(key, timer);
        timer.setInitialDelay(0);
        timer.start();
    }

    /** Stops any active animation for the given key. */
    public static void cancel(Object key) {
        Timer existing = ACTIVE_TIMERS.remove(key);
        if (existing != null) {
            existing.stop();
        }
    }

    /**
     * Animates a dialog's opacity on open if supported by the windowing toolkit.
     * Falls back cleanly if per-window translucency is unsupported.
     */
    public static void animateDialogEntrance(JDialog dialog) {
        if (isReducedMotion() || dialog == null) {
            return;
        }
        try {
            if (!dialog.isUndecorated()) {
                return;
            }
            dialog.setOpacity(0f);
            animate(dialog, DURATION_NORMAL, p -> {
                try {
                    dialog.setOpacity((float) p);
                } catch (Exception ignored) {
                }
            }, null);
        } catch (Exception ignored) {
        }
    }

    /**
     * Subtle horizontal shake animation for inline validation feedback (e.g., login error).
     */
    public static void shake(JComponent component) {
        if (isReducedMotion() || component == null) {
            return;
        }
        animate(component, 260, p -> {
            double wave = Math.sin(p * Math.PI * 4.0) * (1.0 - p) * 6.0;
            component.putClientProperty("shakeOffset", (int) Math.round(wave));
            component.repaint();
        }, () -> {
            component.putClientProperty("shakeOffset", 0);
            component.repaint();
        });
    }

    /**
     * Wrapper panel that renders a smooth fade-in and subtle vertical slide-up
     * whenever {@link #triggerTransition()} is called.
     */
    public static class TransitionPanel extends JPanel {
        private float alpha = 1.0f;
        private int slideOffsetY = 0;

        public TransitionPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public void triggerTransition() {
            if (isReducedMotion()) {
                alpha = 1.0f;
                slideOffsetY = 0;
                repaint();
                return;
            }
            alpha = 0.0f;
            slideOffsetY = 12;
            animate(this, DURATION_NORMAL, p -> {
                alpha = (float) p;
                slideOffsetY = (int) Math.round(12.0 * (1.0 - p));
                repaint();
            }, () -> {
                alpha = 1.0f;
                slideOffsetY = 0;
                repaint();
            });
        }

        @Override
        public void paint(Graphics g) {
            if (alpha >= 0.999f && slideOffsetY == 0) {
                super.paint(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            g2.translate(0, slideOffsetY);
            super.paint(g2);
            g2.dispose();
        }
    }
}
