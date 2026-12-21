package com.quickbite.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.quickbite.model.enums.OrderStatus;

public class Order {
    private int orderNo;
    private int userId;
    private String orderType;
    private List<OrderItem> items = new ArrayList<>();
    private OrderStatus status;
    private DiningTable table;

    public Order(int orderNo, String orderType) {
        this.orderNo = orderNo;
        this.orderType = orderType;
        this.status = OrderStatus.PENDING; // Initial status
    }

    /**
     * Adds an item to the order.
     *
     * @param orderItem The MenuItem to be added to the order.
     */
    public void addItem(OrderItem orderItem) {
        if (orderItem != null) {
            items.add(orderItem);
        }
    }

    /**
     * Removes an item from the order.
     *
     * @param orderItem The MenuItem to be removed from the order.
     */
    public void removeItem(OrderItem orderItem) {
        items.remove(orderItem);
    }

    /**
     * Computes the total amount for the order by summing up the subtotals of all order items
     * using exact BigDecimal currency math (HALF_UP to 2 decimal places).
     */
    public BigDecimal computeTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Advances the order status to the next stage in the order lifecycle.
     * The order progresses from PENDING -> PREPARING -> READY -> COMPLETED.
     * If the order is already completed, an IllegalStateException is thrown.
     */
    public void advanceStatus() {
        switch (status) {
        case PENDING:   status = OrderStatus.PREPARING; break;
        case PREPARING: status = OrderStatus.READY;     break;
        case READY:     status = OrderStatus.COMPLETED; break;
        default: throw new IllegalStateException("Order is already completed");
        }
    }

    /**
     * Checks out the order and generates a transaction record.
     *
     * @return A TransactionRecord containing the transaction details.
     */
    public TransactionRecord checkout() {
        return new TransactionRecord(
            "TXN" + orderNo,
            new Timestamp(System.currentTimeMillis()),
            computeTotal().doubleValue());
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items); // Return a copy to prevent external modification
    }

    public void setOrderNo(int orderNo) {
        this.orderNo = orderNo;
    }

    public int getOrderNo() {
        return orderNo;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setTable(DiningTable table) {
        this.table = table;
    }

    public DiningTable getTable() {
        return table;
    }
}
