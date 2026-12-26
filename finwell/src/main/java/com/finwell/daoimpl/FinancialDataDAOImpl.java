package com.finwell.daoimpl;

import com.finwell.dao.FinancialDataDAO;
import com.finwell.entity.Budgets;
import com.finwell.entity.Debts;
import com.finwell.entity.FinancialTransactions;
import com.finwell.entity.InsurancePolicies;
import com.finwell.entity.TransactionCategories;
import com.finwell.jdbc.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure JDBC implementation of {@link FinancialDataDAO}.
 */
public class FinancialDataDAOImpl implements FinancialDataDAO {

    @Override
    public List<TransactionCategories> findAllCategories() throws SQLException {
        String sql = "SELECT category_id, name, type, is_essential FROM transaction_categories "
                + "ORDER BY type, category_id";
        List<TransactionCategories> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TransactionCategories(
                        rs.getInt("category_id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getBoolean("is_essential")
                ));
            }
        }
        return list;
    }

    @Override
    public long insertDebt(Debts debt) throws SQLException {
        String sql = "INSERT INTO debts (user_id, debt_type, original_amount, interest_rate, monthly_payment, custom_label) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, debt.getUserId());
            ps.setString(2, debt.getDebtType());
            ps.setDouble(3, debt.getOriginalAmount());
            ps.setDouble(4, debt.getInterestRate());
            ps.setDouble(5, debt.getMonthlyPayment());
            if (debt.getCustomLabel() != null) {
                ps.setString(6, debt.getCustomLabel());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated debt_id.");
    }

    @Override
    public List<Debts> findDebtsByUser(long userId) throws SQLException {
        String sql = "SELECT debt_id, user_id, debt_type, original_amount, interest_rate, monthly_payment, custom_label "
                + "FROM debts WHERE user_id = ? ORDER BY debt_id ASC";
        List<Debts> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Debts(
                            rs.getLong("debt_id"),
                            rs.getLong("user_id"),
                            rs.getString("debt_type"),
                            rs.getDouble("original_amount"),
                            rs.getDouble("interest_rate"),
                            rs.getDouble("monthly_payment"),
                            rs.getString("custom_label")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public long insertPolicy(InsurancePolicies policy) throws SQLException {
        String sql = "INSERT INTO insurance_policies (user_id, insurance_type, coverage_amount, annual_premium, end_date, custom_label) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, policy.getUserId());
            ps.setString(2, policy.getInsuranceType());
            ps.setDouble(3, policy.getCoverageAmount());
            ps.setDouble(4, policy.getAnnualPremium());
            if (policy.getEndDate() != null) {
                ps.setDate(5, policy.getEndDate());
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (policy.getCustomLabel() != null) {
                ps.setString(6, policy.getCustomLabel());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated policy_id.");
    }

    @Override
    public List<InsurancePolicies> findPoliciesByUser(long userId) throws SQLException {
        String sql = "SELECT policy_id, user_id, insurance_type, coverage_amount, annual_premium, end_date, custom_label "
                + "FROM insurance_policies WHERE user_id = ? ORDER BY policy_id ASC";
        List<InsurancePolicies> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new InsurancePolicies(
                            rs.getLong("policy_id"),
                            rs.getLong("user_id"),
                            rs.getString("insurance_type"),
                            rs.getDouble("coverage_amount"),
                            rs.getDouble("annual_premium"),
                            rs.getDate("end_date"),
                            rs.getString("custom_label")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public long insertTransaction(FinancialTransactions tx) throws SQLException {
        String sql = "INSERT INTO financial_transactions (user_id, category_id, amount, transaction_date, debt_id, policy_id, custom_label) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tx.getUserId());
            ps.setInt(2, tx.getCategoryId());
            ps.setDouble(3, tx.getAmount());
            ps.setDate(4, tx.getTransactionDate());
            if (tx.getDebtId() != null) {
                ps.setLong(5, tx.getDebtId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            if (tx.getPolicyId() != null) {
                ps.setLong(6, tx.getPolicyId());
            } else {
                ps.setNull(6, Types.BIGINT);
            }
            if (tx.getCustomLabel() != null) {
                ps.setString(7, tx.getCustomLabel());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated transaction_id.");
    }

    @Override
    public List<FinancialTransactions> findTransactionsByUser(long userId) throws SQLException {
        String sql = "SELECT transaction_id, user_id, category_id, amount, transaction_date, debt_id, policy_id, custom_label "
                + "FROM financial_transactions WHERE user_id = ? ORDER BY transaction_date DESC, transaction_id DESC";
        List<FinancialTransactions> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long debtVal = rs.getLong("debt_id");
                    Long debtId = rs.wasNull() ? null : debtVal;
                    long policyVal = rs.getLong("policy_id");
                    Long policyId = rs.wasNull() ? null : policyVal;
                    list.add(new FinancialTransactions(
                            rs.getLong("transaction_id"),
                            rs.getLong("user_id"),
                            rs.getInt("category_id"),
                            rs.getDouble("amount"),
                            rs.getDate("transaction_date"),
                            debtId,
                            policyId,
                            rs.getString("custom_label")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public long upsertBudget(Budgets budget) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category_id, budget_month, planned_amount, debt_id, policy_id) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (user_id, category_id, budget_month, debt_id, policy_id) "
                + "DO UPDATE SET planned_amount = EXCLUDED.planned_amount "
                + "RETURNING budget_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, budget.getUserId());
            ps.setInt(2, budget.getCategoryId());
            ps.setDate(3, budget.getBudgetMonth());
            ps.setDouble(4, budget.getPlannedAmount());
            if (budget.getDebtId() != null) {
                ps.setLong(5, budget.getDebtId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            if (budget.getPolicyId() != null) {
                ps.setLong(6, budget.getPolicyId());
            } else {
                ps.setNull(6, Types.BIGINT);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("budget_id");
                }
            }
        }
        throw new SQLException("Failed to upsert budget row.");
    }

    @Override
    public List<Budgets> findBudgetsByUser(long userId) throws SQLException {
        String sql = "SELECT budget_id, user_id, category_id, budget_month, planned_amount, debt_id, policy_id "
                + "FROM budgets WHERE user_id = ? ORDER BY budget_month DESC, category_id ASC";
        List<Budgets> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long debtVal = rs.getLong("debt_id");
                    Long debtId = rs.wasNull() ? null : debtVal;
                    long policyVal = rs.getLong("policy_id");
                    Long policyId = rs.wasNull() ? null : policyVal;
                    list.add(new Budgets(
                            rs.getLong("budget_id"),
                            rs.getLong("user_id"),
                            rs.getInt("category_id"),
                            rs.getDate("budget_month"),
                            rs.getDouble("planned_amount"),
                            debtId,
                            policyId
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public double sumTransactionsByType(long userId, String type) throws SQLException {
        String sql = "SELECT COALESCE(SUM(ft.amount), 0) AS total "
                + "FROM financial_transactions ft "
                + "JOIN transaction_categories tc ON ft.category_id = tc.category_id "
                + "WHERE ft.user_id = ? AND tc.type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    @Override
    public double sumExpensesByEssentialFlag(long userId, boolean isEssential) throws SQLException {
        String sql = "SELECT COALESCE(SUM(ft.amount), 0) AS total "
                + "FROM financial_transactions ft "
                + "JOIN transaction_categories tc ON ft.category_id = tc.category_id "
                + "WHERE ft.user_id = ? AND tc.type = 'EXPENSE' AND tc.is_essential = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setBoolean(2, isEssential);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    @Override
    public double sumPlannedBudgetForMonth(long userId, Date monthStart) throws SQLException {
        String sql = "SELECT COALESCE(SUM(planned_amount), 0) AS total "
                + "FROM budgets WHERE user_id = ? AND budget_month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, monthStart);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    @Override
    public double sumExpensesForMonth(long userId, Date monthStart) throws SQLException {
        String sql = "SELECT COALESCE(SUM(ft.amount), 0) AS total "
                + "FROM financial_transactions ft "
                + "JOIN transaction_categories tc ON ft.category_id = tc.category_id "
                + "WHERE ft.user_id = ? AND tc.type = 'EXPENSE' "
                + "AND DATE_TRUNC('month', ft.transaction_date)::date = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, monthStart);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }
}
