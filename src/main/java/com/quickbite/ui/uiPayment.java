package com.quickbite.ui;

import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.service.CashPayment;
import com.quickbite.service.EWalletPayment;
import com.quickbite.ui.MobileApp.ReceiptRecord;

/** Mobile Cart, Checkout, and Digital Receipt screen. */
public class uiPayment extends JPanel {

    private final MobileApp app;
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewContainer = new JPanel(viewCards);

    private final JPanel itemsList = new JPanel();
    private final JLabel orderTypeTag = Design.createLabel("Dine In", Font.BOLD, 12, Design.ORANGE);
    private final JLabel totalValueLabel = Design.createLabel("PHP 0.00", Font.BOLD, 20, Design.NAVY);

    // Payment method controls
    private boolean useEWallet = false;
    private final JButton cashChip = Design.createChipButton("Cash", true);
    private final JButton ewalletChip = Design.createChipButton("E-Wallet", false);
    private final JPanel paymentFieldsPanel = new JPanel(new CardLayout());
    private final JTextField cashTenderedField = Design.createTextField("Amount tendered (e.g. 500)");
    private final JComboBox<String> providerCombo = Design.createComboBox("Gcash", "Maya", "GrabPay");
    private final JTextField referenceField = Design.createTextField("Reference number (e.g. 123456)");
    private final JLabel payErrorLabel = Design.createLeftLabel(" ", Font.PLAIN, 12, Design.DANGER);

    // Receipt labels
    private final JLabel receiptOrderNo = Design.createLabel("Order #101", Font.BOLD, 22, Design.NAVY);
    private final JLabel receiptMeta = Design.createLabel("", Font.PLAIN, 13, Design.MUTED);
    private final JLabel receiptAmount = Design.createLabel("", Font.BOLD, 26, Design.ORANGE);
    private final JLabel receiptLine = Design.createLabel("", Font.PLAIN, 12, Design.NAVY);

    public uiPayment(MobileApp app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Design.BACKGROUND);

        viewContainer.setOpaque(false);
        viewContainer.add(buildEmptyView(), "EMPTY");
        viewContainer.add(buildCheckoutView(), "CHECKOUT");
        viewContainer.add(buildReceiptView(), "RECEIPT");

