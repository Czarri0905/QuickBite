package com.quickbite.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashProducesSaltedPbkdf2Format() {
        String hash = PasswordHasher.hash("SecurePass1");
        assertTrue(PasswordHasher.isHashed(hash));
        assertEquals(3, hash.split(":").length);
        assertNotEquals("SecurePass1", hash);
    }

    @Test
    void hashUsesUniqueRandomSaltEachTime() {
        String first = PasswordHasher.hash("SamePassword123");
        String second = PasswordHasher.hash("SamePassword123");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.verify("SamePassword123", first));
        assertTrue(PasswordHasher.verify("SamePassword123", second));
    }

    @Test
    void verifyRejectsWrongOrInvalidInputs() {
        String hash = PasswordHasher.hash("CorrectHorse99");
        assertFalse(PasswordHasher.verify("WrongPassword", hash));
        assertFalse(PasswordHasher.verify(null, hash));
        assertFalse(PasswordHasher.verify("CorrectHorse99", null));
        assertFalse(PasswordHasher.verify("CorrectHorse99", "plaintext"));
        assertFalse(PasswordHasher.verify("CorrectHorse99", "bad:format:here"));
    }

    @Test
    void hashRejectsBlankPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("   "));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
