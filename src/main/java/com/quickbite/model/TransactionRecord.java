package com.quickbite.model;
import com.quickbite.config.AppConfig;
import java.sql.Timestamp;

public class TransactionRecord {
    private String transactionNo;
    private Timestamp dateTime;
    private double total;

    public TransactionRecord(String transactionNo, Timestamp dateTime, double total) {
        this.transactionNo = transactionNo;
        this.dateTime = dateTime;
        this.total = total;
    }

    public String getTransactionNo() {
        return transactionNo;
    }

    public Timestamp getDateTime() {
        return dateTime;
    }

    public double getTotal() {
        return total;
    }

    public String generateReceipt() {
        return String.format("Transaction No: %s, Date: %s, Total: %s %.2f",
                transactionNo, dateTime, AppConfig.CURRENCY_CODE, total);
    }
}
