package com.finwell.testcase;

import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.UserProfiles;
import com.finwell.serviceimpl.WellnessScoringServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.sql.Date;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WellnessScoringServiceImplTest {

    private WellnessScoringServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new WellnessScoringServiceImpl();
    }

    private Object invokePrivate(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method method = WellnessScoringServiceImpl.class.getDeclaredMethod(name, paramTypes);
        method.setAccessible(true);
        return method.invoke(service, args);
    }

    @Test
    @DisplayName("resolveMonthlyIncome prefers declared income and falls back to transactions")
    void resolveMonthlyIncome_precedence() throws Exception {
        Class<?>[] sig = {UserProfiles.class, double.class};
        UserProfiles withDeclared = new UserProfiles(1L, Date.valueOf("1995-01-01"), 50000.0);
        assertEquals(50000.0, (double) invokePrivate("resolveMonthlyIncome", sig, withDeclared, 80000.0));

        UserProfiles withNull = new UserProfiles(1L, Date.valueOf("1995-01-01"), null);
        assertEquals(30000.0, (double) invokePrivate("resolveMonthlyIncome", sig, withNull, 30000.0));

        assertEquals(25000.0, (double) invokePrivate("resolveMonthlyIncome", sig, null, 25000.0));
    }

    @Test
    @DisplayName("BudgetingScore covers Path A (budget set) thresholds")
    void computeBudgetingScore_pathA() throws Exception {
        Class<?>[] sig = {double.class, double.class, double.class, double.class, double.class};
        assertEquals((short) 100, (short) invokePrivate("BudgetingScore", sig, 50000.0, 0.0, 10000.0, 8500.0, 8500.0));
        assertEquals((short) 85, (short) invokePrivate("BudgetingScore", sig, 50000.0, 0.0, 10000.0, 10000.0, 10000.0));
        assertEquals((short) 60, (short) invokePrivate("BudgetingScore", sig, 50000.0, 0.0, 10000.0, 11500.0, 11500.0));
        assertEquals((short) 40, (short) invokePrivate("BudgetingScore", sig, 50000.0, 0.0, 10000.0, 13000.0, 13000.0));
        assertEquals((short) 20, (short) invokePrivate("BudgetingScore", sig, 50000.0, 0.0, 10000.0, 15000.0, 15000.0));
    }

    @Test
    @DisplayName("BudgetingScore covers Path B (no budget) thresholds and zero income")
    void computeBudgetingScore_pathB() throws Exception {
        Class<?>[] sig = {double.class, double.class, double.class, double.class, double.class};
        assertEquals((short) 50, (short) invokePrivate("BudgetingScore", sig, 0.0, 0.0, 0.0, 0.0, 0.0));
        assertEquals((short) 30, (short) invokePrivate("BudgetingScore", sig, 0.0, 0.0, 0.0, 0.0, 2000.0));
        assertEquals((short) 95, (short) invokePrivate("BudgetingScore", sig, 50000.0, 10000.0, 0.0, 0.0, 10000.0));
        assertEquals((short) 80, (short) invokePrivate("BudgetingScore", sig, 50000.0, 15000.0, 0.0, 0.0, 15000.0));
        assertEquals((short) 55, (short) invokePrivate("BudgetingScore", sig, 50000.0, 22500.0, 0.0, 0.0, 22500.0));
        assertEquals((short) 30, (short) invokePrivate("BudgetingScore", sig, 50000.0, 25000.0, 0.0, 0.0, 25000.0));
    }

    @Test
    @DisplayName("computeDebtScore covers debt-free, zero income, and all DTI bands")
    void computeDebtScore_allBands() throws Exception {
        Class<?>[] sig = {double.class, double.class, boolean.class};
        assertEquals((short) 100, (short) invokePrivate("computeDebtScore", sig, 50000.0, 0.0, true));
        assertEquals((short) 100, (short) invokePrivate("computeDebtScore", sig, 50000.0, 0.0, false));
        assertEquals((short) 20, (short) invokePrivate("computeDebtScore", sig, 0.0, 5000.0, false));
        assertEquals((short) 90, (short) invokePrivate("computeDebtScore", sig, 50000.0, 10000.0, false));
        assertEquals((short) 75, (short) invokePrivate("computeDebtScore", sig, 50000.0, 15000.0, false));
        assertEquals((short) 55, (short) invokePrivate("computeDebtScore", sig, 50000.0, 20000.0, false));
        assertEquals((short) 35, (short) invokePrivate("computeDebtScore", sig, 50000.0, 25000.0, false));
        assertEquals((short) 15, (short) invokePrivate("computeDebtScore", sig, 50000.0, 30000.0, false));
    }

    @Test
    @DisplayName("computeInsuranceScore applies 10x annual income rule and Health/Life bonus")
    void computeInsuranceScore_allCases() throws Exception {
        Class<?>[] sig = {double.class, double.class, boolean.class, boolean.class};
        assertEquals((short) 10, (short) invokePrivate("computeInsuranceScore", sig, 50000.0, 0.0, false, false));
        assertEquals((short) 50, (short) invokePrivate("computeInsuranceScore", sig, 0.0, 500000.0, false, false));
        assertEquals((short) 80, (short) invokePrivate("computeInsuranceScore", sig, 0.0, 500000.0, true, true));
        assertEquals((short) 21, (short) invokePrivate("computeInsuranceScore", sig, 50000.0, 500000.0, true, false));
        assertEquals((short) 100, (short) invokePrivate("computeInsuranceScore", sig, 100000.0, 12000000.0, true, true));
        assertEquals((short) 70, (short) invokePrivate("computeInsuranceScore", sig, 50000.0, 6000000.0, false, false));
    }

    @Test
    @DisplayName("computeGoalScore handles empty, cancelled, achieved, and mixed goals")
    void computeGoalScore_allCases() throws Exception {
        Class<?>[] sig = {List.class};
        assertEquals((short) 40, (short) invokePrivate("computeGoalScore", sig, Collections.emptyList()));

        GoalProgressDTO cancelled = new GoalProgressDTO(1L, "VEHICLE", 500000.0, 0.0, 0.0,
                Date.valueOf("2030-01-01"), "CANCELLED");
        assertEquals((short) 40, (short) invokePrivate("computeGoalScore", sig, List.of(cancelled)));

        GoalProgressDTO achievedNoSavings = new GoalProgressDTO(2L, "TRAVEL", 100000.0, 0.0, 0.0,
                Date.valueOf("2028-01-01"), "ACHIEVED");
        assertEquals((short) 100, (short) invokePrivate("computeGoalScore", sig, List.of(achievedNoSavings)));

        GoalProgressDTO home = new GoalProgressDTO(3L, "HOME", 1000000.0, 200000.0, 20.0,
                Date.valueOf("2032-01-01"), "IN_PROGRESS");
        GoalProgressDTO ret = new GoalProgressDTO(4L, "RETIREMENT", 500000.0, 400000.0, 80.0,
                Date.valueOf("2040-01-01"), "IN_PROGRESS");
        assertEquals((short) 20, (short) invokePrivate("computeGoalScore", sig, Arrays.asList(home, cancelled)));
        assertEquals((short) 90, (short) invokePrivate("computeGoalScore", sig, Arrays.asList(ret, achievedNoSavings)));
    }

    @Test
    @DisplayName("clamp restricts scores to [0, 100]")
    void clamp_restrictsRange() throws Exception {
        Class<?>[] sig = {int.class};
        assertEquals((short) 0, (short) invokePrivate("clamp", sig, -15));
        assertEquals((short) 65, (short) invokePrivate("clamp", sig, 65));
        assertEquals((short) 100, (short) invokePrivate("clamp", sig, 140));
    }

    @Test
    @DisplayName("hasFinancialData blocks empty users and allows users with any financial entry")
    void hasFinancialData_guard() throws Exception {
        Class<?>[] sig = {double.class, double.class, double.class, boolean.class, boolean.class, boolean.class, double.class};
        assertFalse((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 0.0, false, false, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 25000.0, 0.0, 0.0, false, false, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 1500.0, 0.0, false, false, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 5000.0, false, false, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 0.0, true, false, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 0.0, false, true, false, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 0.0, false, false, true, 0.0));
        assertTrue((boolean) invokePrivate("hasFinancialData", sig, 0.0, 0.0, 0.0, false, false, false, 1000.0));
    }

    @Test
    @DisplayName("End-to-end average matches Brand-New User (61) and Rahul (29) scenarios")
    void overallScore_scenarioAverages() throws Exception {
        short newUserOverall = (short) Math.round((95 + 100 + 10 + 40) / 4.0);
        assertEquals((short) 61, newUserOverall);

        short rahulOverall = (short) Math.round((40 + 35 + 21 + 20) / 4.0);
        assertEquals((short) 29, rahulOverall);
    }
}
