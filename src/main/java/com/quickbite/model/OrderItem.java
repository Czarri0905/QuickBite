package com.quickbite.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class OrderItem {
    private int orderItemId;
    private int quantity;
    private MenuItem item;
    private String size;
    private String remarks;
    private BigDecimal unitPrice;
    private List<AddOn> addOns = new ArrayList<>();

    public OrderItem(MenuItem item, int quantity, String size, String remarks) {
        this.item = item;
        this.quantity = quantity;
        this.size = size;
        this.remarks = remarks;
        this.unitPrice = (item != null)
                ? money(BigDecimal.valueOf(item.getPrice()))
                : money(BigDecimal.ZERO);
    }

    private static BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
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

    public BigDecimal getSubtotal() {
        BigDecimal addonsTotal = BigDecimal.ZERO;
        for (AddOn addOn : addOns) {
            addonsTotal = addonsTotal.add(BigDecimal.valueOf(addOn.getPrice()));
        }
        return money(unitPrice.add(addonsTotal).multiply(BigDecimal.valueOf(quantity)));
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

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = money(unitPrice);
    }

    public BigDecimal getUnitPrice() {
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
