package com.finwell.daoimpl;

import com.finwell.dao.ConsultationDAO;
import com.finwell.dto.AdvisorQueueItemDTO;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.ConsultationRequests;
import com.finwell.jdbc.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure JDBC implementation of {@link ConsultationDAO}.
 */
public class ConsultationDAOImpl implements ConsultationDAO {

    @Override
    public long createRequest(ConsultationRequests req) throws SQLException {
        String sql = "INSERT INTO consultation_requests (user_id, specialization, description, status) "
                + "VALUES (?, ?, ?, 'REQUESTED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, req.getUserId());
            ps.setString(2, req.getSpecialization());
            ps.setString(3, req.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated consultation_id.");
    }

    @Override
    public ConsultationRequests findById(long consultationId) throws SQLException {
        String sql = "SELECT consultation_id, user_id, specialization, description, status, "
                + "requested_at, advisor_id, accepted_at, reviewed_at, completed_at, "
                + "feedback_rating, feedback_comment "
                + "FROM consultation_requests WHERE consultation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapConsultation(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<AdvisorQueueItemDTO> findOpenRequestsBySpecialization(String specialization) throws SQLException {
        String sql = "SELECT cr.consultation_id, cr.user_id, u.full_name, u.email, "
                + "cr.specialization, cr.description, cr.status, ws.score AS latest_score, "
                + "cr.requested_at, cr.accepted_at, cr.reviewed_at, cr.completed_at, "
                + "cr.feedback_rating, cr.feedback_comment "
                + "FROM consultation_requests cr "
                + "JOIN users u ON cr.user_id = u.user_id "
                + "LEFT JOIN LATERAL ( "
                + "    SELECT score FROM wellness_scores "
                + "    WHERE user_id = cr.user_id "
                + "    ORDER BY calculated_at DESC, score_id DESC LIMIT 1 "
                + ") ws ON TRUE "
                + "WHERE cr.status = 'REQUESTED' AND cr.specialization = ? "
                + "ORDER BY ws.score ASC NULLS LAST, cr.requested_at ASC";
        List<AdvisorQueueItemDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specialization);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQueueItem(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean acceptRequestAtomically(long consultationId, long advisorId) throws SQLException {
        String sql = "UPDATE consultation_requests "
                + "SET advisor_id = ?, status = 'ACCEPTED', accepted_at = now() "
                + "WHERE consultation_id = ? AND status = 'REQUESTED' AND advisor_id IS NULL AND user_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            ps.setLong(2, consultationId);
            ps.setLong(3, advisorId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean markReviewed(long consultationId, long advisorId) throws SQLException {
        String sql = "UPDATE consultation_requests "
                + "SET reviewed_at = COALESCE(reviewed_at, now()) "
                + "WHERE consultation_id = ? AND advisor_id = ? AND status = 'ACCEPTED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ps.setLong(2, advisorId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean markCompleted(long consultationId, long advisorId) throws SQLException {
        String sql = "UPDATE consultation_requests "
                + "SET reviewed_at = COALESCE(reviewed_at, now()), status = 'COMPLETED', completed_at = now() "
                + "WHERE consultation_id = ? AND advisor_id = ? AND status = 'ACCEPTED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ps.setLong(2, advisorId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cancelRequest(long consultationId, long userId) throws SQLException {
        String sql = "UPDATE consultation_requests SET status = 'CANCELLED' "
                + "WHERE consultation_id = ? AND user_id = ? AND status = 'REQUESTED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean submitFeedback(long consultationId, long userId, short rating,
                                  String comment) throws SQLException {
        String sql = "UPDATE consultation_requests "
                + "SET feedback_rating = ?, feedback_comment = ? "
                + "WHERE consultation_id = ? AND user_id = ? AND status = 'COMPLETED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setShort(1, rating);
            ps.setString(2, comment);
            ps.setLong(3, consultationId);
            ps.setLong(4, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<ConsultationRequests> findByUser(long userId) throws SQLException {
        String sql = "SELECT consultation_id, user_id, specialization, description, status, "
                + "requested_at, advisor_id, accepted_at, reviewed_at, completed_at, "
                + "feedback_rating, feedback_comment "
                + "FROM consultation_requests WHERE user_id = ? ORDER BY requested_at DESC";
        List<ConsultationRequests> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapConsultation(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<AdvisorQueueItemDTO> findAssignedQueuePrioritized(long advisorId) throws SQLException {
        String sql = "SELECT cr.consultation_id, cr.user_id, u.full_name, u.email, "
                + "cr.specialization, cr.description, cr.status, ws.score AS latest_score, "
                + "cr.requested_at, cr.accepted_at, cr.reviewed_at, cr.completed_at, "
                + "cr.feedback_rating, cr.feedback_comment "
                + "FROM consultation_requests cr "
                + "JOIN users u ON cr.user_id = u.user_id "
                + "LEFT JOIN LATERAL ( "
                + "    SELECT score FROM wellness_scores "
                + "    WHERE user_id = cr.user_id "
                + "    ORDER BY calculated_at DESC, score_id DESC LIMIT 1 "
                + ") ws ON TRUE "
                + "WHERE cr.advisor_id = ? AND cr.status IN ('ACCEPTED', 'COMPLETED') "
                + "ORDER BY CASE WHEN cr.status = 'ACCEPTED' AND cr.reviewed_at IS NULL THEN 0 "
                + "              WHEN cr.status = 'ACCEPTED' THEN 1 ELSE 2 END, "
                + "         ws.score ASC NULLS LAST, cr.accepted_at ASC";
        List<AdvisorQueueItemDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQueueItem(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Long> findDistinctAssignedUserIds(long advisorId) throws SQLException {
        String sql = "SELECT DISTINCT user_id FROM consultation_requests "
                + "WHERE advisor_id = ? AND status IN ('ACCEPTED', 'COMPLETED')";
        List<Long> userIds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getLong("user_id"));
                }
            }
        }
        return userIds;
    }

    @Override
    public AdvisorStatsDTO getAdvisorStats(long advisorId) throws SQLException {
        String sql = "SELECT u.user_id, u.full_name, u.email, u.status, "
                + "cp.employee_code, cp.specialization, "
                + "COUNT(cr.consultation_id) AS total_assigned, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.reviewed_at IS NOT NULL) AS reviewed_count, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.reviewed_at IS NULL AND cr.status = 'ACCEPTED') AS not_reviewed_count, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.status = 'COMPLETED') AS completed_count, "
                + "AVG(cr.feedback_rating) AS avg_rating, "
                + "COUNT(cr.feedback_rating) AS feedback_count "
                + "FROM users u "
                + "LEFT JOIN company_profiles cp ON cp.staff_id = u.user_id "
                + "LEFT JOIN consultation_requests cr ON cr.advisor_id = u.user_id "
                + "     AND cr.status IN ('ACCEPTED', 'COMPLETED') "
                + "WHERE u.user_id = ? AND u.role = 'ADVISOR' "
                + "GROUP BY u.user_id, u.full_name, u.email, u.status, cp.employee_code, cp.specialization";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAdvisorStats(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<AdvisorStatsDTO> findAllAdvisorsWithStats() throws SQLException {
        String sql = "SELECT u.user_id, u.full_name, u.email, u.status, "
                + "cp.employee_code, cp.specialization, "
                + "COUNT(cr.consultation_id) AS total_assigned, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.reviewed_at IS NOT NULL) AS reviewed_count, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.reviewed_at IS NULL AND cr.status = 'ACCEPTED') AS not_reviewed_count, "
                + "COUNT(cr.consultation_id) FILTER (WHERE cr.status = 'COMPLETED') AS completed_count, "
                + "AVG(cr.feedback_rating) AS avg_rating, "
                + "COUNT(cr.feedback_rating) AS feedback_count "
                + "FROM users u "
                + "LEFT JOIN company_profiles cp ON cp.staff_id = u.user_id "
                + "LEFT JOIN consultation_requests cr ON cr.advisor_id = u.user_id "
                + "     AND cr.status IN ('ACCEPTED', 'COMPLETED') "
                + "WHERE u.role = 'ADVISOR' "
                + "GROUP BY u.user_id, u.full_name, u.email, u.status, cp.employee_code, cp.specialization "
                + "ORDER BY u.user_id ASC";
        List<AdvisorStatsDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapAdvisorStats(rs));
            }
        }
        return list;
    }

    @Override
    public int countReviewedOrCompletedByAdvisor(long advisorId) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM consultation_requests "
                + "WHERE advisor_id = ? AND (status = 'COMPLETED' OR reviewed_at IS NOT NULL)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        }
        return 0;
    }

    @Override
    public int reopenUnreviewedByAdvisor(Connection conn, long advisorId) throws SQLException {
        String sql = "UPDATE consultation_requests "
                + "SET advisor_id = NULL, status = 'REQUESTED', accepted_at = NULL "
                + "WHERE advisor_id = ? AND status = 'ACCEPTED' AND reviewed_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, advisorId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int deleteReviewedOrCompletedByAdvisor(Connection conn, long advisorId) throws SQLException {
        String deletePlansSql = "DELETE FROM action_plans "
                + "WHERE consultation_id IN ("
                + "    SELECT consultation_id FROM consultation_requests "
                + "    WHERE advisor_id = ? AND (status = 'COMPLETED' OR reviewed_at IS NOT NULL)"
                + ")";
        try (PreparedStatement ps = conn.prepareStatement(deletePlansSql)) {
            ps.setLong(1, advisorId);
            ps.executeUpdate();
        }
        String deleteConsultationsSql = "DELETE FROM consultation_requests "
                + "WHERE advisor_id = ? AND (status = 'COMPLETED' OR reviewed_at IS NOT NULL)";
        try (PreparedStatement ps = conn.prepareStatement(deleteConsultationsSql)) {
            ps.setLong(1, advisorId);
            return ps.executeUpdate();
        }
    }

    private ConsultationRequests mapConsultation(ResultSet rs) throws SQLException {
        long advisorVal = rs.getLong("advisor_id");
        Long advisorId = rs.wasNull() ? null : advisorVal;
        short ratingVal = rs.getShort("feedback_rating");
        Short rating = rs.wasNull() ? null : ratingVal;
        return new ConsultationRequests(
                rs.getLong("consultation_id"),
                rs.getLong("user_id"),
                rs.getString("specialization"),
                rs.getString("description"),
                rs.getString("status"),
                rs.getTimestamp("requested_at"),
                advisorId,
                rs.getTimestamp("accepted_at"),
                rs.getTimestamp("reviewed_at"),
                rs.getTimestamp("completed_at"),
                rating,
                rs.getString("feedback_comment")
        );
    }

    private AdvisorQueueItemDTO mapQueueItem(ResultSet rs) throws SQLException {
        AdvisorQueueItemDTO dto = new AdvisorQueueItemDTO();
        dto.setConsultationId(rs.getLong("consultation_id"));
        dto.setUserId(rs.getLong("user_id"));
        dto.setUserFullName(rs.getString("full_name"));
        dto.setUserEmail(rs.getString("email"));
        dto.setSpecialization(rs.getString("specialization"));
        dto.setDescription(rs.getString("description"));
        dto.setStatus(rs.getString("status"));
        short scoreVal = rs.getShort("latest_score");
        dto.setLatestWellnessScore(rs.wasNull() ? null : scoreVal);
        dto.setRequestedAt(rs.getTimestamp("requested_at"));
        dto.setAcceptedAt(rs.getTimestamp("accepted_at"));
        dto.setReviewedAt(rs.getTimestamp("reviewed_at"));
        dto.setCompletedAt(rs.getTimestamp("completed_at"));
        short ratingVal = rs.getShort("feedback_rating");
        dto.setFeedbackRating(rs.wasNull() ? null : ratingVal);
        dto.setFeedbackComment(rs.getString("feedback_comment"));
        return dto;
    }

    private AdvisorStatsDTO mapAdvisorStats(ResultSet rs) throws SQLException {
        AdvisorStatsDTO dto = new AdvisorStatsDTO();
        dto.setAdvisorId(rs.getLong("user_id"));
        dto.setFullName(rs.getString("full_name"));
        dto.setEmail(rs.getString("email"));
        dto.setStatus(rs.getString("status"));
        dto.setEmployeeCode(rs.getString("employee_code"));
        dto.setSpecialization(rs.getString("specialization"));
        dto.setTotalAssigned(rs.getInt("total_assigned"));
        dto.setReviewedCount(rs.getInt("reviewed_count"));
        dto.setNotReviewedCount(rs.getInt("not_reviewed_count"));
        dto.setCompletedCount(rs.getInt("completed_count"));
        double avg = rs.getDouble("avg_rating");
        dto.setAverageRating(rs.wasNull() ? null : Math.round(avg * 100.0) / 100.0);
        dto.setFeedbackCount(rs.getInt("feedback_count"));
        return dto;
    }
}
