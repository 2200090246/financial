package com.finwell.dao;

import com.finwell.entity.Notifications;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code notifications}.
 */
public interface NotificationDAO {

    long insertNotification(Notifications n) throws SQLException;

    int insertBroadcastBatch(Connection conn, List<Long> recipientUserIds, long senderUserId,
                             String type, String title, String message) throws SQLException;

    List<Notifications> findByRecipient(long recipientUserId) throws SQLException;

    int countUnread(long recipientUserId) throws SQLException;

    void markAllAsRead(long recipientUserId) throws SQLException;

    void unlinkSender(Connection conn, long userId) throws SQLException;
}
