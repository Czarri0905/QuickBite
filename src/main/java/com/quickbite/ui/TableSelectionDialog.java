package com.quickbite.ui;

import java.awt.*;
import java.time.Duration;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;
import com.quickbite.model.DiningTable;
import com.quickbite.model.enums.TableStatus;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.service.TableManager;

/**
 * Reusable dialog for selecting a dining table via TableManager when ordering Dine In.
 */
class TableSelectionDialog extends JDialog {

    private final TableManager tableManager;
    private DiningTable selectedTable;
    private final int maxPartySize = AppConfig.getMaxPartySize();
    private int partySize = Math.min(2, maxPartySize);

    private final JPanel tableGrid = new JPanel(new GridLayout(0, 2, 10, 10));
    private final JLabel partyValueLabel = Design.createLabel(String.valueOf(partySize), Font.BOLD, 14, Design.NAVY);
    private final JButton skipBtn = Design.createPillButton("Auto-Assign");

    TableSelectionDialog(Frame owner, TableManager tableManager, DiningTable currentSelection) {
        super(owner, "Select a Table", true);
        this.tableManager = tableManager;
        this.selectedTable = currentSelection;

        setSize(380, 460);
        setLocationRelativeTo(owner);
        setResizable(false);

        Motion.TransitionPanel root = new Motion.TransitionPanel(new BorderLayout(0, 12));
        root.setBackground(Design.BACKGROUND);
        root.setOpaque(true);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildTablesScroll(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        renderTables();
        root.triggerTransition();
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);

        JLabel title = Design.createLeftLabel("Choose Your Table", Font.BOLD, 18, Design.NAVY);
        top.add(title, BorderLayout.NORTH);

        JPanel partyRow = Design.createRoundedCard(new BorderLayout(8, 0), 14);
        partyRow.setBorder(new EmptyBorder(8, 12, 12, 12));
        partyRow.add(Design.createLeftLabel("Party Size", Font.BOLD, 13, Design.NAVY), BorderLayout.WEST);

        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        stepper.setOpaque(false);
        JButton minus = Design.createPillButton("-");
        minus.setBorder(new EmptyBorder(4, 10, 4, 10));
        minus.addActionListener(e -> {
            if (partySize > 1) {
                partySize--;
                partyValueLabel.setText(String.valueOf(partySize));
                renderTables();
            }
        });
        JButton plus = Design.createPillButton("+");
        plus.setBorder(new EmptyBorder(4, 10, 4, 10));
        plus.addActionListener(e -> {
            if (partySize < maxPartySize) {
                partySize++;
                partyValueLabel.setText(String.valueOf(partySize));
                renderTables();
            }
        });
        stepper.add(minus);
        stepper.add(partyValueLabel);
        stepper.add(plus);
        partyRow.add(stepper, BorderLayout.EAST);

        top.add(partyRow, BorderLayout.SOUTH);
        return top;
    }

    private JScrollPane buildTablesScroll() {
        tableGrid.setOpaque(false);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(tableGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        Design.styleScrollPane(scroll);
        return scroll;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);

        skipBtn.addActionListener(e -> {
            var available = tableManager.getAvailableTables(partySize);
            if (!available.isEmpty()) {
                selectedTable = available.get(0);
            }
            dispose();
        });

        footer.add(skipBtn, BorderLayout.CENTER);
        return footer;
    }

    private void renderTables() {
        tableGrid.removeAll();
        List<DiningTable> tables = tableManager.getAllTables();
        skipBtn.setEnabled(!tables.isEmpty());
        if (tables.isEmpty()) {
            tableGrid.setLayout(new GridLayout(1, 1));
            JPanel emptyCard = Design.createRoundedCard(new BorderLayout(0, 6), 16);
            emptyCard.setBorder(new EmptyBorder(16, 16, 18, 16));
            String msg = DatabaseConnection.isConfigured()
                    ? "No dining tables available from the database."
                    : DatabaseConnection.getConfigError();
            emptyCard.add(Design.createLeftLabel("Tables Unavailable", Font.BOLD, 14, Design.DANGER),
                    BorderLayout.NORTH);
            emptyCard.add(Design.createLeftLabel("<html><body style='width:260px'>" + msg + "</body></html>",
                    Font.PLAIN, 12, Design.MUTED), BorderLayout.CENTER);
            tableGrid.add(emptyCard);
            tableGrid.revalidate();
            tableGrid.repaint();
            return;
        }
        tableGrid.setLayout(new GridLayout(0, 2, 10, 10));
        for (DiningTable table : tables) {
            boolean fits = table.isAvailable(partySize);
            boolean isSelected = selectedTable != null && selectedTable.getTableNo() == table.getTableNo();

            JPanel card = Design.createRoundedCard(new BorderLayout(0, 4), 16);
            card.setBorder(new EmptyBorder(10, 12, 14, 12));

            JLabel name = Design.createLeftLabel("Table " + table.getTableNo(), Font.BOLD, 15, Design.NAVY);
            JLabel cap = Design.createLeftLabel("Seats " + table.getCapacity(), Font.PLAIN, 12, Design.MUTED);

            String statusText;
            Color statusColor;
            Color statusBg;
            if (table.getStatus() == TableStatus.AVAILABLE) {
                statusText = fits ? (isSelected ? "Selected" : "Available") : "Too small";
                statusColor = fits ? Design.SUCCESS : Design.MUTED;
                statusBg = fits ? Design.SUCCESS_SOFT : Design.NAVY_SOFT;
            } else {
                Duration wait = tableManager.estimateTableWait(table);
                statusText = table.getStatus().name() + (wait.toMinutes() > 0 ? " (~" + wait.toMinutes() + "m)" : "");
                statusColor = Design.DANGER;
                statusBg = Design.DANGER_SOFT;
            }
            JLabel statusBadge = Design.createBadge(statusText, statusBg, statusColor);
            statusBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            info.add(name);
            info.add(cap);
            info.add(Box.createVerticalStrut(6));
            info.add(statusBadge);

            card.add(info, BorderLayout.CENTER);

            if (fits) {
                JButton selectBtn = Design.createPrimaryButton(
                        isSelected ? "Selected" : "Select",
                        isSelected ? Design.SUCCESS : Design.ORANGE,
                        isSelected ? Design.SUCCESS : Design.ORANGE_HOVER);
                selectBtn.setPreferredSize(new Dimension(90, 32));
                selectBtn.setFont(Design.font(Font.BOLD, 12));
                selectBtn.addActionListener(e -> {
                    selectedTable = table;
                    dispose();
                });
                card.add(selectBtn, BorderLayout.SOUTH);
            }

            tableGrid.add(card);
        }
        tableGrid.revalidate();
        tableGrid.repaint();
    }

    public DiningTable getSelectedTable() {
        return selectedTable;
    }

    public int getPartySize() {
        return partySize;
    }
}
