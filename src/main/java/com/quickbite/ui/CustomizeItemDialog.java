package com.quickbite.ui;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.quickbite.config.AppConfig;
import com.quickbite.config.AppConfig.SizeOption;
import com.quickbite.model.AddOn;
import com.quickbite.model.MenuItem;
import com.quickbite.service.MenuCatalog;
/**
 * Reusable modal dialog for customizing a MenuItem with size, add-ons, remarks, and quantity.
 */
class CustomizeItemDialog extends JDialog {

    private int quantity = 1;
    private SizeOption selectedSize;
    private final Map<AddOn, JCheckBox> addOnBoxes = new LinkedHashMap<>();
    private final JTextField remarksField = Design.createTextField("Special instructions (optional)");
    private final JButton addToCartBtn = Design.createPrimaryButton("Add to Cart", Design.ORANGE, Design.ORANGE_HOVER);
    private boolean confirmed = false;

    private final MenuItem item;
    private final MenuCatalog menuCatalog;

    CustomizeItemDialog(Frame owner, MenuItem item, String description, String imageFile) {
        this(owner, new MenuCatalog(), item, description, imageFile);
    }

    CustomizeItemDialog(Frame owner, MenuCatalog menuCatalog, MenuItem item, String description, String imageFile) {
        super(owner, item.getName(), true);
        this.item = item;
        this.menuCatalog = menuCatalog != null ? menuCatalog : new MenuCatalog();
        this.selectedSize = AppConfig.getDefaultSizeOption();

        setSize(380, 540);
        setLocationRelativeTo(owner);
        setResizable(false);

        Motion.TransitionPanel root = new Motion.TransitionPanel(new BorderLayout(0, 12));
        root.setBackground(Design.BACKGROUND);
        root.setOpaque(true);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        root.add(buildHeader(description, imageFile), BorderLayout.NORTH);
        root.add(buildOptionsBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        updateTotalButton();
        root.triggerTransition();
    }

    private JPanel buildHeader(String description, String imageFile) {
        JPanel card = Design.createRoundedCard(new BorderLayout(12, 0), 18);
        card.setBorder(new EmptyBorder(12, 12, 16, 12));

        JLabel thumb = Design.createFoodThumbnail(imageFile, 64);
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(Design.createLeftLabel(item.getName(), Font.BOLD, 16, Design.NAVY));
        text.add(Box.createVerticalStrut(3));
        text.add(Design.createLeftLabel(description, Font.PLAIN, 12, Design.MUTED));
        text.add(Box.createVerticalStrut(4));
        text.add(Design.createLeftLabel(Design.formatPrice(item.getPrice()), Font.BOLD, 14, Design.ORANGE));

        card.add(thumb, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane buildOptionsBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // Size section
        List<SizeOption> sizeOptions = AppConfig.getSizeOptions();
        if (!sizeOptions.isEmpty()) {
            if (selectedSize == null) {
                selectedSize = sizeOptions.get(0);
            }
            body.add(Design.createLeftLabel("Size", Font.BOLD, 14, Design.NAVY));
            body.add(Box.createVerticalStrut(8));

            JPanel sizeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            sizeRow.setOpaque(false);
            sizeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            List<JButton> sizeChips = new ArrayList<>();
            for (SizeOption opt : sizeOptions) {
                String label = opt.extraPrice() > 0
                        ? opt.label() + " (+" + Design.formatPrice(opt.extraPrice()) + ")"
                        : opt.label();
                JButton chip = Design.createChipButton(label, opt.equals(selectedSize));
                chip.addActionListener(e -> {
                    selectedSize = opt;
                    for (JButton b : sizeChips) {
                        Design.setChipActive(b, b == chip);
                    }
                    updateTotalButton();
                });
                sizeChips.add(chip);
                sizeRow.add(chip);
            }
            body.add(sizeRow);
            body.add(Box.createVerticalStrut(14));
        }

        // Add-ons section
        body.add(Design.createLeftLabel("Add-Ons", Font.BOLD, 14, Design.NAVY));
        body.add(Box.createVerticalStrut(8));

        JPanel addOnsCard = Design.createRoundedCard(new GridLayout(0, 1, 0, 6), 16);
        addOnsCard.setBorder(new EmptyBorder(10, 12, 14, 12));
        addOnsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        List<AddOn> availableAddOns = menuCatalog.loadAddOns();
        if (availableAddOns.isEmpty()) {
            addOnsCard.add(Design.createLeftLabel("No add-ons available", Font.PLAIN, 12, Design.MUTED));
        } else {
            for (AddOn addOn : availableAddOns) {
                JCheckBox cb = Design.createCheckBox(
                        addOn.getName() + "  (+" + Design.formatPrice(addOn.getPrice()) + ")", false);
                cb.addActionListener(e -> updateTotalButton());
                addOnBoxes.put(addOn, cb);
                addOnsCard.add(cb);
            }
        }
        body.add(addOnsCard);
        body.add(Box.createVerticalStrut(14));

        // Remarks section
        body.add(Design.createLeftLabel("Remarks", Font.BOLD, 14, Design.NAVY));
        body.add(Box.createVerticalStrut(6));
        remarksField.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(remarksField);

        JScrollPane scroll = new JScrollPane(body);
        Design.styleScrollPane(scroll);
        return scroll;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);

        JPanel qtyHolder = new JPanel(new BorderLayout());
        qtyHolder.setOpaque(false);
        rebuildQtyStepper(qtyHolder);

        addToCartBtn.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        footer.add(qtyHolder, BorderLayout.WEST);
        footer.add(addToCartBtn, BorderLayout.CENTER);
        return footer;
    }

    private void rebuildQtyStepper(JPanel holder) {
        holder.removeAll();
        holder.add(Design.createQuantityStepper(
                quantity,
                () -> {
                    if (quantity > 1) {
                        quantity--;
                        rebuildQtyStepper(holder);
                        updateTotalButton();
                    }
                },
                () -> {
                    quantity++;
                    rebuildQtyStepper(holder);
                    updateTotalButton();
                }), BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    private void updateTotalButton() {
        double sizeExtra = selectedSize != null ? selectedSize.extraPrice() : 0.0;
        double unit = item.getPrice() + sizeExtra;
        double addOnsTotal = 0.0;
        for (Map.Entry<AddOn, JCheckBox> entry : addOnBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                addOnsTotal += entry.getKey().getPrice();
            }
        }
        double total = (unit + addOnsTotal) * quantity;
        addToCartBtn.setText("Add • " + Design.formatPrice(total));
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public int getQuantity() {
        return quantity;
    }

    public SizeOption getSelectedSize() {
        return selectedSize;
    }

    public List<AddOn> getSelectedAddOns() {
        List<AddOn> list = new ArrayList<>();
        for (Map.Entry<AddOn, JCheckBox> entry : addOnBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                list.add(entry.getKey());
            }
        }
        return list;
    }

    public String getRemarks() {
        return remarksField.getText().trim();
    }
}
