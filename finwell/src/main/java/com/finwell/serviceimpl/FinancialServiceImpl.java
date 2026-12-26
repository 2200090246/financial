package com.finwell.serviceimpl;

import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.FinancialDataDAO;
import com.finwell.dao.GoalSavingsDAO;
import com.finwell.dao.NotificationDAO;
import com.finwell.daoimpl.AuditLogDAOImpl;
import com.finwell.daoimpl.FinancialDataDAOImpl;
import com.finwell.daoimpl.GoalSavingsDAOImpl;
import com.finwell.daoimpl.NotificationDAOImpl;
import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.Budgets;
import com.finwell.entity.Debts;
import com.finwell.entity.FinancialGoals;
import com.finwell.entity.FinancialTransactions;
import com.finwell.entity.InsurancePolicies;
import com.finwell.entity.Notifications;
import com.finwell.entity.Savings;
import com.finwell.entity.TransactionCategories;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.FinWellException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.exception.ValidationException;
import com.finwell.service.FinancialService;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Implementation of {@link FinancialService}.
 */
public class FinancialServiceImpl implements FinancialService {

    private static final Set<String> VALID_DEBT_TYPES = Set.of(
            "HOME_LOAN", "CAR_LOAN", "EDUCATION_LOAN", "PERSONAL_LOAN", "CREDIT_CARD", "OTHER");
    private static final Set<String> VALID_INSURANCE_TYPES = Set.of(
            "HEALTH", "LIFE", "VEHICLE", "HOME", "OTHER");
    private static final Set<String> VALID_GOAL_TYPES = Set.of(
            "HOME", "EDUCATION", "RETIREMENT", "VEHICLE", "TRAVEL", "OTHER");
    private static final Set<String> VALID_GOAL_STATUSES = Set.of(
            "IN_PROGRESS", "ACHIEVED", "CANCELLED");
    private static final Set<String> VALID_SAVINGS_TYPES = Set.of(
            "GOAL", "GENERAL");

    private final FinancialDataDAO financialDataDAO = new FinancialDataDAOImpl();
    private final GoalSavingsDAO goalSavingsDAO = new GoalSavingsDAOImpl();
    private final NotificationDAO notificationDAO = new NotificationDAOImpl();
    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public List<TransactionCategories> getCategories() throws FinWellException {
        try {
            return financialDataDAO.findAllCategories();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load categories: " + e.getMessage(), e);
        }
    }

    @Override
    public long addTransaction(long userId, int categoryId, double amount, Date transactionDate,
                               Long debtId, Long policyId) throws FinWellException {
        return addTransaction(userId, categoryId, amount, transactionDate, debtId, policyId, null);
    }

