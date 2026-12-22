package com.quickbite.service;

import com.quickbite.config.AppConfig;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

public class EWalletPayment extends Payment {
    private static final Pattern REFERENCE_PATTERN = Pattern.compile("^[A-Za-z0-9]{6,20}$");

    private final String provider;
    private final String referenceNo;
    private final BigDecimal balance;

    public EWalletPayment(String provider, String referenceNo, BigDecimal balance) {
        this.provider = provider;
        this.referenceNo = referenceNo != null ? referenceNo.trim() : null;
        this.balance = balance != null ? money(balance) : null;
    }

    public EWalletPayment(String provider, String referenceNo) {
        this(provider, referenceNo, null);
    }

    public String getProvider() {
        return provider;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public static boolean isValidReferenceNo(String referenceNo) {
        return referenceNo != null && REFERENCE_PATTERN.matcher(referenceNo.trim()).matches();
    }

    @Override
    public boolean process(BigDecimal amount) {
        if (provider == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        boolean providerAccepted = isSupportedProvider(provider);
        boolean referenceValid = isValidReferenceNo(referenceNo);
        boolean sufficientBalance = balance == null || balance.compareTo(money(amount)) >= 0;

        return providerAccepted && referenceValid && sufficientBalance;
    }

    /** Checks whether a provider matches one configured in db.properties (app.ewallet_providers). */
    public static boolean isSupportedProvider(String provider) {
        if (provider == null || provider.isBlank()) {
            return false;
        }
        String trimmed = provider.trim();
        List<String> configured = AppConfig.getEWalletProviders();
        for (String allowed : configured) {
            if (allowed.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getReceiptLine(BigDecimal amount) {
        return "E-Wallet Payment - Provider: " + provider + ", Reference No: " + referenceNo;
    }
}
