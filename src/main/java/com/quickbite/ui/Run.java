package com.quickbite.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Run {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            MobileApp app = new MobileApp();
            app.showUi();
        });
    }
}
