package com.quickbite.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.config.AppConfig;
import com.quickbite.model.AddOn;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.service.CashPayment;
import com.quickbite.service.EWalletPayment;
import com.quickbite.service.Payment;
import com.quickbite.ui.MobileApp.ReceiptRecord;

/** Mobile Cart, Checkout, and Digital Receipt screen. */
public class PaymentUI extends JPanel {

    private final MobileApp app;
    private final CardLayout viewCards = new CardLayout();
    private final Motion.TransitionPanel viewTransition = new Motion.TransitionPanel(new BorderLayout());
    private final JPanel viewContainer = new JPanel(viewCards);
    private String activeView = "";

    private final JPanel itemsList = new JPanel();
    private final JLabel orderTypeTag = Design.createLabel(AppConfig.ORDER_TYPE_DINE_IN, Font.BOLD, 12, Design.ORANGE);
    private final JLabel totalValueLabel = Design.createLabel(Design.formatPrice(0), Font.BOLD, 20, Design.NAVY);

    // Payment method controls
    private boolean useEWallet = false;
    private final JButton cashChip = Design.createChipButton("Cash", true);
    private final JButton ewalletChip = Design.createChipButton("E-Wallet", false);
    private final Motion.TransitionPanel paymentFieldsTransition = new Motion.TransitionPanel(new BorderLayout());
    private final JPanel paymentFieldsPanel = new JPanel(new CardLayout());
    private final JTextField cashTenderedField = Design.createTextField("Amount tendered (e.g. 500)");
    private final JComboBox<String> providerCombo = Design.createComboBox(
            AppConfig.getEWalletProviders().toArray(new String[0]));
    private final JTextField referenceField = Design.createTextField("Reference number (e.g. 123456)");
    private final JLabel payErrorLabel = Design.createLeftLabel(" ", Font.PLAIN, 12, Design.DANGER);

    // Receipt labels
    private final JLabel receiptOrderNo = Design.createLabel("", Font.BOLD, 22, Design.NAVY);
    private final JLabel receiptMeta = Design.createLabel("", Font.PLAIN, 13, Design.MUTED);
    private final JLabel receiptAmount = Design.createLabel("", Font.BOLD, 26, Design.ORANGE);
    private final JLabel receiptLine = Design.createLabel("", Font.PLAIN, 12, Design.NAVY);
    private final JLabel receiptPrep = Design.createLabel("", Font.BOLD, 12, Design.SUCCESS);

    public PaymentUI(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Design.BACKGROUND);

        viewContainer.setOpaque(false);
        viewContainer.add(buildEmptyView(), "EMPTY");
        viewContainer.add(buildCheckoutView(), "CHECKOUT");
        viewContainer.add(buildReceiptView(), "RECEIPT");

