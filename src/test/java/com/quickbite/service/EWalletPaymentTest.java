package com.quickbite.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EWalletPaymentTest {

    @Test
    void acceptsValidProviderAndReferenceNumber() {
        EWalletPayment gcash = new EWalletPayment("GCash", "GC12345678");
        assertTrue(gcash.process(new BigDecimal("149.00")));

        EWalletPayment maya = new EWalletPayment("Maya", "MAYA998877");
        assertTrue(maya.process(new BigDecimal("55.50")));

        EWalletPayment grab = new EWalletPayment("GrabPay", "GP20261221");
        assertTrue(grab.process(new BigDecimal("200.00")));
    }

    @Test
    void rejectsInvalidReferenceFormats() {
        assertFalse(EWalletPayment.isValidReferenceNo(null));
        assertFalse(EWalletPayment.isValidReferenceNo(""));
        assertFalse(EWalletPayment.isValidReferenceNo("   "));
        assertFalse(EWalletPayment.isValidReferenceNo("12345")); // too short (< 6)
        assertFalse(EWalletPayment.isValidReferenceNo("ABC-12345")); // non-alphanumeric
        assertFalse(EWalletPayment.isValidReferenceNo("123456789012345678901")); // too long (> 20)

        EWalletPayment payment = new EWalletPayment("GCash", "123");
        assertFalse(payment.process(new BigDecimal("50.00")));
    }

    @Test
    void rejectsUnsupportedProvider() {
        EWalletPayment payment = new EWalletPayment("UnknownPay", "REF123456");
        assertFalse(payment.process(new BigDecimal("100.00")));
    }

    @Test
    void checksBalanceOnlyWhenExplicitlyProvided() {
        EWalletPayment enough = new EWalletPayment("GCash", "REF123456", new BigDecimal("200.00"));
        assertTrue(enough.process(new BigDecimal("150.00")));

        EWalletPayment insufficient = new EWalletPayment("GCash", "REF123456", new BigDecimal("100.00"));
        assertFalse(insufficient.process(new BigDecimal("150.00")));

        EWalletPayment noBalanceLimit = new EWalletPayment("GCash", "REF123456");
        assertNull(noBalanceLimit.getBalance());
        assertTrue(noBalanceLimit.process(new BigDecimal("9999.00")));
    }
}
