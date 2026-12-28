package com.finwell.testcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.finwell.daoimpl.ConsultationDAOImpl;
import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.AuditLogs;
import com.finwell.entity.Users;
import com.finwell.exception.DuplicateResourceException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.serviceimpl.AdminServiceImpl;
import com.finwell.serviceimpl.AdvisoryServiceImpl;
import com.finwell.serviceimpl.AuthServiceImpl;

class AdminServiceImplTest {
    private final AdminServiceImpl service = new AdminServiceImpl();
    private long actorId, advisorId, recipientId;

    @AfterEach
    void tearDown() throws Exception {
        clean(advisorId);
        clean(recipientId);
        clean(actorId);
    }

    private Users advisor() throws Exception {
        Users actor = newUser();
        actorId = actor.getUserId();
        Users advisor = service.createAdvisor(actorId, "Priya Advisor", email(), "9876543210", "secret123",
                empCode(), "GENERAL");
        advisorId = advisor.getUserId();
        return advisor;
    }

    @Test
    void createAdvisor_persistsUserAndProfile() throws Exception {
        Users a = advisor();
        assertTrue(a.getUserId() > 0);
        Users db = new UserDAOImpl().findById(advisorId);
        assertEquals("ADVISOR", db.getRole());
        assertEquals("ACTIVE", db.getStatus());
        assertEquals("GENERAL", new UserDAOImpl().findCompanyProfile(advisorId).getSpecialization());
        assertEquals(1,
                scalar("SELECT count(*) FROM audit_logs WHERE actor_user_id=? AND action='ADVISOR_CREATED'", actorId));
    }

    @Test
    void createAdvisor_duplicateEmailRejectedByDatabase() throws Exception {
        Users first = advisor();
        assertThrows(DuplicateResourceException.class, () ->
                service.createAdvisor(actorId, "Duplicate Advisor", first.getEmail(), "9876543211",
                        "secret123", empCode(), "GENERAL"));
    }

    @Test
    void updateAdvisorStatus_persistsChange() throws Exception {
        advisor();
        service.updateAdvisorStatus(actorId, advisorId, "SUSPENDED");
        assertEquals("SUSPENDED", new UserDAOImpl().findById(advisorId).getStatus());
    }

    @Test
    void sendAdminMessage_persistsNotification() throws Exception {
        Users actor = newUser();
        actorId = actor.getUserId();
        Users recipient = newUser();
        recipientId = recipient.getUserId();
        service.sendAdminMessage(actorId, recipientId, "ADMIN_NOTICE", "JUnit Notice", "Test body");
        assertEquals(1, scalar("SELECT count(*) FROM notifications WHERE recipient_user_id=? AND title='JUnit Notice'",
                recipientId));
    }

    @Test
    void getAllAdvisorsWithStats_includesPersistedAdvisor() throws Exception {
        advisor();
        List<AdvisorStatsDTO> stats = service.getAllAdvisorsWithStats();
        assertTrue(stats.stream().anyMatch(s -> s.getAdvisorId() == advisorId && "GENERAL".equals(s.getSpecialization())));
    }

    @Test
    void getAllUsers_returnsPersistedUsers() throws Exception {
        advisor();
        List<Users> users = service.getAllUsers();
        assertTrue(users.stream().anyMatch(u -> u.getUserId() == actorId));
        assertTrue(users.stream().anyMatch(u -> u.getUserId() == advisorId));
    }

    @Test
    void getRecentAuditLogs_returnsPersistedAdvisorCreatedAction() throws Exception {
        advisor();
        List<AuditLogs> logs = service.getRecentAuditLogs(25);
        assertTrue(logs.stream().anyMatch(l ->
                l.getActorUserId() != null && l.getActorUserId() == actorId && "ADVISOR_CREATED".equals(l.getAction())));
    }

    @Test
    void deleteAdvisor_reopensUnreviewedRequestAndKeepsUserActive() throws Exception {
        advisor();
        Users customer = newUser();
        recipientId = customer.getUserId();

        AdvisoryServiceImpl advisory = new AdvisoryServiceImpl();
        long reqId = advisory.createConsultationRequest(recipientId, "GENERAL", "Need help");
        advisory.acceptRequest(advisorId, reqId);
        assertEquals(0, service.countProtectedConsultationsForAdvisor(advisorId));

        long deletedAdvisorId = advisorId;
        service.deleteAdvisor(actorId, deletedAdvisorId, false);
        advisorId = 0;

        assertEquals(null, new UserDAOImpl().findById(deletedAdvisorId));
        assertEquals("ACTIVE", new UserDAOImpl().findById(recipientId).getStatus());
        assertEquals("REQUESTED", new ConsultationDAOImpl().findById(reqId).getStatus());
        assertFalse(service.getAllAdvisorsWithStats().stream().anyMatch(s -> s.getAdvisorId() == deletedAdvisorId));
    }

    @Test
    void createAdvisor_rejectsInvalidInput() throws Exception {
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, " ", "a@b.com", "9876543210", "secret123", "A1", "GENERAL"));
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, "Priya", "bad", "9876543210", "secret123", "A1", "GENERAL"));
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, "Priya", "a@b.com", "", "secret123", "A1", "GENERAL"));
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, "Priya", "a@b.com", "9876543210", "123", "A1", "GENERAL"));
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, "Priya", "a@b.com", "9876543210", "secret123", " ", "GENERAL"));
        assertThrows(ValidationException.class,
                () -> service.createAdvisor(1L, "Priya", "a@b.com", "9876543210", "secret123", "A1", "CRYPTO"));
    }

    @Test
    void statusAndMessages_rejectInvalidInput() throws Exception {
        assertThrows(ValidationException.class, () -> service.updateAdvisorStatus(1L, 2L, "DELETED"));
        assertThrows(ValidationException.class, () -> service.updateAdvisorStatus(1L, 2L, null));
        assertThrows(ValidationException.class,
                () -> service.sendAdminMessage(1L, 2L, "ADVISOR_BROADCAST", "Title", "Body"));
        assertThrows(ValidationException.class, () -> service.sendAdminMessage(1L, 2L, "ADMIN_NOTICE", " ", "Body"));
        assertThrows(ValidationException.class, () -> service.sendAdminMessage(1L, 2L, "ADMIN_WARNING", "Title", " "));
    }

    private static String empCode() {
        return "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }

    private static String email() {
        return "junit_" + UUID.randomUUID().toString().replace("-", "") + "@finwell.test";
    }

    private static Users newUser() throws Exception {
        return new AuthServiceImpl().registerUser("JUnit User", email(), "9876543210", "secret123");
    }

    private static long scalar(String sql, long id) throws Exception {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getLong(1);
            }
        }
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
