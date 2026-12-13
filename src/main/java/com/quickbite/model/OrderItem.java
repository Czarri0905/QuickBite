package com.quickbite.model;
public class OrderItem {
    private int orderItemId;
    private int quantity;
    private MenuItem item;
    private String size;
    private String remarks;
    private double unitPrice;

    public OrderItem(MenuItem item, int quantity, String size, String remarks) {
        this.item = item;
        this.quantity = quantity;
        this.size = size;
        this.remarks = remarks;
        unitPrice = item.getPrice(); // Initialize unitPrice with the price of the MenuItem
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public void setItem(MenuItem item) {
        this.item = item;
    }
    public MenuItem getItem() {
        return item;
    }
    public double getSubtotal() {
        // Calculate the subtotal based on unit price and quantity
        return unitPrice * quantity;
    }

    public int getQuantity() {
        return quantity;
    }
    
    public void updateQuantity(int qty) {
        this.quantity = qty;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getSize() {
        return size;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}
