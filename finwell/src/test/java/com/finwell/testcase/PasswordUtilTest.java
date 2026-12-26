package com.finwell.testcase;

import com.finwell.service.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    @DisplayName("hashPassword returns 64-character SHA-256 hex digest")
    void hashPassword_returnsValidSha256Hex() {
        String hash = PasswordUtil.hashPassword("admin123");
        assertEquals(64, hash.length());
        assertTrue(hash.matches("^[0-9a-f]{64}$"));
    }

    @Test
    @DisplayName("hashPassword is deterministic for the same input")
    void hashPassword_isDeterministic() {
        assertEquals(
                PasswordUtil.hashPassword("FinWell@2026"),
                PasswordUtil.hashPassword("FinWell@2026"));
    }

    @Test
    @DisplayName("hashPassword produces different hashes for different inputs")
    void hashPassword_differsForDifferentInputs() {
        assertNotEquals(
                PasswordUtil.hashPassword("password1"),
                PasswordUtil.hashPassword("password2"));
    }

    @Test
    @DisplayName("matches returns true for right password and false for wrong password")
    void matches_verifiesCorrectly() {
        String hash = PasswordUtil.hashPassword("secret123");
        assertTrue(PasswordUtil.matches("secret123", hash));
        assertFalse(PasswordUtil.matches("wrong123", hash));
        assertFalse(PasswordUtil.matches(null, hash));
        assertFalse(PasswordUtil.matches("secret123", null));
    }

    @Test
    @DisplayName("hashPassword throws IllegalArgumentException for null or empty password")
    void hashPassword_rejectsBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
    }
}
