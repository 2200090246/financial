package com.finwell.testcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.finwell.dto.UserDashboardDTO;
import com.finwell.entity.Users;
import com.finwell.entity.WellnessScores;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.serviceimpl.AuthServiceImpl;
import com.finwell.serviceimpl.FinancialServiceImpl;
import com.finwell.serviceimpl.WellnessScoringServiceImpl;

class WellnessScoringServiceImplTest {
    private final WellnessScoringServiceImpl service = new WellnessScoringServiceImpl();
    private long userId;

    @AfterEach
    void tearDown() throws Exception {
        clean(userId);
    }

    @Test
    void calculateAndSaveScore_persistsExpectedComponents() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 50000.0);
        WellnessScores score = service.calculateAndSaveScore(userId);
        assertNotNull(score);
        assertTrue(score.getScoreId() > 0);
        assertEquals((short) 61, (short) score.getScore());
        assertEquals(4, scalar("SELECT count(*) FROM score_components WHERE score_id=?", score.getScoreId()));
        assertEquals(1, scalar("SELECT count(*) FROM wellness_scores WHERE score_id=?", score.getScoreId()));
        assertEquals(score.getScoreId(), service.getScoreHistory(userId).get(0).getScoreId());
    }

    @Test
    void calculateAndSaveScore_budgetExceededFlagsOverspendingRisk() throws Exception {
        userId = newUser().getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 50000.0);
        FinancialServiceImpl fin = new FinancialServiceImpl();
        int dining = category("DINING_OUT");
        Date today = Date.valueOf(LocalDate.now());
        fin.setBudget(userId, dining, today, 5000, null, null);
        fin.addTransaction(userId, dining, 8000, today, null, null);

        WellnessScores score = service.calculateAndSaveScore(userId);
        UserDashboardDTO dashboard = service.getUserDashboard(userId);
        assertTrue(dashboard.getRiskAlerts().stream().anyMatch(r -> "OVERSPENDING".equals(r.getRiskName())));
        assertEquals(1, scalar(
                "SELECT count(*) FROM identified_financial_risks ifr JOIN risk_types rt ON rt.risk_type_id=ifr.risk_type_id WHERE ifr.score_id=? AND rt.name='OVERSPENDING'",
                score.getScoreId()));
    }

    @Test
    void calculateAndSaveScore_highInterestDebtAndHighDtiFlagRisks() throws Exception {
        userId = newUser().getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 50000.0);
        new FinancialServiceImpl().addDebt(userId, "CREDIT_CARD", 200000, 24.0, 25000.0);

        service.calculateAndSaveScore(userId);
        UserDashboardDTO dashboard = service.getUserDashboard(userId);
        assertTrue(dashboard.getRiskAlerts().stream().anyMatch(r -> "HIGH_INTEREST_DEBT".equals(r.getRiskName())));
        assertTrue(dashboard.getRiskAlerts().stream().anyMatch(r -> "HIGH_DEBT_BURDEN".equals(r.getRiskName())));
    }

    @Test
    void calculateAndSaveScore_insuranceAndGoalsImprovePersistedScore() throws Exception {
        userId = newUser().getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 100000.0);
        FinancialServiceImpl fin = new FinancialServiceImpl();
        fin.addInsurancePolicy(userId, "HEALTH", 1000000, 15000, Date.valueOf("2030-12-31"));
        fin.addInsurancePolicy(userId, "LIFE", 11000000, 25000, Date.valueOf("2045-12-31"));
        long goal = fin.addGoal(userId, "RETIREMENT", 500000, Date.valueOf("2040-01-01"));
        fin.addSavings(userId, "GOAL", goal, 500000, Date.valueOf(LocalDate.now()));

        WellnessScores score = service.calculateAndSaveScore(userId);
        assertTrue(score.getScore() >= 90);
    }

    @Test
    void calculateAndSaveScore_zeroDebtPersistsDebtScoreHundred() throws Exception {
        userId = newUser().getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 60000.0);
        WellnessScores score = service.calculateAndSaveScore(userId);
        assertEquals(100, scalar(
                "SELECT component_score FROM score_components WHERE score_id=? AND component='DEBT_MANAGEMENT'",
                score.getScoreId()));
    }

    @Test
    void getScoreHistory_ordersLatestSnapshotFirst() throws Exception {
        userId = newUser().getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 50000.0);
        WellnessScores first = service.calculateAndSaveScore(userId);
        WellnessScores second = service.calculateAndSaveScore(userId);

        List<WellnessScores> history = service.getScoreHistory(userId);
        assertTrue(history.size() >= 2);
        assertEquals(second.getScoreId(), history.get(0).getScoreId());
        assertEquals(first.getScoreId(), history.get(1).getScoreId());
    }

    @Test
    void dashboard_readsActualScoreAndProfile() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        new AuthServiceImpl().saveUserProfile(userId, Date.valueOf("1995-01-01"), 50000.0);
        WellnessScores score = service.calculateAndSaveScore(userId);
        UserDashboardDTO dashboard = service.getUserDashboard(userId);
        assertNotNull(dashboard);
        assertEquals(userId, dashboard.getUserId());
        assertEquals(score.getScoreId(), dashboard.getLatestScore().getScoreId());
        assertEquals(4, dashboard.getScoreComponents().size());
    }

    @Test
    void emptyFinancialProfile_rejectsScore() throws Exception {
        Users u = newUser();
        userId = u.getUserId();
        assertThrows(ValidationException.class, () -> service.calculateAndSaveScore(userId));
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

    private static int category(String name) throws Exception {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("SELECT category_id FROM transaction_categories WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Missing seeded category " + name);
                return rs.getInt(1);
            }
        }
    }
}
