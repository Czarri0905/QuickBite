package com.quickbite.model;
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
        // Implement logic to generate a receipt for the transaction
        return "Transaction No: " + transactionNo + ", Date: " + dateTime + ", Total: " + total;
    }
}
