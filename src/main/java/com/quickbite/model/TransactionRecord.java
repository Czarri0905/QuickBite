package com.quickbite.model;
import java.sql.Date;

public class TransactionRecord {
    private String transactionNo;
    private Date dateTime;
    private double total;

    public TransactionRecord(String transactionNo, Date dateTime, double total) {
        this.transactionNo = transactionNo;
        this.dateTime = dateTime;
        this.total = total;
    }

    public String getTransactionNo() {
        return transactionNo;
    }

    public Date getDateTime() {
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