        add(viewContainer, BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildEmptyView() {
        JPanel empty = new JPanel();
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setOpaque(false);
        empty.setBorder(new EmptyBorder(90, 32, 40, 32));

        empty.add(Box.createVerticalGlue());
        empty.add(Design.createLabel("🛒", Font.PLAIN, 54, Design.MUTED));
        empty.add(Box.createVerticalStrut(12));
        empty.add(Design.createLabel("Your cart is empty", Font.BOLD, 20, Design.NAVY));
        empty.add(Box.createVerticalStrut(6));
        empty.add(Design.createLabel("Add delicious Filipino dishes from the menu.", Font.PLAIN, 13, Design.MUTED));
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

        // Header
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

        // Items scroll
        itemsList.setLayout(new BoxLayout(itemsList, BoxLayout.Y_AXIS));
        itemsList.setOpaque(false);
        JScrollPane scroll = new JScrollPane(itemsList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Payment & Total bottom card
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

        // Cash panel
        JPanel cashPanel = new JPanel(new BorderLayout());
        cashPanel.setOpaque(false);
        cashPanel.add(cashTenderedField, BorderLayout.CENTER);

        // E-wallet panel
        JPanel ewalletPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        ewalletPanel.setOpaque(false);
        ewalletPanel.add(providerCombo);
        ewalletPanel.add(referenceField);

        paymentFieldsPanel.setOpaque(false);
        paymentFieldsPanel.add(cashPanel, "CASH");
        paymentFieldsPanel.add(ewalletPanel, "EWALLET");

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
        payTop.add(paymentFieldsPanel);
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
        panel.setBorder(new EmptyBorder(40, 24, 28, 24));

        JPanel card = Design.createRoundedCard(new BorderLayout(), 24);
        card.setBorder(new EmptyBorder(28, 22, 28, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel check = Design.createLabel("✓", Font.BOLD, 42, Design.SUCCESS);
        JLabel confirmed = Design.createLabel("Order Confirmed!", Font.BOLD, 22, Design.NAVY);
        content.add(check);
        content.add(Box.createVerticalStrut(6));
        content.add(confirmed);
        content.add(Box.createVerticalStrut(4));
        content.add(receiptOrderNo);
        content.add(Box.createVerticalStrut(8));
        content.add(receiptMeta);
        content.add(Box.createVerticalStrut(14));
        content.add(receiptAmount);
        content.add(Box.createVerticalStrut(12));
        content.add(receiptLine);

        card.add(content, BorderLayout.CENTER);

        JButton orderMore = Design.createPrimaryButton("Order More", Design.ORANGE, Design.ORANGE_HOVER);
        orderMore.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderMore.addActionListener(e -> app.navigateTo(MobileApp.SCREEN_MENU));

        JButton viewProfile = Design.createPillButton("View Order History");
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
    }

    private void processCheckout() {
        Order order = app.getCurrentOrder();
        double total = order.computeTotal();
        String methodSummary;

        if (!useEWallet) {
            String raw = cashTenderedField.getText().trim();
            double tendered;
            try {
                tendered = raw.isEmpty() ? total : Double.parseDouble(raw);
            } catch (NumberFormatException ex) {
                payErrorLabel.setText("Enter a valid cash amount.");
                return;
            }
            CashPayment cash = new CashPayment(tendered);
            if (!cash.process(order)) {
                payErrorLabel.setText("Cash must be at least " + Design.formatPrice(total));
                return;
            }
            methodSummary = String.format("Cash (Change: %s)", Design.formatPrice(cash.getChange(order)));
        } else {
            String provider = (String) providerCombo.getSelectedItem();
            String ref = referenceField.getText().trim();
            if (ref.isEmpty()) {
                payErrorLabel.setText("Enter your " + provider + " reference number.");
                return;
            }
            EWalletPayment wallet = new EWalletPayment(provider, ref, total + 1000.0);
            if (!wallet.process(order)) {
                payErrorLabel.setText("E-Wallet payment validation failed.");
                return;
            }
            methodSummary = provider + " (Ref: " + ref + ")";
        }

        payErrorLabel.setText(" ");
        cashTenderedField.setText("");
        referenceField.setText("");

        ReceiptRecord rec = app.completeOrder(methodSummary);
        receiptOrderNo.setText("Order #" + rec.orderNo);
        receiptMeta.setText(rec.orderType + " • " + rec.itemCount + " items • " + rec.txnId);
        receiptAmount.setText(Design.formatPrice(rec.total));
        receiptLine.setText(rec.paymentMethod);
        viewCards.show(viewContainer, "RECEIPT");
    }

    public void refresh() {
        if (app.getCartItems().isEmpty()) {
            viewCards.show(viewContainer, "EMPTY");
            return;
        }

        orderTypeTag.setText("• " + app.getOrderType());
        totalValueLabel.setText(Design.formatPrice(app.getCartTotal()));
        payErrorLabel.setText(" ");

        itemsList.removeAll();
        for (Map.Entry<MenuItem, OrderItem> entry : app.getCartItems().entrySet()) {
            itemsList.add(buildCartItemRow(entry.getKey(), entry.getValue()));
            itemsList.add(Box.createVerticalStrut(8));
        }
        itemsList.revalidate();
        itemsList.repaint();
        viewCards.show(viewContainer, "CHECKOUT");
    }

    private JPanel buildCartItemRow(MenuItem item, OrderItem orderItem) {
        JPanel row = Design.createRoundedCard(new BorderLayout(10, 0), 16);
        row.setBorder(new EmptyBorder(10, 14, 14, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(Design.createLeftLabel(item.getName(), Font.BOLD, 14, Design.NAVY));
        info.add(Box.createVerticalStrut(3));
        info.add(Design.createLeftLabel(Design.formatPrice(orderItem.getSubtotal()), Font.BOLD, 13, Design.ORANGE));

        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 8));
        stepper.setOpaque(false);

        JButton minus = Design.createPillButton("-");
        minus.setBorder(new EmptyBorder(4, 10, 4, 10));
        minus.addActionListener(e -> {
            app.decrementItem(item);
            refresh();
        });

        JLabel qty = Design.createLabel(String.valueOf(orderItem.getQuantity()), Font.BOLD, 14, Design.NAVY);
        qty.setPreferredSize(new Dimension(22, 26));

        JButton plus = Design.createPillButton("+");
        plus.setBorder(new EmptyBorder(4, 10, 4, 10));
        plus.addActionListener(e -> {
            app.incrementItem(item);
            refresh();
        });

        stepper.add(minus);
        stepper.add(qty);
        stepper.add(plus);

        row.add(info, BorderLayout.CENTER);
        row.add(stepper, BorderLayout.EAST);
        return row;
    }
}
