package com.quickbite.model;

import java.util.ArrayList;
import java.util.List;

public class OrderItem {
    private int orderItemId;
    private int quantity;
    private MenuItem item;
    private String size;
    private String remarks;
    private double unitPrice;
    private List<AddOn> addOns = new ArrayList<>();

    public OrderItem(MenuItem item, int quantity, String size, String remarks) {
        this.item = item;
        this.quantity = quantity;
        this.size = size;
        this.remarks = remarks;
        unitPrice = (item != null) ? item.getPrice() : 0.0; // Initialize unitPrice with the price of the MenuItem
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
        double addonsTotal = 0;
        for (AddOn addOn : addOns) {
            addonsTotal += addOn.getPrice();
        }
        return (unitPrice + addonsTotal) * quantity;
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

    public void addAddOn(AddOn addOn) {
        if (addOn != null) {
            addOns.add(addOn);
        }
    }

    public List<AddOn> getAddOns() {
        return addOns;
    }

    public boolean hasAddOn() {
        return !addOns.isEmpty();
    }
}
