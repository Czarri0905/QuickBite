package com.quickbite.service;

import com.quickbite.config.AppConfig;
import java.math.BigDecimal;

public class CashPayment extends Payment {
    private final BigDecimal amountTendered;

    public CashPayment(BigDecimal amountTendered) {
        this.amountTendered = money(amountTendered);
    }

    public BigDecimal getAmountTendered() {
        return amountTendered;
    }

    public BigDecimal getChange(BigDecimal amount) {
        if (!process(amount)) {
            throw new IllegalArgumentException("Insufficient amount tendered for the order total.");
        }
        return money(amountTendered.subtract(money(amount)));
    }

    @Override
    public boolean process(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return amountTendered.compareTo(money(amount)) >= 0;
    }

    @Override
    public String getReceiptLine(BigDecimal amount) {
        return "Cash Payment - Amount Tendered: " + AppConfig.CURRENCY_CODE + " " + amountTendered
                + ", Change: " + AppConfig.CURRENCY_CODE + " " + getChange(amount);
    }
}
