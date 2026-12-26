package com.finwell.daoimpl;

import com.finwell.dao.AuditLogDAO;
import com.finwell.entity.AuditLogs;
import com.finwell.jdbc.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure JDBC implementation of {@link AuditLogDAO}.
 */
public class AuditLogDAOImpl implements AuditLogDAO {

    @Override
    public void insertLog(Long actorUserId, String action, String entityType, Long entityId) {
        try (Connection conn = DBConnection.getConnection()) {
            insertLog(conn, actorUserId, action, entityType, entityId);
        } catch (SQLException e) {
            System.err.println("Audit log write failed: " + e.getMessage());
        }
    }

    @Override
    public void insertLog(Connection conn, Long actorUserId, String action,
                          String entityType, Long entityId) throws SQLException {
        String sql = "INSERT INTO audit_logs (actor_user_id, action, entity_type, entity_id) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (actorUserId != null) {
                ps.setLong(1, actorUserId);
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setString(2, action);
            ps.setString(3, entityType);
            if (entityId != null) {
                ps.setLong(4, entityId);
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void unlinkActor(Connection conn, long userId) throws SQLException {
        String sql = "UPDATE audit_logs SET actor_user_id = NULL WHERE actor_user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<AuditLogs> findRecent(int limit) throws SQLException {
        String sql = "SELECT log_id, actor_user_id, action, entity_type, entity_id, created_at "
                + "FROM audit_logs ORDER BY created_at DESC LIMIT ?";
        List<AuditLogs> logs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long actor = rs.getLong("actor_user_id");
                    Long actorObj = rs.wasNull() ? null : actor;
                    long entity = rs.getLong("entity_id");
                    Long entityObj = rs.wasNull() ? null : entity;
                    logs.add(new AuditLogs(
                            rs.getLong("log_id"),
                            actorObj,
                            rs.getString("action"),
                            rs.getString("entity_type"),
                            entityObj,
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        }
        return logs;
    }
}
