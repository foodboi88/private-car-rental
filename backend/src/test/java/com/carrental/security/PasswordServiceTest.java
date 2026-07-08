package com.carrental.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private PasswordService passwordService;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
    }

    @Test
    void should_encodePasswordSuccessfully_when_rawPasswordGiven() {
        String raw = "MySecurePassword123!";
        String encoded = passwordService.encode(raw);
        
        assertNotNull(encoded, "Encoded password should not be null");
        assertNotEquals(raw, encoded, "Encoded password should be hashed, not raw text");
        assertTrue(encoded.startsWith("$2a$12$"), "Should use BCrypt with cost factor 12");
    }

    @Test
    void should_returnTrue_when_rawPasswordMatchesEncodedHash() {
        String raw = "SuperAdmin123!";
        String encoded = passwordService.encode(raw);
        
        boolean matches = passwordService.matches(raw, encoded);
        assertTrue(matches, "PasswordService should identify matching passwords");
    }

    @Test
    void should_returnFalse_when_passwordDoesNotMatchHash() {
        String raw = "SuperAdmin123!";
        String encoded = passwordService.encode(raw);
        
        boolean matches = passwordService.matches("WrongPassword123!", encoded);
        assertFalse(matches, "PasswordService should reject non-matching passwords");
    }
}
