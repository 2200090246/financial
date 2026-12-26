package com.finwell.testcase;

import com.finwell.exception.AuthenticationException;
import com.finwell.exception.ValidationException;
import com.finwell.service.AuthService;
import com.finwell.serviceimpl.AuthServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceImplTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl();
    }

    @Test
    @DisplayName("registerUser rejects blank or null full name")
    void registerUser_rejectsBlankName() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> authService.registerUser("   ", "rahul@test.com", "9876543210", "secret123"));
        assertEquals("VALIDATION_ERROR", ex.getErrorCode());

        assertThrows(ValidationException.class,
                () -> authService.registerUser(null, "rahul@test.com", "9876543210", "secret123"));
    }

    @Test
    @DisplayName("registerUser rejects invalid email without @")
    void registerUser_rejectsInvalidEmail() {
        assertThrows(ValidationException.class,
                () -> authService.registerUser("Rahul", "invalid-email", "9876543210", "secret123"));
        assertThrows(ValidationException.class,
                () -> authService.registerUser("Rahul", null, "9876543210", "secret123"));
    }

    @Test
    @DisplayName("registerUser rejects blank phone number")
    void registerUser_rejectsBlankPhone() {
        assertThrows(ValidationException.class,
                () -> authService.registerUser("Rahul", "rahul@test.com", "", "secret123"));
    }

    @Test
    @DisplayName("registerUser rejects passwords shorter than 6 characters")
    void registerUser_rejectsShortPassword() {
        assertThrows(ValidationException.class,
                () -> authService.registerUser("Rahul", "rahul@test.com", "9876543210", "12345"));
        assertThrows(ValidationException.class,
                () -> authService.registerUser("Rahul", "rahul@test.com", "9876543210", null));
    }

    @Test
    @DisplayName("login rejects null email or null password")
    void login_rejectsNullCredentials() {
        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authService.login(null, "secret123"));
        assertEquals("AUTH_ERROR", ex.getErrorCode());

        assertThrows(AuthenticationException.class,
                () -> authService.login("rahul@test.com", null));
    }

    @Test
    @DisplayName("saveUserProfile rejects null date of birth")
    void saveUserProfile_rejectsNullDob() {
        assertThrows(ValidationException.class,
                () -> authService.saveUserProfile(1L, null, 50000.0));
    }

    @Test
    @DisplayName("saveUserProfile rejects negative declared monthly income")
    void saveUserProfile_rejectsNegativeIncome() {
        assertThrows(ValidationException.class,
                () -> authService.saveUserProfile(1L, Date.valueOf("1998-05-10"), -1000.0));
    }

    @Test
    @DisplayName("changePassword rejects empty current password")
    void changePassword_rejectsEmptyCurrentPassword() {
        assertThrows(ValidationException.class,
                () -> authService.changePassword(1L, "", "newPass1", "newPass1"));
    }

    @Test
    @DisplayName("changePassword rejects short new password")
    void changePassword_rejectsShortNewPassword() {
        assertThrows(ValidationException.class,
                () -> authService.changePassword(1L, "oldPass1", "123", "123"));
    }

    @Test
    @DisplayName("changePassword rejects mismatched confirm password")
    void changePassword_rejectsConfirmMismatch() {
        assertThrows(ValidationException.class,
                () -> authService.changePassword(1L, "oldPass1", "newPass1", "different1"));
    }

    @Test
    @DisplayName("changePassword rejects new password identical to current password")
    void changePassword_rejectsSameAsOldPassword() {
        assertThrows(ValidationException.class,
                () -> authService.changePassword(1L, "samePass1", "samePass1", "samePass1"));
    }
}
