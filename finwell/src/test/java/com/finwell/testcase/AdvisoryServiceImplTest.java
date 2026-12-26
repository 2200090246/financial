package com.finwell.testcase;

import com.finwell.exception.ValidationException;
import com.finwell.service.AdvisoryService;
import com.finwell.serviceimpl.AdvisoryServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdvisoryServiceImplTest {

    private AdvisoryService advisoryService;

    @BeforeEach
    void setUp() {
        advisoryService = new AdvisoryServiceImpl();
    }

    @Test
    @DisplayName("VALID_SPECIALIZATIONS contains all 7 supported specializations")
    void validSpecializations_containsExpectedValues() {
        assertEquals(7, AdvisoryService.VALID_SPECIALIZATIONS.size());
        assertTrue(AdvisoryService.VALID_SPECIALIZATIONS.contains("DEBT_MANAGEMENT"));
        assertTrue(AdvisoryService.VALID_SPECIALIZATIONS.contains("INSURANCE"));
        assertTrue(AdvisoryService.VALID_SPECIALIZATIONS.contains("GENERAL"));
    }

    @Test
    @DisplayName("createConsultationRequest rejects null or invalid specialization")
    void createConsultationRequest_rejectsInvalidSpecialization() {
        assertThrows(ValidationException.class,
                () -> advisoryService.createConsultationRequest(1L, null, "Need help"));
        assertThrows(ValidationException.class,
                () -> advisoryService.createConsultationRequest(1L, "CRYPTO", "Need help"));
    }

    @Test
    @DisplayName("createConsultationRequest rejects blank description")
    void createConsultationRequest_rejectsBlankDescription() {
        assertThrows(ValidationException.class,
                () -> advisoryService.createConsultationRequest(1L, "DEBT_MANAGEMENT", "   "));
    }

    @Test
    @DisplayName("createActionPlan rejects blank recommendations")
    void createActionPlan_rejectsBlankRecommendations() {
        assertThrows(ValidationException.class,
                () -> advisoryService.createActionPlan(2L, 1L, ""));
        assertThrows(ValidationException.class,
                () -> advisoryService.createActionPlan(2L, 1L, null));
    }

    @Test
    @DisplayName("addActionPlanItem rejects blank description")
    void addActionPlanItem_rejectsBlankDescription() {
        assertThrows(ValidationException.class,
                () -> advisoryService.addActionPlanItem(2L, 1L, "  ", null));
    }

    @Test
    @DisplayName("updateActionPlanItemStatus rejects invalid status")
    void updateActionPlanItemStatus_rejectsInvalidStatus() {
        assertThrows(ValidationException.class,
                () -> advisoryService.updateActionPlanItemStatus(1L, 1L, "CANCELLED"));
    }

    @Test
    @DisplayName("submitFeedback rejects rating outside 1 to 5")
    void submitFeedback_rejectsOutOfRangeRating() {
        assertThrows(ValidationException.class,
                () -> advisoryService.submitFeedback(1L, 1L, (short) 0, "Bad"));
        assertThrows(ValidationException.class,
                () -> advisoryService.submitFeedback(1L, 1L, (short) 6, "Too high"));
    }

    @Test
    @DisplayName("broadcastToAssignedUsers rejects blank title or blank message")
    void broadcastToAssignedUsers_rejectsBlankInputs() {
        assertThrows(ValidationException.class,
                () -> advisoryService.broadcastToAssignedUsers(2L, "", "Tip message"));
        assertThrows(ValidationException.class,
                () -> advisoryService.broadcastToAssignedUsers(2L, "Monthly Tip", "  "));
    }
}
