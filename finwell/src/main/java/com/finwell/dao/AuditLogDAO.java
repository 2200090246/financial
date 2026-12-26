package com.finwell.dao;

import com.finwell.entity.AuditLogs;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code audit_logs}.
 */
public interface AuditLogDAO {

    void insertLog(Long actorUserId, String action, String entityType, Long entityId);

    void insertLog(Connection conn, Long actorUserId, String action,
                   String entityType, Long entityId) throws SQLException;

    void unlinkActor(Connection conn, long userId) throws SQLException;

    List<AuditLogs> findRecent(int limit) throws SQLException;
}
