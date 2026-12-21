package com.quickbite.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;

public abstract class Payment {
    private int paymentId;
    private BigDecimal amount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private Date paymentDate;

    public abstract boolean process(BigDecimal amount);

    public abstract String getReceiptLine(BigDecimal amount);

    protected static BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = money(amount);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }
}
