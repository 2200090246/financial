package com.finwell.testcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.Users;
import com.finwell.exception.AuthenticationException;
import com.finwell.exception.DuplicateResourceException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.PasswordUtil;
import com.finwell.serviceimpl.AdminServiceImpl;
import com.finwell.serviceimpl.AuthServiceImpl;

class AuthServiceImplTest {
    private final AuthServiceImpl service = new AuthServiceImpl();
    private long userId, advisorId;

    @AfterEach
    void tearDown() throws Exception {
        clean(advisorId);
        clean(userId);
    }

    @Test
    void registerUser_persistsRealUser() throws Exception {
        String mail = email();
        Users u = service.registerUser(" Mahesh ", mail, "9876543210", "secret123");
        userId = u.getUserId();
        assertTrue(userId > 0);
        Users db = new UserDAOImpl().findById(userId);
        assertNotNull(db);
        assertEquals("Mahesh", db.getFullName());
        assertEquals(mail, db.getEmail());
        assertEquals("USER", db.getRole());
        assertEquals("ACTIVE", db.getStatus());
        assertTrue(PasswordUtil.matches("secret123", db.getPasswordHash()));
        assertEquals(1,
                scalar("SELECT count(*) FROM audit_logs WHERE actor_user_id=? AND action='USER_REGISTERED'", userId));
    }

    @Test
    void registerUser_duplicateEmailRejectedByDatabase() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        assertThrows(DuplicateResourceException.class,
                () -> service.registerUser("Second User", u.getEmail(), "9876543211", "secret123"));
    }

    @Test
    void login_profileAndPassword_workWithDatabase() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        assertEquals(userId, service.login(u.getEmail(), "secret123").getUserId());
        service.saveUserProfile(userId, Date.valueOf("1998-05-10"), 55000.0);
        assertEquals(55000.0, service.getUserProfile(userId).getMonthlyIncomeDeclared());
        service.changePassword(userId, "secret123", "newPass456", "newPass456");
        assertEquals(userId, service.login(u.getEmail(), "newPass456").getUserId());
        assertThrows(AuthenticationException.class, () -> service.login(u.getEmail(), "secret123"));
    }

    @Test
    void login_suspendedAccountRejectedFromDatabase() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        new UserDAOImpl().updateUserStatus(userId, "SUSPENDED");
        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> service.login(u.getEmail(), "secret123"));
        assertEquals("ACCOUNT_DISABLED", ex.getErrorCode());
    }

    @Test
    void saveUserProfile_updatesExistingRecordInDatabase() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        service.saveUserProfile(userId, Date.valueOf("1998-05-10"), 40000.0);
        service.saveUserProfile(userId, Date.valueOf("1998-05-10"), 75000.0);
        assertEquals(75000.0, service.getUserProfile(userId).getMonthlyIncomeDeclared());
    }

    @Test
    void getCompanyProfile_readsPersistedAdvisorProfile() throws Exception {
        Users actor = newUser();
        userId = actor.getUserId();
        String code = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        Users adv = new AdminServiceImpl().createAdvisor(userId, "Adv Profile", email(), "9876543210",
                "secret123", code, "DEBT_MANAGEMENT");
        advisorId = adv.getUserId();

        CompanyProfiles cp = service.getCompanyProfile(advisorId);
        assertNotNull(cp);
        assertEquals(code, cp.getEmployeeCode());
        assertEquals("DEBT_MANAGEMENT", cp.getSpecialization());
    }

    @Test
    void registerUser_rejectsInvalidInput() throws Exception {
        assertThrows(ValidationException.class, () -> service.registerUser(" ", "a@b.com", "9876543210", "secret123"));
        assertThrows(ValidationException.class, () -> service.registerUser("A", "bad", "9876543210", "secret123"));
        assertThrows(ValidationException.class, () -> service.registerUser("A", "a@b.com", "", "secret123"));
        assertThrows(ValidationException.class, () -> service.registerUser("A", "a@b.com", "9876543210", "123"));
    }

    @Test
    void login_rejectsNullCredentials() throws Exception {
        assertThrows(AuthenticationException.class, () -> service.login(null, "secret123"));
        assertThrows(AuthenticationException.class, () -> service.login("a@b.com", null));
    }

    @Test
    void profileAndPassword_rejectInvalidInput() throws Exception {
        assertThrows(ValidationException.class, () -> service.saveUserProfile(1L, null, 100.0));
        assertThrows(ValidationException.class, () -> service.saveUserProfile(1L, Date.valueOf("1998-05-10"), -1.0));
        assertThrows(ValidationException.class, () -> service.changePassword(1L, "", "newPass1", "newPass1"));
        assertThrows(ValidationException.class, () -> service.changePassword(1L, "oldPass1", "123", "123"));
        assertThrows(ValidationException.class, () -> service.changePassword(1L, "oldPass1", "newPass1", "different"));
        assertThrows(ValidationException.class,
                () -> service.changePassword(1L, "samePass1", "samePass1", "samePass1"));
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
