package com.finwell.testcase;

import com.finwell.exception.ValidationException;
import com.finwell.service.AdminService;
import com.finwell.serviceimpl.AdminServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdminServiceImplTest {

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminServiceImpl();
    }

    @Test
    @DisplayName("createAdvisor rejects blank full name")
    void createAdvisor_rejectsBlankName() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, " ", "adv@finwell.com", "9876543210",
                        "pass123", "ADV001", "DEBT_MANAGEMENT"));
        assertEquals("VALIDATION_ERROR", ex.getErrorCode());
    }

    @Test
    @DisplayName("createAdvisor rejects invalid email")
    void createAdvisor_rejectsInvalidEmail() {
        assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, "Priya", "not-an-email", "9876543210",
                        "pass123", "ADV001", "DEBT_MANAGEMENT"));
    }

    @Test
    @DisplayName("createAdvisor rejects blank phone and short password")
    void createAdvisor_rejectsPhoneAndPassword() {
        assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, "Priya", "priya@finwell.com", "",
                        "pass123", "ADV001", "DEBT_MANAGEMENT"));
        assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, "Priya", "priya@finwell.com", "9876543210",
                        "123", "ADV001", "DEBT_MANAGEMENT"));
    }

    @Test
    @DisplayName("createAdvisor rejects blank employee code and invalid specialization")
    void createAdvisor_rejectsEmployeeCodeAndSpecialization() {
        assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, "Priya", "priya@finwell.com", "9876543210",
                        "pass123", "  ", "DEBT_MANAGEMENT"));
        assertThrows(ValidationException.class,
                () -> adminService.createAdvisor(1L, "Priya", "priya@finwell.com", "9876543210",
                        "pass123", "ADV001", "CRYPTO_EXPERT"));
    }

    @Test
    @DisplayName("updateAdvisorStatus rejects invalid or null status")
    void updateAdvisorStatus_rejectsInvalidStatus() {
        assertThrows(ValidationException.class,
                () -> adminService.updateAdvisorStatus(1L, 2L, "DELETED"));
        assertThrows(ValidationException.class,
                () -> adminService.updateAdvisorStatus(1L, 2L, null));
    }

    @Test
    @DisplayName("sendAdminMessage rejects invalid notification type")
    void sendAdminMessage_rejectsInvalidType() {
        assertThrows(ValidationException.class,
                () -> adminService.sendAdminMessage(1L, 2L, "ADVISOR_BROADCAST", "Title", "Body"));
    }

    @Test
    @DisplayName("sendAdminMessage rejects blank title or blank message")
    void sendAdminMessage_rejectsBlankTitleOrMessage() {
        assertThrows(ValidationException.class,
                () -> adminService.sendAdminMessage(1L, 2L, "ADMIN_WARNING", "", "Please improve"));
        assertThrows(ValidationException.class,
                () -> adminService.sendAdminMessage(1L, 2L, "ADMIN_NOTICE", "Notice", "   "));
    }
}