    @Override
    public long addTransaction(long userId, int categoryId, double amount, Date transactionDate,
                               Long debtId, Long policyId, String customLabel) throws FinWellException {
        if (amount <= 0) {
            throw new ValidationException("Transaction amount must be greater than 0.");
        }
        if (debtId != null && policyId != null) {
            throw new ValidationException(
                    "A transaction can link to either a debt or an insurance policy, not both.");
        }
        Date dateToUse = transactionDate != null ? transactionDate : Date.valueOf(LocalDate.now());
        String cleanLabel = (customLabel != null && !customLabel.trim().isEmpty()) ? customLabel.trim() : null;
        try {
            TransactionCategories selected = null;
            for (TransactionCategories c : financialDataDAO.findAllCategories()) {
                if (c.getCategoryId() == categoryId) {
                    selected = c;
                    break;
                }
            }
            if (selected != null && ("OTHER_INCOME".equals(selected.getName()) || "OTHER_EXPENSE".equals(selected.getName()))
                    && cleanLabel == null) {
                throw new ValidationException("Please specify what '" + selected.getName() + "' is.");
            }
            long txId = financialDataDAO.insertTransaction(new FinancialTransactions(
                    0L, userId, categoryId, amount, dateToUse, debtId, policyId, cleanLabel));
            auditLogDAO.insertLog(userId, "TRANSACTION_ADDED", "financial_transactions", txId);
            checkAndNotifyBudgetExceeded(userId, selected, dateToUse);
            return txId;
        } catch (FinWellException e) {
            throw e;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FinancialTransactions> getTransactions(long userId) throws FinWellException {
        try {
            return financialDataDAO.findTransactionsByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load transactions: " + e.getMessage(), e);
        }
    }

    @Override
    public long addDebt(long userId, String debtType, double originalAmount,
                        double interestRate, double monthlyPayment) throws FinWellException {
        return addDebt(userId, debtType, originalAmount, interestRate, monthlyPayment, null);
    }

    @Override
    public long addDebt(long userId, String debtType, double originalAmount,
                        double interestRate, double monthlyPayment, String customLabel) throws FinWellException {
        String type = normalizeEnum(debtType, VALID_DEBT_TYPES, "debt type");
        if (originalAmount <= 0) {
            throw new ValidationException("Original loan amount must be > 0.");
        }
        if (interestRate < 0 || monthlyPayment < 0) {
            throw new ValidationException("Interest rate and EMI cannot be negative.");
        }
        String cleanLabel = validateOtherLabel(type, customLabel, "debt type");
        try {
            long id = financialDataDAO.insertDebt(new Debts(
                    0L, userId, type, originalAmount, interestRate, monthlyPayment, cleanLabel));
            auditLogDAO.insertLog(userId, "DEBT_ADDED", "debts", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add debt: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Debts> getDebts(long userId) throws FinWellException {
        try {
            return financialDataDAO.findDebtsByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load debts: " + e.getMessage(), e);
        }
    }

    @Override
    public long addInsurancePolicy(long userId, String insuranceType, double coverageAmount,
                                   double annualPremium, Date endDate) throws FinWellException {
        return addInsurancePolicy(userId, insuranceType, coverageAmount, annualPremium, endDate, null);
    }

    @Override
    public long addInsurancePolicy(long userId, String insuranceType, double coverageAmount,
                                   double annualPremium, Date endDate, String customLabel) throws FinWellException {
        String type = normalizeEnum(insuranceType, VALID_INSURANCE_TYPES, "insurance type");
        if (coverageAmount < 0 || annualPremium < 0) {
            throw new ValidationException("Coverage and premium cannot be negative.");
        }
        String cleanLabel = validateOtherLabel(type, customLabel, "insurance type");
        try {
            long id = financialDataDAO.insertPolicy(new InsurancePolicies(
                    0L, userId, type, coverageAmount, annualPremium, endDate, cleanLabel));
            auditLogDAO.insertLog(userId, "POLICY_ADDED", "insurance_policies", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add insurance policy: " + e.getMessage(), e);
        }
    }

    @Override
    public List<InsurancePolicies> getPolicies(long userId) throws FinWellException {
        try {
            return financialDataDAO.findPoliciesByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load insurance policies: " + e.getMessage(), e);
        }
    }

    @Override
    public long setBudget(long userId, int categoryId, Date anyDateInMonth, double plannedAmount,
                          Long debtId, Long policyId) throws FinWellException {
        if (plannedAmount < 0) {
            throw new ValidationException("Planned budget amount cannot be negative.");
        }
        if (debtId != null && policyId != null) {
            throw new ValidationException(
                    "A budget row can link to either a debt or an insurance policy, not both.");
        }
        LocalDate base = anyDateInMonth != null ? anyDateInMonth.toLocalDate() : LocalDate.now();
        Date monthStart = Date.valueOf(base.withDayOfMonth(1));
        try {
            long id = financialDataDAO.upsertBudget(new Budgets(
                    0L, userId, categoryId, monthStart, plannedAmount, debtId, policyId));
            auditLogDAO.insertLog(userId, "BUDGET_SET", "budgets", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to set budget: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Budgets> getBudgets(long userId) throws FinWellException {
        try {
            return financialDataDAO.findBudgetsByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load budgets: " + e.getMessage(), e);
        }
    }

    @Override
    public long addGoal(long userId, String goalType, double targetAmount, Date targetDate)
            throws FinWellException {
        return addGoal(userId, goalType, targetAmount, targetDate, null);
    }

    @Override
    public long addGoal(long userId, String goalType, double targetAmount, Date targetDate, String customLabel)
            throws FinWellException {
        String type = normalizeEnum(goalType, VALID_GOAL_TYPES, "goal type");
        if (targetAmount <= 0) {
            throw new ValidationException("Target amount must be > 0.");
        }
        if (targetDate == null) {
            throw new ValidationException("Target date is required.");
        }
        String cleanLabel = validateOtherLabel(type, customLabel, "goal type");
        try {
            long id = goalSavingsDAO.insertGoal(new FinancialGoals(
                    0L, userId, type, targetAmount, targetDate, "IN_PROGRESS", cleanLabel));
            auditLogDAO.insertLog(userId, "GOAL_ADDED", "financial_goals", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add goal: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateGoalStatus(long userId, long goalId, String status) throws FinWellException {
        String valid = normalizeEnum(status, VALID_GOAL_STATUSES, "goal status");
        try {
            if (!goalSavingsDAO.updateGoalStatus(goalId, userId, valid)) {
                throw new ResourceNotFoundException("Goal not found for this user.");
            }
            auditLogDAO.insertLog(userId, "GOAL_STATUS_UPDATED", "financial_goals", goalId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update goal status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<GoalProgressDTO> getGoalProgress(long userId) throws FinWellException {
        try {
            return goalSavingsDAO.findGoalProgressByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load goals: " + e.getMessage(), e);
        }
    }

    @Override
    public long addSavings(long userId, String savingsType, Long goalId, double amount, Date entryDate)
            throws FinWellException {
        String type = normalizeEnum(savingsType, VALID_SAVINGS_TYPES, "savings type");
        if ("GOAL".equals(type) && goalId == null) {
            throw new ValidationException("goalId is required when savings type is GOAL.");
        }
        if (!"GOAL".equals(type) && goalId != null) {
            throw new ValidationException("goalId must be empty unless savings type is GOAL.");
        }
        if (amount == 0) {
            throw new ValidationException("Savings amount cannot be 0.");
        }
        Date dateToUse = entryDate != null ? entryDate : Date.valueOf(LocalDate.now());
        try {
            long id = goalSavingsDAO.insertSavings(new Savings(
                    0L, userId, type, goalId, amount, dateToUse));
            auditLogDAO.insertLog(userId, "SAVINGS_ADDED", "savings", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to record savings: " + e.getMessage(), e);
        }
    }

    private void checkAndNotifyBudgetExceeded(long userId, TransactionCategories category, Date transactionDate)
            throws SQLException {
        if (category == null || !"EXPENSE".equals(category.getType())) {
            return;
        }
        LocalDate monthLocal = transactionDate.toLocalDate().withDayOfMonth(1);
        Date monthStart = Date.valueOf(monthLocal);
        double plannedBudget = financialDataDAO.sumPlannedBudgetForMonth(userId, monthStart);
        if (plannedBudget <= 0) {
            return;
        }
        double monthExpenses = financialDataDAO.sumExpensesForMonth(userId, monthStart);
        if (monthExpenses > plannedBudget) {
            String message = String.format(
                    "Your expenses (Rs. %.2f) exceeded your planned budget (Rs. %.2f) for %04d-%02d.",
                    monthExpenses, plannedBudget, monthLocal.getYear(), monthLocal.getMonthValue());
            notificationDAO.insertNotification(new Notifications(
                    0L, userId, null, "SYSTEM", null, "Budget Exceeded", message, false, null));
        }
    }

    private String validateOtherLabel(String type, String customLabel, String labelName) throws FinWellException {
        String clean = (customLabel != null && !customLabel.trim().isEmpty()) ? customLabel.trim() : null;
        if ("OTHER".equals(type) && clean == null) {
            throw new ValidationException("Please specify what 'OTHER' " + labelName + " is.");
        }
        return "OTHER".equals(type) ? clean : null;
    }

    private String normalizeEnum(String value, Set<String> allowed, String label) throws FinWellException {
        if (value == null) {
            throw new ValidationException("Invalid " + label + ". Allowed: " + allowed);
        }
        String upper = value.trim().toUpperCase();
        if (!allowed.contains(upper)) {
            throw new ValidationException("Invalid " + label + ". Allowed: " + allowed);
        }
        return upper;
    }
}
