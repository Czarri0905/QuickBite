package com.quickbite.service;
import com.quickbite.model.Order;

public class EWalletPayment extends Payment {
    private String provider;
    private String referenceNo;
    private double balance;

    public EWalletPayment(String provider, String referenceNo, double balance) {
        this.provider = provider;
        this.referenceNo = referenceNo;
        this.balance = balance; //for class demonstration only
    }

    public EWalletPayment(String provider, String referenceNo) {
        this(provider, referenceNo, Double.MAX_VALUE);
    }

    public String getProvider() {
        return provider;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    @Override
    public boolean process(double amount) {
        if (provider == null || referenceNo == null) {
            return false;
        }
        boolean providerAccepted = provider.equalsIgnoreCase("Gcash")
                || provider.equalsIgnoreCase("Maya")
                || provider.equalsIgnoreCase("GrabPay");
        boolean referenceProvided = !referenceNo.trim().isEmpty();

        return providerAccepted && referenceProvided && balance >= amount;
    }
    @Override
    public String getReceiptLine(double amount) {
        // Implement logic to generate a receipt line for the e-wallet payment
        return "E-Wallet Payment - Provider: " + provider + ", Reference No: " + referenceNo;
    }
}