        viewTransition.add(viewContainer, BorderLayout.CENTER);
        add(viewTransition, BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildEmptyView() {
        JPanel empty = new JPanel();
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setOpaque(false);
        empty.setBorder(new EmptyBorder(90, 32, 40, 32));

        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(Design.ORANGE_SOFT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                Design.drawEmptyCartIcon(g2, getWidth() / 2, getHeight() / 2, Design.ORANGE);
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(80, 80));
        iconCircle.setMaximumSize(new Dimension(80, 80));
        iconCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = Design.createLabel("Your cart is empty", Font.BOLD, 20, Design.NAVY);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel sub = Design.createLabel("Add delicious Filipino dishes from the menu.", Font.PLAIN, 13, Design.MUTED);
        sub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        empty.add(Box.createVerticalGlue());
        empty.add(iconCircle);
        empty.add(Box.createVerticalStrut(16));
        empty.add(title);
        empty.add(Box.createVerticalStrut(6));
        empty.add(sub);
        empty.add(Box.createVerticalStrut(22));

        JButton browse = Design.createPrimaryButton("Browse Menu", Design.ORANGE, Design.ORANGE_HOVER);
        browse.setAlignmentX(Component.CENTER_ALIGNMENT);
        browse.addActionListener(e -> app.navigateTo(MobileApp.SCREEN_MENU));
        empty.add(browse);
        empty.add(Box.createVerticalGlue());
        return empty;
    }

    private JPanel buildCheckoutView() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(14, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleGroup.setOpaque(false);
        titleGroup.add(Design.createLeftLabel("Your Cart", Font.BOLD, 24, Design.NAVY));
        titleGroup.add(orderTypeTag);

        JButton clearBtn = Design.createPillButton("Clear");
        clearBtn.addActionListener(e -> {
            app.clearCart();
            refresh();
        });

        header.add(titleGroup, BorderLayout.WEST);
        header.add(clearBtn, BorderLayout.EAST);

        itemsList.setLayout(new BoxLayout(itemsList, BoxLayout.Y_AXIS));
        itemsList.setOpaque(false);
        JScrollPane scroll = new JScrollPane(itemsList);
        Design.styleScrollPane(scroll);

        JPanel bottomCard = Design.createRoundedCard(new BorderLayout(0, 10), 20);
        bottomCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel methodHeader = new JPanel(new BorderLayout());
        methodHeader.setOpaque(false);
        methodHeader.add(Design.createLeftLabel("Payment Method", Font.BOLD, 14, Design.NAVY), BorderLayout.WEST);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        chips.setOpaque(false);
        cashChip.addActionListener(e -> switchPaymentMethod(false));
        ewalletChip.addActionListener(e -> switchPaymentMethod(true));
        chips.add(cashChip);
        chips.add(ewalletChip);
        methodHeader.add(chips, BorderLayout.EAST);

        JPanel cashPanel = new JPanel(new BorderLayout());
        cashPanel.setOpaque(false);
        cashPanel.add(cashTenderedField, BorderLayout.CENTER);

        JPanel ewalletPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        ewalletPanel.setOpaque(false);
        ewalletPanel.add(providerCombo);
        ewalletPanel.add(referenceField);

        paymentFieldsPanel.setOpaque(false);
        paymentFieldsPanel.add(cashPanel, "CASH");
        paymentFieldsPanel.add(ewalletPanel, "EWALLET");
        paymentFieldsTransition.add(paymentFieldsPanel, BorderLayout.CENTER);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(Design.createLeftLabel("Total", Font.BOLD, 16, Design.MUTED), BorderLayout.WEST);
        totalRow.add(totalValueLabel, BorderLayout.EAST);

        JButton payBtn = Design.createPrimaryButton("Place Order & Pay", Design.ORANGE, Design.ORANGE_HOVER);
        payBtn.addActionListener(e -> processCheckout());

        JPanel payTop = new JPanel();
        payTop.setLayout(new BoxLayout(payTop, BoxLayout.Y_AXIS));
        payTop.setOpaque(false);
        payTop.add(methodHeader);
        payTop.add(Box.createVerticalStrut(8));
        payTop.add(paymentFieldsTransition);
        payTop.add(Box.createVerticalStrut(4));
        payTop.add(payErrorLabel);

        JPanel payFooter = new JPanel(new BorderLayout(0, 8));
        payFooter.setOpaque(false);
        payFooter.add(totalRow, BorderLayout.NORTH);
        payFooter.add(payBtn, BorderLayout.SOUTH);

        bottomCard.add(payTop, BorderLayout.NORTH);
        bottomCard.add(payFooter, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReceiptView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(34, 24, 24, 24));

        JPanel card = Design.createRoundedCard(new BorderLayout(), 24);
        card.setBorder(new EmptyBorder(26, 22, 26, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel checkBadge = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(Design.SUCCESS_SOFT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        checkBadge.setOpaque(false);
        checkBadge.setPreferredSize(new Dimension(64, 64));
        checkBadge.setMaximumSize(new Dimension(64, 64));
        checkBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkBadge.add(Design.createLabel("✓", Font.BOLD, 30, Design.SUCCESS), BorderLayout.CENTER);

        JPanel divider = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Design.smooth(g);
                g2.setColor(Design.LINE);
                Stroke dashed = new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[] { 5, 5 }, 0);
                g2.setStroke(dashed);
                g2.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
                g2.dispose();
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(0, 12));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));

        JLabel confirmed = Design.createLabel("Order Confirmed!", Font.BOLD, 22, Design.NAVY);
        content.add(checkBadge);
        content.add(Box.createVerticalStrut(10));
        content.add(confirmed);
        content.add(Box.createVerticalStrut(4));
        content.add(receiptOrderNo);
        content.add(Box.createVerticalStrut(8));
        content.add(receiptMeta);
        content.add(Box.createVerticalStrut(10));
        content.add(divider);
        content.add(Box.createVerticalStrut(10));
        content.add(receiptAmount);
        content.add(Box.createVerticalStrut(10));
        content.add(receiptLine);
        content.add(Box.createVerticalStrut(8));
        content.add(receiptPrep);

        card.add(content, BorderLayout.CENTER);

        JButton orderMore = Design.createPrimaryButton("Order More", Design.ORANGE, Design.ORANGE_HOVER);
        orderMore.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderMore.addActionListener(e -> app.navigateTo(MobileApp.SCREEN_MENU));

        JButton viewProfile = Design.createPillButton("Track Order & History");
        viewProfile.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewProfile.addActionListener(e -> app.navigateTo(MobileApp.SCREEN_PROFILE));

        panel.add(Box.createVerticalGlue());
        panel.add(card);
        panel.add(Box.createVerticalStrut(20));
        panel.add(orderMore);
        panel.add(Box.createVerticalStrut(10));
        panel.add(viewProfile);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void switchPaymentMethod(boolean ewallet) {
        this.useEWallet = ewallet;
        Design.setChipActive(cashChip, !ewallet);
        Design.setChipActive(ewalletChip, ewallet);
        payErrorLabel.setText(" ");
        CardLayout cl = (CardLayout) paymentFieldsPanel.getLayout();
        cl.show(paymentFieldsPanel, ewallet ? "EWALLET" : "CASH");
        paymentFieldsTransition.triggerTransition();
    }

    private void processCheckout() {
        Order order = app.getCurrentOrder();
        java.math.BigDecimal total = order.computeTotal();
        String methodSummary;
        Payment payment;

        if (!useEWallet) {
            String raw = cashTenderedField.getText().trim();
            java.math.BigDecimal tendered;
            try {
                tendered = raw.isEmpty() ? total : new java.math.BigDecimal(raw);
            } catch (NumberFormatException ex) {
                payErrorLabel.setText("Enter a valid cash amount.");
                return;
            }
            CashPayment cash = new CashPayment(tendered);
            if (!cash.process(total)) {
                payErrorLabel.setText("Cash must be at least " + Design.formatPrice(total.doubleValue()));
                return;
            }
            payment = cash;
            methodSummary = String.format("Cash (Change: %s)", Design.formatPrice(cash.getChange(total).doubleValue()));
        } else {
            String provider = (String) providerCombo.getSelectedItem();
            if (provider == null || provider.isBlank()) {
                payErrorLabel.setText("No E-Wallet providers configured.");
                return;
            }
            String ref = referenceField.getText().trim();
            if (!EWalletPayment.isValidReferenceNo(ref)) {
                payErrorLabel.setText("Enter a valid " + provider + " reference (6-20 alphanumeric chars).");
                return;
            }
            EWalletPayment wallet = new EWalletPayment(provider, ref);
            if (!wallet.process(total)) {
                payErrorLabel.setText("E-Wallet payment validation failed.");
                return;
            }
            payment = wallet;
            methodSummary = provider + " (Ref: " + ref + ")";
        }

        ReceiptRecord rec = app.completeOrder(methodSummary, payment);
        if (rec == null) {
            return;
        }
        payErrorLabel.setText(" ");
        cashTenderedField.setText("");
        referenceField.setText("");

        receiptOrderNo.setText("Order #" + rec.orderNo);
        String tablePart = rec.tableNo != null ? " • Table " + rec.tableNo : "";
        receiptMeta.setText(rec.orderType + tablePart + " • " + rec.itemCount + " items • " + rec.txnId);
        receiptAmount.setText(Design.formatPrice(rec.total));
        receiptLine.setText(rec.paymentMethod);
        receiptLine.setToolTipText(rec.transaction.generateReceipt());
        receiptPrep.setText("Sent to Kitchen • Est. " + rec.estimatedMinutes + " mins");
        showView("RECEIPT");
    }

    private void showView(String name) {
        boolean changed = !name.equals(activeView);
        activeView = name;
        viewCards.show(viewContainer, name);
        if (changed) {
            viewTransition.triggerTransition();
        }
    }

    public void refresh() {
        List<OrderItem> items = app.getCartOrderItems();
        if (items.isEmpty()) {
            showView("EMPTY");
            return;
        }

        String tableSuffix = app.getSelectedTable() != null
                ? " (Table " + app.getSelectedTable().getTableNo() + ")"
                : "";
        orderTypeTag.setText("• " + app.getOrderType() + tableSuffix);
        totalValueLabel.setText(Design.formatPrice(app.getCartTotal()));
        payErrorLabel.setText(" ");

        itemsList.removeAll();
        for (OrderItem orderItem : items) {
            itemsList.add(buildCartItemRow(orderItem));
            itemsList.add(Box.createVerticalStrut(8));
        }
        itemsList.revalidate();
        itemsList.repaint();
        showView("CHECKOUT");
    }

    private JPanel buildCartItemRow(OrderItem orderItem) {
        JPanel row = Design.createRoundedCard(new BorderLayout(10, 0), 16);
        row.setBorder(new EmptyBorder(10, 14, 14, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        String itemName = orderItem.getItem() != null ? orderItem.getItem().getName() : "Item";
        info.add(Design.createLeftLabel(itemName, Font.BOLD, 14, Design.NAVY));

        String meta = buildItemMeta(orderItem);
        if (!meta.isEmpty()) {
            info.add(Box.createVerticalStrut(2));
            info.add(Design.createLeftLabel(meta, Font.PLAIN, 11, Design.MUTED));
        }

        info.add(Box.createVerticalStrut(3));
        info.add(Design.createLeftLabel(
                Design.formatPrice(orderItem.getSubtotal().doubleValue()), Font.BOLD, 13, Design.ORANGE));

        JPanel stepper = Design.createQuantityStepper(
                orderItem.getQuantity(),
                () -> {
                    app.decrementOrderItem(orderItem);
                    refresh();
                },
                () -> {
                    app.incrementOrderItem(orderItem);
                    refresh();
                });

        row.add(info, BorderLayout.CENTER);
        row.add(stepper, BorderLayout.EAST);
        return row;
    }

    private String buildItemMeta(OrderItem orderItem) {
        List<String> parts = new ArrayList<>();
        String defaultSize = AppConfig.getDefaultSizeLabel();
        if (orderItem.getSize() != null
                && !orderItem.getSize().isEmpty()
                && !orderItem.getSize().equals(defaultSize)) {
            parts.add(orderItem.getSize());
        }
        if (orderItem.hasAddOn()) {
            for (AddOn addOn : orderItem.getAddOns()) {
                parts.add("+" + addOn.getName());
            }
        }
        if (orderItem.getRemarks() != null && !orderItem.getRemarks().isEmpty()) {
            parts.add("\"" + orderItem.getRemarks() + "\"");
        }
        return String.join(" • ", parts);
    }
}
