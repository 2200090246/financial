package com.finwell.testcase;

import com.finwell.exception.ValidationException;
import com.finwell.service.FinancialService;
import com.finwell.serviceimpl.FinancialServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinancialServiceImplTest {

    private FinancialService financialService;

    @BeforeEach
    void setUp() {
        financialService = new FinancialServiceImpl();
    }

    @Test
    @DisplayName("addTransaction rejects zero or negative amount")
    void addTransaction_rejectsNonPositiveAmount() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> financialService.addTransaction(1L, 1, 0.0, null, null, null));
        assertEquals("VALIDATION_ERROR", ex.getErrorCode());

        assertThrows(ValidationException.class,
                () -> financialService.addTransaction(1L, 1, -250.0, null, null, null));
    }

    @Test
    @DisplayName("addTransaction rejects linking both debtId and policyId")
    void addTransaction_rejectsBothDebtAndPolicy() {
        assertThrows(ValidationException.class,
                () -> financialService.addTransaction(1L, 7, 5000.0, null, 1L, 2L));
    }

    @Test
    @DisplayName("addDebt rejects invalid debt type")
    void addDebt_rejectsInvalidType() {
        assertThrows(ValidationException.class,
                () -> financialService.addDebt(1L, "INVALID_LOAN", 100000, 10.0, 5000));
    }

    @Test
    @DisplayName("addDebt rejects non-positive original amount and negative rate/EMI")
    void addDebt_rejectsInvalidNumbers() {
        assertThrows(ValidationException.class,
                () -> financialService.addDebt(1L, "HOME_LOAN", 0, 9.0, 10000));
        assertThrows(ValidationException.class,
                () -> financialService.addDebt(1L, "HOME_LOAN", 500000, -2.0, 10000));
        assertThrows(ValidationException.class,
                () -> financialService.addDebt(1L, "HOME_LOAN", 500000, 9.0, -500));
    }

    @Test
    @DisplayName("addInsurancePolicy rejects invalid type and negative values")
    void addInsurancePolicy_rejectsInvalidInput() {
        assertThrows(ValidationException.class,
                () -> financialService.addInsurancePolicy(1L, "PET", 500000, 5000, null));
        assertThrows(ValidationException.class,
                () -> financialService.addInsurancePolicy(1L, "HEALTH", -100, 5000, null));
        assertThrows(ValidationException.class,
                () -> financialService.addInsurancePolicy(1L, "LIFE", 1000000, -100, null));
    }

    @Test
    @DisplayName("setBudget rejects negative planned amount and dual debt/policy link")
    void setBudget_rejectsInvalidInput() {
        assertThrows(ValidationException.class,
                () -> financialService.setBudget(1L, 4, null, -500.0, null, null));
        assertThrows(ValidationException.class,
                () -> financialService.setBudget(1L, 7, null, 5000.0, 1L, 2L));
    }

    @Test
    @DisplayName("addGoal rejects invalid goal type, non-positive target, and null date")
    void addGoal_rejectsInvalidInput() {
        Date future = Date.valueOf("2030-12-31");
        assertThrows(ValidationException.class,
                () -> financialService.addGoal(1L, "VACATION", 100000, future));
        assertThrows(ValidationException.class,
                () -> financialService.addGoal(1L, "HOME", 0, future));
        assertThrows(ValidationException.class,
                () -> financialService.addGoal(1L, "HOME", 1000000, null));
    }

    @Test
    @DisplayName("updateGoalStatus rejects invalid status")
    void updateGoalStatus_rejectsInvalidStatus() {
        assertThrows(ValidationException.class,
                () -> financialService.updateGoalStatus(1L, 1L, "PENDING"));
    }

    @Test
    @DisplayName("addSavings rejects removed EMERGENCY savings type")
    void addSavings_rejectsRemovedEmergencyType() {
        assertThrows(ValidationException.class,
                () -> financialService.addSavings(1L, "EMERGENCY", null, 5000, null));
    }

    @Test
    @DisplayName("addSavings enforces goalId rule for GOAL vs GENERAL savings")
    void addSavings_enforcesGoalLinkRule() {
        assertThrows(ValidationException.class,
                () -> financialService.addSavings(1L, "GOAL", null, 5000, null));
        assertThrows(ValidationException.class,
                () -> financialService.addSavings(1L, "GENERAL", 1L, 5000, null));
    }

    @Test
    @DisplayName("addSavings rejects zero amount")
    void addSavings_rejectsZeroAmount() {
        assertThrows(ValidationException.class,
                () -> financialService.addSavings(1L, "GENERAL", null, 0.0, null));
    }
}
