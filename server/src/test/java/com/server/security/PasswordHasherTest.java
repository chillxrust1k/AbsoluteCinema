package com.server.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashIsNotPlainTextAndMatches() {
        String hash = PasswordHasher.hash("secret");
        assertNotEquals("secret", hash);
        assertTrue(PasswordHasher.isHashed(hash));
        assertTrue(PasswordHasher.matches("secret", hash));
        assertFalse(PasswordHasher.matches("Secret", hash));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("secret"), PasswordHasher.hash("secret"));
    }

    @Test
    void legacyPlainPasswordsStillWork() {
        assertFalse(PasswordHasher.isHashed("qwerty"));
        assertTrue(PasswordHasher.matches("qwerty", "qwerty"));
        assertFalse(PasswordHasher.matches("qwerty1", "qwerty"));
    }

    @Test
    void nullsNeverMatch() {
        assertFalse(PasswordHasher.matches(null, "x"));
        assertFalse(PasswordHasher.matches("x", null));
    }
}
