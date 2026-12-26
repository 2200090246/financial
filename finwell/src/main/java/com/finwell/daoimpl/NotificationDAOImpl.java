package com.finwell.daoimpl;

import com.finwell.dao.NotificationDAO;
import com.finwell.entity.Notifications;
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
 * Pure JDBC implementation of {@link NotificationDAO}.
 */
public class NotificationDAOImpl implements NotificationDAO {

    @Override
    public long insertNotification(Notifications n) throws SQLException {
        String sql = "INSERT INTO notifications "
                + "(recipient_user_id, sender_user_id, notification_type, broadcast_group_id, title, message, is_read) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, n.getRecipientUserId());
            if (n.getSenderUserId() != null) {
                ps.setLong(2, n.getSenderUserId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setString(3, n.getNotificationType());
            if (n.getBroadcastGroupId() != null) {
                ps.setLong(4, n.getBroadcastGroupId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            ps.setString(5, n.getTitle());
            ps.setString(6, n.getMessage());
            ps.setBoolean(7, n.isRead());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated notification_id.");
    }

    @Override
    public int insertBroadcastBatch(Connection conn, List<Long> recipientUserIds, long senderUserId,
                                    String type, String title, String message) throws SQLException {
        if (recipientUserIds == null || recipientUserIds.isEmpty()) {
            return 0;
        }
        long groupId = System.currentTimeMillis();
        String sql = "INSERT INTO notifications "
                + "(recipient_user_id, sender_user_id, notification_type, broadcast_group_id, title, message, is_read) "
                + "VALUES (?, ?, ?, ?, ?, ?, FALSE)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Long recipientId : recipientUserIds) {
                ps.setLong(1, recipientId);
                ps.setLong(2, senderUserId);
                ps.setString(3, type);
                ps.setLong(4, groupId);
                ps.setString(5, title);
                ps.setString(6, message);
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            return counts.length;
        }
    }

    @Override
    public List<Notifications> findByRecipient(long recipientUserId) throws SQLException {
        String sql = "SELECT notification_id, recipient_user_id, sender_user_id, notification_type, "
                + "broadcast_group_id, title, message, is_read, created_at "
                + "FROM notifications WHERE recipient_user_id = ? "
                + "ORDER BY created_at DESC, notification_id DESC";
        List<Notifications> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, recipientUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long senderVal = rs.getLong("sender_user_id");
                    Long senderId = rs.wasNull() ? null : senderVal;
                    long groupVal = rs.getLong("broadcast_group_id");
                    Long groupId = rs.wasNull() ? null : groupVal;
                    list.add(new Notifications(
                            rs.getLong("notification_id"),
                            rs.getLong("recipient_user_id"),
                            senderId,
                            rs.getString("notification_type"),
                            groupId,
                            rs.getString("title"),
                            rs.getString("message"),
                            rs.getBoolean("is_read"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public int countUnread(long recipientUserId) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM notifications "
                + "WHERE recipient_user_id = ? AND is_read = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, recipientUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        }
        return 0;
    }

    @Override
    public void markAllAsRead(long recipientUserId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE "
                + "WHERE recipient_user_id = ? AND is_read = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, recipientUserId);
            ps.executeUpdate();
        }
    }

    @Override
    public void unlinkSender(Connection conn, long userId) throws SQLException {
        String sql = "UPDATE notifications SET sender_user_id = NULL WHERE sender_user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }
}
