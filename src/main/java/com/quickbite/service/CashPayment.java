package com.quickbite.service;
import java.math.BigDecimal;

import com.quickbite.model.Order;

public class CashPayment extends Payment {
    private double amountTendered;

    public CashPayment(double amountTendered) {
        this.amountTendered = amountTendered;
    }

    public double getAmountTendered() {
        return amountTendered;
    }

    public BigDecimal getChange(double amount) {
        if(process(amount)) {
            return BigDecimal.valueOf(amountTendered - amount); // Return the change if payment is successful
        } else {
            throw new IllegalArgumentException("Insufficient amount tendered for the order total.");
        }
    }

    @Override
    public boolean process(double amount) {
        return amountTendered >= amount; // Payment is successful if the amount tendered is greater than or equal to the total amount due
    }

    @Override
    public String getReceiptLine(double amount) {
        // Implement logic to generate a receipt line for the cash payment
        return "Cash Payment - Amount Tendered: " + amountTendered + ", Change: " + getChange(amount);
    }
}
