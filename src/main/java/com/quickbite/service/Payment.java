package com.quickbite.service;
import java.sql.Date;

import com.quickbite.model.Order;

public abstract class Payment {
    private int paymentId;
    private double amount;
    private Date paymentDate;

    public abstract boolean process(double amount);
    
    public abstract String getReceiptLine(double amount);

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }
}
