package com.finwell.serviceimpl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.FinancialDataDAO;
import com.finwell.dao.GoalSavingsDAO;
import com.finwell.dao.NotificationDAO;
import com.finwell.dao.UserDAO;
import com.finwell.dao.WellnessScoreDAO;
import com.finwell.daoimpl.AuditLogDAOImpl;
import com.finwell.daoimpl.FinancialDataDAOImpl;
import com.finwell.daoimpl.GoalSavingsDAOImpl;
import com.finwell.daoimpl.NotificationDAOImpl;
import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.daoimpl.WellnessScoreDAOImpl;
import com.finwell.dto.GoalProgressDTO;
import com.finwell.dto.UserDashboardDTO;
import com.finwell.entity.Debts;
import com.finwell.entity.IdentifiedFinancialRisks;
import com.finwell.entity.InsurancePolicies;
import com.finwell.entity.RiskTypes;
import com.finwell.entity.ScoreComponents;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;
import com.finwell.entity.WellnessScores;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.FinWellException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.WellnessScoringService;

/**
 * Implementation of {@link WellnessScoringService}.
 */
public class WellnessScoringServiceImpl implements WellnessScoringService {

    private final UserDAO userDAO = new UserDAOImpl();
    private final FinancialDataDAO financialDataDAO = new FinancialDataDAOImpl();
    private final GoalSavingsDAO goalSavingsDAO = new GoalSavingsDAOImpl();
    private final WellnessScoreDAO wellnessScoreDAO = new WellnessScoreDAOImpl();
    private final NotificationDAO notificationDAO = new NotificationDAOImpl();
    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public WellnessScores calculateAndSaveScore(long userId) throws FinWellException {
        Connection conn = null;
        try {
            UserProfiles profile = userDAO.findUserProfile(userId);
            double totalIncome = financialDataDAO.sumTransactionsByType(userId, "INCOME");
            double totalExpenses = financialDataDAO.sumTransactionsByType(userId, "EXPENSE");
            double nonEssentialExpenses = financialDataDAO.sumExpensesByEssentialFlag(userId, false);
            double monthlyIncome = resolveMonthlyIncome(profile, totalIncome);

            Date currentMonthStart = Date.valueOf(LocalDate.now().withDayOfMonth(1));
            double plannedBudget = financialDataDAO.sumPlannedBudgetForMonth(userId, currentMonthStart);
            double monthExpenses = financialDataDAO.sumExpensesForMonth(userId, currentMonthStart);

            List<Debts> debts = financialDataDAO.findDebtsByUser(userId);
            double totalMonthlyEmi = 0.0;
            boolean hasHighInterestDebt = false;
            for (Debts d : debts) {
                totalMonthlyEmi += d.getMonthlyPayment();
                if (d.getInterestRate() >= 18.0) {
                    hasHighInterestDebt = true;
                }
            }

            List<InsurancePolicies> policies = financialDataDAO.findPoliciesByUser(userId);
            double totalCoverage = 0.0;
            boolean hasHealth = false;
            boolean hasLife = false;
            for (InsurancePolicies p : policies) {
                totalCoverage += p.getCoverageAmount();
                if ("HEALTH".equals(p.getInsuranceType())) {
                    hasHealth = true;
                }
                if ("LIFE".equals(p.getInsuranceType())) {
                    hasLife = true;
                }
            }

            List<GoalProgressDTO> goals = goalSavingsDAO.findGoalProgressByUser(userId);
            double totalSavings = goalSavingsDAO.sumAllSavings(userId);

            if (!hasFinancialData(monthlyIncome, totalExpenses, plannedBudget,
                    !debts.isEmpty(), !policies.isEmpty(), !goals.isEmpty(), totalSavings)) {
                throw new ValidationException(
                        "Complete your profile first! Add at least one financial detail (income, transaction, budget, debt, insurance, goal, or savings) before calculating your wellness score.");
            }

            short budgetingScore = BudgetingScore(monthlyIncome, nonEssentialExpenses,
                    plannedBudget, monthExpenses, totalExpenses);
            short debtScore = computeDebtScore(monthlyIncome, totalMonthlyEmi, debts.isEmpty());
            short insuranceScore = computeInsuranceScore(monthlyIncome, totalCoverage, hasHealth, hasLife);
            short goalScore = computeGoalScore(goals);

            short overallScore = (short) Math.round(
                    (budgetingScore + debtScore + insuranceScore + goalScore) / 4.0);

            List<ScoreComponents> components = new ArrayList<>();
            components.add(new ScoreComponents(0L, "BUDGETING", budgetingScore));
            components.add(new ScoreComponents(0L, "DEBT_MANAGEMENT", debtScore));
            components.add(new ScoreComponents(0L, "INSURANCE_COVER", insuranceScore));
            components.add(new ScoreComponents(0L, "GOAL_PROGRESS", goalScore));

            Map<String, RiskTypes> riskTypes = wellnessScoreDAO.findAllRiskTypesMap();
            List<IdentifiedFinancialRisks> risks = identifyRisks(
                    riskTypes, monthlyIncome, nonEssentialExpenses, totalMonthlyEmi,
                    totalCoverage, totalSavings, goals, hasHighInterestDebt,
                    plannedBudget, monthExpenses);

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            long scoreId = wellnessScoreDAO.insertWellnessScore(conn, userId, overallScore);
            for (ScoreComponents c : components) {
                c.setScoreId(scoreId);
            }
            for (IdentifiedFinancialRisks r : risks) {
                r.setScoreId(scoreId);
            }
            wellnessScoreDAO.insertScoreComponents(conn, scoreId, components);
            wellnessScoreDAO.insertIdentifiedRisks(conn, scoreId, risks);
            auditLogDAO.insertLog(conn, userId, "WELLNESS_SCORE_CALCULATED", "wellness_scores", scoreId);

            conn.commit();
            return wellnessScoreDAO.findLatestByUser(userId);
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Failed to calculate wellness score: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public UserDashboardDTO getUserDashboard(long userId) throws FinWellException {
        try {
            Users user = userDAO.findById(userId);
            if (user == null) {
                throw new ResourceNotFoundException("User not found.");
            }
            UserDashboardDTO dto = new UserDashboardDTO();
            dto.setUserId(user.getUserId());
            dto.setFullName(user.getFullName());
            dto.setEmail(user.getEmail());
            dto.setTotalIncome(financialDataDAO.sumTransactionsByType(userId, "INCOME"));
            dto.setTotalExpenses(financialDataDAO.sumTransactionsByType(userId, "EXPENSE"));

            double emi = 0.0;
            for (Debts d : financialDataDAO.findDebtsByUser(userId)) {
                emi += d.getMonthlyPayment();
            }
            dto.setTotalMonthlyDebtPayment(emi);

            double coverage = 0.0;
            for (InsurancePolicies p : financialDataDAO.findPoliciesByUser(userId)) {
                coverage += p.getCoverageAmount();
            }
            dto.setTotalInsuranceCoverage(coverage);
            dto.setGoals(goalSavingsDAO.findGoalProgressByUser(userId));
            dto.setUnreadNotifications(notificationDAO.countUnread(userId));

            WellnessScores latest = wellnessScoreDAO.findLatestByUser(userId);
            dto.setLatestScore(latest);
            if (latest != null) {
                dto.setScoreComponents(wellnessScoreDAO.findComponentsByScoreId(latest.getScoreId()));
                dto.setRiskAlerts(wellnessScoreDAO.findRiskAlertsByScoreId(latest.getScoreId()));
            } else {
                dto.setScoreComponents(Collections.emptyList());
                dto.setRiskAlerts(Collections.emptyList());
            }
            return dto;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to build dashboard: " + e.getMessage(), e);
        }
    }

    @Override
    public List<WellnessScores> getScoreHistory(long userId) throws FinWellException {
        try {
            return wellnessScoreDAO.findHistoryByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load score history: " + e.getMessage(), e);
        }
    }

    private boolean hasFinancialData(double monthlyIncome, double totalExpenses, double plannedBudget,
                                     boolean hasDebts, boolean hasPolicies, boolean hasGoals, double totalSavings) {
        return monthlyIncome > 0
                || totalExpenses > 0
                || plannedBudget > 0
                || hasDebts
                || hasPolicies
                || hasGoals
                || totalSavings > 0;
    }

    private double resolveMonthlyIncome(UserProfiles profile, double totalIncome) {
        if (profile != null && profile.getMonthlyIncomeDeclared() != null
                && profile.getMonthlyIncomeDeclared() > 0) {
            return profile.getMonthlyIncomeDeclared();
        }
        return totalIncome; 
    }

    private short  BudgetingScore(double monthlyIncome, double nonEssentialExpenses,
                                        double plannedBudget, double monthExpenses, double totalExpenses) {
        if (plannedBudget > 0) {
            double ratio = monthExpenses / plannedBudget;
            if (ratio <= 0.85) return 100;
            if (ratio <= 1.00) return 85;
            if (ratio <= 1.15) return 60;
            if (ratio <= 1.30) return 40;
            return 20;
        }
        if (monthlyIncome <= 0) {
            return totalExpenses == 0 ? (short) 50 : (short) 30;
        }
        double nonEssentialRatio = nonEssentialExpenses / monthlyIncome;
        if (nonEssentialRatio <= 0.20) return 95;
        if (nonEssentialRatio <= 0.30) return 80;
        if (nonEssentialRatio <= 0.45) return 55;
        return 30;
    }

    private short computeDebtScore(double monthlyIncome, double totalMonthlyEmi, boolean noDebts) {
        if (noDebts || totalMonthlyEmi == 0) return 100;
        if (monthlyIncome <= 0) return 20;
        double dti = totalMonthlyEmi / monthlyIncome;
        if (dti <= 0.20) return 90;
        if (dti <= 0.30) return 75;
        if (dti <= 0.40) return 55;
        if (dti <= 0.55) return 35;
        return 15;
    }

    private short computeInsuranceScore(double monthlyIncome, double totalCoverage,
                                        boolean hasHealth, boolean hasLife) {
        if (totalCoverage <= 0) return 10;
        double annualIncome = monthlyIncome * 12.0;
        double coverageScore = annualIncome > 0
                ? Math.min(70.0, (totalCoverage / (annualIncome * 10.0)) * 70.0)
                : 50.0;
        double mixBonus = (hasHealth ? 15.0 : 0.0) + (hasLife ? 15.0 : 0.0);
        return clamp((int) Math.round(coverageScore + mixBonus));
    }

    private short computeGoalScore(List<GoalProgressDTO> goals) {
        if (goals.isEmpty()) return 40;
        double sum = 0.0;
        int count = 0;
        for (GoalProgressDTO g : goals) {
            if ("CANCELLED".equals(g.getStatus())) {
                continue;
            }
            sum += "ACHIEVED".equals(g.getStatus()) ? 100.0 : g.getProgressPercent();
            count++;
        }
        if (count == 0) return 40;
        return clamp((int) Math.round(sum / count));
    }

    private List<IdentifiedFinancialRisks> identifyRisks(
            Map<String, RiskTypes> riskTypes, double monthlyIncome, double nonEssentialExpenses,
            double totalMonthlyEmi, double totalCoverage, double totalSavings,
            List<GoalProgressDTO> goals, boolean hasHighInterestDebt,
            double plannedBudget, double monthExpenses) {

        List<IdentifiedFinancialRisks> list = new ArrayList<>();

        if (monthlyIncome > 0 && (totalMonthlyEmi / monthlyIncome) > 0.40) {
            addRisk(list, riskTypes, "HIGH_DEBT_BURDEN",
                    (totalMonthlyEmi / monthlyIncome) > 0.55 ? "HIGH" : "MEDIUM");
        }
        if (monthlyIncome > 0 && totalCoverage < (monthlyIncome * 12.0 * 5.0)) {
            addRisk(list, riskTypes, "INSUFFICIENT_INSURANCE", totalCoverage == 0 ? "HIGH" : "MEDIUM");
        }
        String overspendSeverity = null;
        if (plannedBudget > 0 && monthExpenses > plannedBudget) {
            overspendSeverity = monthExpenses > (plannedBudget * 1.15) ? "HIGH" : "MEDIUM";
        }
        if (monthlyIncome > 0 && (nonEssentialExpenses / monthlyIncome) > 0.30) {
            String nonEssentialSeverity = (nonEssentialExpenses / monthlyIncome) > 0.45 ? "HIGH" : "MEDIUM";
            if (overspendSeverity == null || "HIGH".equals(nonEssentialSeverity)) {
                overspendSeverity = nonEssentialSeverity;
            }
        }
        if (overspendSeverity != null) {
            addRisk(list, riskTypes, "OVERSPENDING", overspendSeverity);
        }
        if (monthlyIncome > 0 && totalSavings < (monthlyIncome * 0.10)) {
            addRisk(list, riskTypes, "NO_SAVINGS_RATE", totalSavings <= 0 ? "HIGH" : "MEDIUM");
        }
        if (hasHighInterestDebt) {
            addRisk(list, riskTypes, "HIGH_INTEREST_DEBT", "HIGH");
        }

        boolean behindGoal = false;
        boolean hasRetirementGoal = false;
        for (GoalProgressDTO g : goals) {
            if ("IN_PROGRESS".equals(g.getStatus()) && g.getProgressPercent() < 25.0) {
                behindGoal = true;
            }
            if ("RETIREMENT".equals(g.getGoalType()) && !"CANCELLED".equals(g.getStatus())) {
                hasRetirementGoal = true;
            }
        }
        if (behindGoal) {
            addRisk(list, riskTypes, "GOAL_BEHIND_SCHEDULE", "LOW");
        }
        if (!hasRetirementGoal) {
            addRisk(list, riskTypes, "RETIREMENT_GAP", "LOW");
        }
        return list;
    }

    private void addRisk(List<IdentifiedFinancialRisks> list, Map<String, RiskTypes> riskTypes,
                         String riskName, String severity) {
        RiskTypes rt = riskTypes.get(riskName);
        if (rt != null) {
            list.add(new IdentifiedFinancialRisks(0L, rt.getRiskTypeId(), severity));
        }
    }

    private short clamp(int value) {
        return (short) Math.max(0, Math.min(100, value));
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            DBConnection.closeConnection(conn);
        }
    }
}
