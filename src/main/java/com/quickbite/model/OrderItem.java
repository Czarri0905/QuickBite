package com.quickbite.model;
public class OrderItem {
    private int quantity;
    private MenuItem item;
    private String size;
    private String remarks;

    public OrderItem(MenuItem item, int quantity, String size, String remarks) {
        this.item = item;
        this.quantity = quantity;
        this.size = size;
        this.remarks = remarks;
    }

    public void setItem(MenuItem item) {
        this.item = item;
    }
    public MenuItem getItem() {
        return item;
    }
    public double getSubtotal() {
        // Implement logic to calculate the subtotal for the order item
        return item.getPrice() * quantity;
    }

    public int getQuantity() {
        return quantity;
    }
    
    public void updateQuantity(int qty) {
        // Implement logic to update the quantity of the order item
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
}
