package com.finwell.testcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.Users;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.serviceimpl.AuthServiceImpl;
import com.finwell.serviceimpl.FinancialServiceImpl;

class FinancialServiceImplTest {
    private final FinancialServiceImpl service = new FinancialServiceImpl();
    private long userId;

    @AfterEach
    void tearDown() throws Exception {
        clean(userId);
    }

    private void setupUser() throws Exception {
        userId = newUser().getUserId();
    }

    @Test
    void getCategories_readsSeededCategoriesFromDatabase() throws Exception {
        assertTrue(service.getCategories().size() >= 17);
    }

    @Test
    void transactionDebtAndPolicy_arePersisted() throws Exception {
        setupUser();
        int cat = category("SALARY");
        long tx = service.addTransaction(userId, cat, 50000.0, Date.valueOf("2026-12-01"), null, null);
        assertTrue(service.getTransactions(userId).stream()
                .anyMatch(t -> t.getTransactionId() == tx && t.getAmount() == 50000.0));
        long debt = service.addDebt(userId, "HOME_LOAN", 500000, 9, 10000);
        assertTrue(service.getDebts(userId).stream().anyMatch(d -> d.getDebtId() == debt));
        long policy = service.addInsurancePolicy(userId, "HEALTH", 500000, 12000, Date.valueOf("2030-12-31"));
        assertTrue(service.getPolicies(userId).stream().anyMatch(p -> p.getPolicyId() == policy));
    }

    @Test
    void customLabel_persistsForOtherTransactionDebtPolicyAndGoal() throws Exception {
        setupUser();
        int otherInc = category("OTHER_INCOME");
        long tx = service.addTransaction(userId, otherInc, 12000.0, Date.valueOf("2026-12-05"), null, null, "Freelance");
        assertTrue(service.getTransactions(userId).stream()
                .anyMatch(t -> t.getTransactionId() == tx && "Freelance".equals(t.getCustomLabel())));

        long debt = service.addDebt(userId, "OTHER", 100000, 10.5, 5000, "Gold Loan");
        assertTrue(service.getDebts(userId).stream()
                .anyMatch(d -> d.getDebtId() == debt && "Gold Loan".equals(d.getCustomLabel())));

        long policy = service.addInsurancePolicy(userId, "OTHER", 200000, 4000, Date.valueOf("2030-01-01"), "Cyber Cover");
        assertTrue(service.getPolicies(userId).stream()
                .anyMatch(p -> p.getPolicyId() == policy && "Cyber Cover".equals(p.getCustomLabel())));

        long goal = service.addGoal(userId, "OTHER", 300000, Date.valueOf("2031-01-01"), "Startup Capital");
        assertTrue(service.getGoalProgress(userId).stream()
                .anyMatch(g -> g.getGoalId() == goal && "Startup Capital".equals(g.getCustomLabel())));
    }

    @Test
    void budgetGoalAndSavings_arePersisted() throws Exception {
        setupUser();
        int cat = category("GROCERIES");
        long budget = service.setBudget(userId, cat, Date.valueOf("2026-12-15"), 8000, null, null);
        assertTrue(service.getBudgets(userId).stream()
                .anyMatch(b -> b.getBudgetId() == budget && b.getPlannedAmount() == 8000));
        long goal = service.addGoal(userId, "HOME", 1000000, Date.valueOf("2032-12-31"));
        long saving = service.addSavings(userId, "GOAL", goal, 200000, Date.valueOf("2026-12-01"));
        assertTrue(saving > 0);
        GoalProgressDTO progress = service.getGoalProgress(userId).stream().filter(g -> g.getGoalId() == goal)
                .findFirst().orElseThrow();
        assertEquals(20.0, progress.getProgressPercent());
        service.updateGoalStatus(userId, goal, "ACHIEVED");
        assertEquals("ACHIEVED", service.getGoalProgress(userId).stream().filter(g -> g.getGoalId() == goal).findFirst()
                .orElseThrow().getStatus());
    }

    @Test
    void setBudget_upsertsSameMonthAndCategory() throws Exception {
        setupUser();
        int cat = category("GROCERIES");
        service.setBudget(userId, cat, Date.valueOf("2026-12-02"), 5000, null, null);
        service.setBudget(userId, cat, Date.valueOf("2026-12-20"), 9500, null, null);
        assertEquals(1, service.getBudgets(userId).size());
        assertEquals(9500.0, service.getBudgets(userId).get(0).getPlannedAmount());
    }

    @Test
    void budgetExceededExpense_persistsSystemNotification() throws Exception {
        setupUser();
        int dining = category("DINING_OUT");
        Date today = Date.valueOf(LocalDate.now());
        service.setBudget(userId, dining, today, 2000, null, null);
        service.addTransaction(userId, dining, 3500, today, null, null);
        assertEquals(1, scalar(
                "SELECT count(*) FROM notifications WHERE recipient_user_id=? AND notification_type='SYSTEM' AND title='Budget Exceeded'",
                userId));
    }

    @Test
    void generalSavings_persistsWithoutGoalLink() throws Exception {
        setupUser();
        long savingId = service.addSavings(userId, "GENERAL", null, 7500, Date.valueOf("2026-12-10"));
        assertTrue(savingId > 0);
        assertEquals(1, scalar(
                "SELECT count(*) FROM savings WHERE user_id=? AND savings_type='GENERAL' AND goal_id IS NULL",
                userId));
    }

    @Test
    void otherWithoutCustomLabel_isRejected() throws Exception {
        setupUser();
        int otherExp = category("OTHER_EXPENSE");
        assertThrows(ValidationException.class,
                () -> service.addTransaction(userId, otherExp, 500, Date.valueOf("2026-12-01"), null, null, " "));
        assertThrows(ValidationException.class, () -> service.addDebt(userId, "OTHER", 10000, 10, 1000, ""));
        assertThrows(ValidationException.class,
                () -> service.addInsurancePolicy(userId, "OTHER", 50000, 2000, Date.valueOf("2030-01-01"), " "));
        assertThrows(ValidationException.class,
                () -> service.addGoal(userId, "OTHER", 25000, Date.valueOf("2030-01-01"), null));
    }

    @Test
    void invalidFinancialInputs_areRejected() throws Exception {
        assertThrows(ValidationException.class, () -> service.addTransaction(1L, 1, 0, null, null, null));
        assertThrows(ValidationException.class, () -> service.addTransaction(1L, 1, 100, null, 1L, 2L));
        assertThrows(ValidationException.class, () -> service.addDebt(1L, "INVALID", 100, 9, 10));
        assertThrows(ValidationException.class, () -> service.addDebt(1L, "HOME_LOAN", 0, 9, 10));
        assertThrows(ValidationException.class, () -> service.addInsurancePolicy(1L, "PET", 500, 50, null));
        assertThrows(ValidationException.class, () -> service.setBudget(1L, 4, null, -1, null, null));
        assertThrows(ValidationException.class, () -> service.addGoal(1L, "VACATION", 100, Date.valueOf("2030-01-01")));
        assertThrows(ValidationException.class, () -> service.addGoal(1L, "HOME", 100, null));
        assertThrows(ValidationException.class, () -> service.updateGoalStatus(1L, 1L, "PENDING"));
        assertThrows(ValidationException.class, () -> service.addSavings(1L, "EMERGENCY", null, 500, null));
        assertThrows(ValidationException.class, () -> service.addSavings(1L, "GOAL", null, 500, null));
        assertThrows(ValidationException.class, () -> service.addSavings(1L, "GENERAL", 1L, 500, null));
        assertThrows(ValidationException.class, () -> service.addSavings(1L, "GENERAL", null, 0, null));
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
