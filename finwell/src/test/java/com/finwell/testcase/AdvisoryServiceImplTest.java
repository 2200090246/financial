package com.finwell.testcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.finwell.daoimpl.ConsultationDAOImpl;
import com.finwell.dto.AdvisorQueueItemDTO;
import com.finwell.entity.ConsultationRequests;
import com.finwell.entity.Notifications;
import com.finwell.entity.Users;
import com.finwell.exception.AlreadyAcceptedException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.serviceimpl.AdminServiceImpl;
import com.finwell.serviceimpl.AdvisoryServiceImpl;
import com.finwell.serviceimpl.AuthServiceImpl;
import com.finwell.serviceimpl.FinancialServiceImpl;
import com.finwell.serviceimpl.WellnessScoringServiceImpl;

class AdvisoryServiceImplTest {
    private final AdvisoryServiceImpl service = new AdvisoryServiceImpl();
    private long userId, userId2, advisorId, advisorId2, actorId;

    @AfterEach
    void tearDown() throws Exception {
        clean(userId);
        clean(userId2);
        clean(advisorId);
        clean(advisorId2);
        clean(actorId);
    }

    private long consultation() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        return service.createConsultationRequest(userId, "GENERAL", "Need budgeting help");
    }

    private long createAdvisor(String spec) throws Exception {
        if (actorId <= 0) {
            actorId = newUser().getUserId();
        }
        Users advisor = new AdminServiceImpl().createAdvisor(actorId, "JUnit Advisor", email(), "9876543210",
                "secret123",
                "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(),
                spec);
        return advisor.getUserId();
    }

    @Test
    void createConsultationRequest_persistsRequest() throws Exception {
        long id = consultation();
        assertTrue(id > 0);
        ConsultationRequests req = new ConsultationDAOImpl().findById(id);
        assertNotNull(req);
        assertEquals(userId, req.getUserId());
        assertEquals("REQUESTED", req.getStatus());
    }

    @Test
    void getOpenRequestsForAdvisor_listsMatchingSpecialization() throws Exception {
        long reqId = consultation();
        advisorId = createAdvisor("GENERAL");
        List<AdvisorQueueItemDTO> open = service.getOpenRequestsForAdvisor(advisorId);
        assertTrue(open.stream().anyMatch(item -> item.getConsultationId() == reqId));
    }

    @Test
    void acceptRequest_preventsDoubleAcceptFromSecondAdvisor() throws Exception {
        long reqId = consultation();
        advisorId = createAdvisor("GENERAL");
        advisorId2 = createAdvisor("GENERAL");

        service.acceptRequest(advisorId, reqId);
        assertThrows(AlreadyAcceptedException.class, () -> service.acceptRequest(advisorId2, reqId));
    }

    @Test
    void getPrioritizedQueue_sortsLowestWellnessScoreFirst() throws Exception {
        userId = newUser().getUserId();
        userId2 = newUser().getUserId();
        advisorId = createAdvisor("GENERAL");

        AuthServiceImpl auth = new AuthServiceImpl();
        FinancialServiceImpl fin = new FinancialServiceImpl();
        WellnessScoringServiceImpl scoring = new WellnessScoringServiceImpl();

        // User 1: healthy profile (higher score)
        auth.saveUserProfile(userId, Date.valueOf("1995-01-01"), 100000.0);
        fin.addInsurancePolicy(userId, "HEALTH", 1000000, 15000, Date.valueOf("2030-12-31"));
        fin.addInsurancePolicy(userId, "LIFE", 11000000, 25000, Date.valueOf("2045-12-31"));
        scoring.calculateAndSaveScore(userId);

        // User 2: high debt, no insurance (lower score)
        auth.saveUserProfile(userId2, Date.valueOf("1995-01-01"), 50000.0);
        fin.addDebt(userId2, "CREDIT_CARD", 200000, 24.0, 25000.0);
        scoring.calculateAndSaveScore(userId2);

        long req1 = service.createConsultationRequest(userId, "GENERAL", "Healthy user query");
        long req2 = service.createConsultationRequest(userId2, "GENERAL", "High risk user query");
        service.acceptRequest(advisorId, req1);
        service.acceptRequest(advisorId, req2);

        List<AdvisorQueueItemDTO> queue = service.getPrioritizedQueue(advisorId);
        assertEquals(2, queue.size());
        assertEquals(req2, queue.get(0).getConsultationId());
        assertEquals(req1, queue.get(1).getConsultationId());
    }

    @Test
    void advisorWorkflow_persistsPlanItemAndFeedback() throws Exception {
        long id = consultation();
        advisorId = createAdvisor("GENERAL");
        service.acceptRequest(advisorId, id);
        assertEquals("ACCEPTED", new ConsultationDAOImpl().findById(id).getStatus());
        long plan = service.createActionPlan(advisorId, id, "Reduce spending");
        assertTrue(plan > 0);
        long item = service.addActionPlanItem(advisorId, plan, "Track expenses", Date.valueOf("2030-01-01"));
        assertTrue(service.getActionPlanItems(plan).stream().anyMatch(i -> i.getItemId() == item));
        service.updateActionPlanItemStatus(userId, item, "DONE");
        assertEquals("DONE", service.getActionPlanItems(plan).stream().filter(i -> i.getItemId() == item).findFirst()
                .orElseThrow().getStatus());
        service.completeConsultation(advisorId, id);
        service.submitFeedback(userId, id, (short) 5, "Helpful");
        ConsultationRequests done = new ConsultationDAOImpl().findById(id);
        assertEquals("COMPLETED", done.getStatus());
        assertEquals(Short.valueOf((short) 5), done.getFeedbackRating());
    }

    @Test
    void submitFeedback_rejectedBeforeCompletion() throws Exception {
        long id = consultation();
        advisorId = createAdvisor("GENERAL");
        service.acceptRequest(advisorId, id);
        assertThrows(ValidationException.class,
                () -> service.submitFeedback(userId, id, (short) 4, "Too early"));
    }

    @Test
    void broadcastToAssignedUsers_persistsNotificationForAllUniqueUsers() throws Exception {
        userId = newUser().getUserId();
        userId2 = newUser().getUserId();
        advisorId = createAdvisor("GENERAL");

        long req1 = service.createConsultationRequest(userId, "GENERAL", "Need help 1");
        long req2 = service.createConsultationRequest(userId2, "GENERAL", "Need help 2");
        service.acceptRequest(advisorId, req1);
        service.acceptRequest(advisorId, req2);

        int sent = service.broadcastToAssignedUsers(advisorId, "Weekly Tip", "Track discretionary expenses.");
        assertEquals(2, sent);
        assertTrue(service.getNotifications(userId, false).stream()
                .anyMatch(n -> "ADVISOR_BROADCAST".equals(n.getNotificationType()) && "Weekly Tip".equals(n.getTitle())));
        assertTrue(service.getNotifications(userId2, false).stream()
                .anyMatch(n -> "ADVISOR_BROADCAST".equals(n.getNotificationType()) && "Weekly Tip".equals(n.getTitle())));
    }

    @Test
    void getNotifications_marksUnreadAsReadInDatabase() throws Exception {
        userId = newUser().getUserId();
        actorId = newUser().getUserId();
        new AdminServiceImpl().sendAdminMessage(actorId, userId, "ADMIN_NOTICE", "Read Check", "Please read");

        List<Notifications> firstRead = service.getNotifications(userId, true);
        assertTrue(firstRead.stream().anyMatch(n -> "Read Check".equals(n.getTitle())));

        List<Notifications> secondRead = service.getNotifications(userId, false);
        assertTrue(secondRead.stream().filter(n -> "Read Check".equals(n.getTitle())).allMatch(Notifications::isRead));
    }

    @Test
    void invalidInputs_areRejected() throws Exception {
        assertThrows(ValidationException.class, () -> service.createConsultationRequest(1L, null, "Help"));
        assertThrows(ValidationException.class, () -> service.createConsultationRequest(1L, "CRYPTO", "Help"));
        assertThrows(ValidationException.class, () -> service.createConsultationRequest(1L, "GENERAL", " "));
        assertThrows(ValidationException.class, () -> service.createActionPlan(2L, 1L, ""));
        assertThrows(ValidationException.class, () -> service.addActionPlanItem(2L, 1L, " ", null));
        assertThrows(ValidationException.class, () -> service.updateActionPlanItemStatus(1L, 1L, "CANCELLED"));
        assertThrows(ValidationException.class, () -> service.submitFeedback(1L, 1L, (short) 0, "Bad"));
        assertThrows(ValidationException.class, () -> service.submitFeedback(1L, 1L, (short) 6, "Bad"));
        assertThrows(ValidationException.class, () -> service.broadcastToAssignedUsers(2L, "", "Body"));
    }

    private static String email() {
        return "junit_" + UUID.randomUUID().toString().replace("-", "") + "@finwell.test";
    }

    private static Users newUser() throws Exception {
        return new AuthServiceImpl().registerUser("JUnit User", email(), "9876543210", "secret123");
    }

    private static void delete(Connection c, String sql, long... ids) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < ids.length; i++) {
                ps.setLong(i + 1, ids[i]);
            }
            ps.executeUpdate();
        }
    }

    private static void clean(long id) throws Exception {
        if (id <= 0) {
            return;
        }
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                delete(c,
                        "DELETE FROM action_plans WHERE consultation_id IN (SELECT consultation_id FROM consultation_requests WHERE user_id = ? OR advisor_id = ?)",
                        id, id);
                delete(c, "DELETE FROM consultation_requests WHERE user_id = ? OR advisor_id = ?", id, id);
                delete(c, "DELETE FROM notifications WHERE recipient_user_id = ?", id);
                delete(c, "DELETE FROM notifications WHERE sender_user_id = ?", id);
                delete(c,
                        "DELETE FROM identified_financial_risks WHERE score_id IN (SELECT score_id FROM wellness_scores WHERE user_id = ?)",
                        id);
                delete(c, "DELETE FROM wellness_scores WHERE user_id = ?", id);
                delete(c, "DELETE FROM financial_transactions WHERE user_id = ?", id);
                delete(c, "DELETE FROM budgets WHERE user_id = ?", id);
                delete(c, "DELETE FROM savings WHERE user_id = ?", id);
                delete(c, "DELETE FROM financial_goals WHERE user_id = ?", id);
                delete(c, "DELETE FROM debts WHERE user_id = ?", id);
                delete(c, "DELETE FROM insurance_policies WHERE user_id = ?", id);
                delete(c, "DELETE FROM user_profiles WHERE user_id = ?", id);
                delete(c, "DELETE FROM company_profiles WHERE staff_id = ?", id);
                delete(c, "DELETE FROM audit_logs WHERE actor_user_id = ?", id);
                delete(c, "DELETE FROM users WHERE user_id = ?", id);
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }
}
