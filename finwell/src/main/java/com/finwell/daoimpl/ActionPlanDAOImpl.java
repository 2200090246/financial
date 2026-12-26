package com.finwell.daoimpl;

import com.finwell.dao.ActionPlanDAO;
import com.finwell.entity.ActionPlanItems;
import com.finwell.entity.ActionPlans;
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
 * Pure JDBC implementation of {@link ActionPlanDAO}.
 */
public class ActionPlanDAOImpl implements ActionPlanDAO {

    @Override
    public long createActionPlan(ActionPlans plan) throws SQLException {
        String sql = "INSERT INTO action_plans (consultation_id, recommendations, status) "
                + "VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, plan.getConsultationId());
            ps.setString(2, plan.getRecommendations());
            ps.setString(3, plan.getStatus() != null ? plan.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated plan_id.");
    }

    @Override
    public List<ActionPlans> findPlansByConsultation(long consultationId) throws SQLException {
        String sql = "SELECT plan_id, consultation_id, recommendations, status "
                + "FROM action_plans WHERE consultation_id = ? ORDER BY plan_id ASC";
        List<ActionPlans> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ActionPlans(
                            rs.getLong("plan_id"),
                            rs.getLong("consultation_id"),
                            rs.getString("recommendations"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public long addActionPlanItem(ActionPlanItems item) throws SQLException {
        String sql = "INSERT INTO action_plan_items (plan_id, description, due_date, status) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, item.getPlanId());
            ps.setString(2, item.getDescription());
            if (item.getDueDate() != null) {
                ps.setDate(3, item.getDueDate());
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, item.getStatus() != null ? item.getStatus() : "PENDING");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated item_id.");
    }

    @Override
    public List<ActionPlanItems> findItemsByPlan(long planId) throws SQLException {
        String sql = "SELECT item_id, plan_id, description, due_date, status "
                + "FROM action_plan_items WHERE plan_id = ? ORDER BY due_date ASC NULLS LAST, item_id ASC";
        List<ActionPlanItems> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ActionPlanItems(
                            rs.getLong("item_id"),
                            rs.getLong("plan_id"),
                            rs.getString("description"),
                            rs.getDate("due_date"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public boolean updateItemStatus(long itemId, String status) throws SQLException {
        String sql = "UPDATE action_plan_items SET status = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, itemId);
            return ps.executeUpdate() == 1;
        }
    }
}
