package com.finwell.daoimpl;

import com.finwell.dao.GoalSavingsDAO;
import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.FinancialGoals;
import com.finwell.entity.Savings;
import com.finwell.jdbc.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure JDBC implementation of {@link GoalSavingsDAO}.
 */
public class GoalSavingsDAOImpl implements GoalSavingsDAO {

    @Override
    public long insertGoal(FinancialGoals goal) throws SQLException {
        String sql = "INSERT INTO financial_goals (user_id, goal_type, target_amount, target_date, status, custom_label) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, goal.getUserId());
            ps.setString(2, goal.getGoalType());
            ps.setDouble(3, goal.getTargetAmount());
            ps.setDate(4, goal.getTargetDate());
            ps.setString(5, goal.getStatus() != null ? goal.getStatus() : "IN_PROGRESS");
            if (goal.getCustomLabel() != null) {
                ps.setString(6, goal.getCustomLabel());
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
        throw new SQLException("Failed to retrieve generated goal_id.");
    }

    @Override
    public boolean updateGoalStatus(long goalId, long userId, String status) throws SQLException {
        String sql = "UPDATE financial_goals SET status = ? WHERE goal_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, goalId);
            ps.setLong(3, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<FinancialGoals> findGoalsByUser(long userId) throws SQLException {
        String sql = "SELECT goal_id, user_id, goal_type, target_amount, target_date, status, custom_label "
                + "FROM financial_goals WHERE user_id = ? ORDER BY target_date ASC";
        List<FinancialGoals> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new FinancialGoals(
                            rs.getLong("goal_id"),
                            rs.getLong("user_id"),
                            rs.getString("goal_type"),
                            rs.getDouble("target_amount"),
                            rs.getDate("target_date"),
                            rs.getString("status"),
                            rs.getString("custom_label")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public List<GoalProgressDTO> findGoalProgressByUser(long userId) throws SQLException {
        String sql = "SELECT g.goal_id, g.goal_type, g.target_amount, g.target_date, g.status, g.custom_label, "
                + "COALESCE(SUM(s.amount), 0) AS saved_amount "
                + "FROM financial_goals g "
                + "LEFT JOIN savings s ON s.goal_id = g.goal_id AND s.user_id = g.user_id "
                + "WHERE g.user_id = ? "
                + "GROUP BY g.goal_id, g.goal_type, g.target_amount, g.target_date, g.status, g.custom_label "
                + "ORDER BY g.target_date ASC";
        List<GoalProgressDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double target = rs.getDouble("target_amount");
                    double saved = rs.getDouble("saved_amount");
                    double percent = target > 0 ? Math.min(100.0, (saved / target) * 100.0) : 0.0;
                    list.add(new GoalProgressDTO(
                            rs.getLong("goal_id"),
                            rs.getString("goal_type"),
                            target,
                            saved,
                            Math.round(percent * 100.0) / 100.0,
                            rs.getDate("target_date"),
                            rs.getString("status"),
                            rs.getString("custom_label")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public long insertSavings(Savings savings) throws SQLException {
        String sql = "INSERT INTO savings (user_id, savings_type, goal_id, amount, entry_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, savings.getUserId());
            ps.setString(2, savings.getSavingsType());
            if (savings.getGoalId() != null) {
                ps.setLong(3, savings.getGoalId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            ps.setDouble(4, savings.getAmount());
            ps.setDate(5, savings.getEntryDate());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated savings_id.");
    }

    @Override
    public double sumSavingsByType(long userId, String savingsType) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM savings "
                + "WHERE user_id = ? AND savings_type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, savingsType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    @Override
    public double sumAllSavings(long userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM savings WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }
}
