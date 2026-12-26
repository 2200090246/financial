package com.finwell.dao;

import com.finwell.dto.AdvisorQueueItemDTO;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.ConsultationRequests;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code consultation_requests}.
 */
public interface ConsultationDAO {

    long createRequest(ConsultationRequests req) throws SQLException;

    ConsultationRequests findById(long consultationId) throws SQLException;

    List<AdvisorQueueItemDTO> findOpenRequestsBySpecialization(String specialization) throws SQLException;

    boolean acceptRequestAtomically(long consultationId, long advisorId) throws SQLException;

    boolean markReviewed(long consultationId, long advisorId) throws SQLException;

    boolean markCompleted(long consultationId, long advisorId) throws SQLException;

    boolean cancelRequest(long consultationId, long userId) throws SQLException;

    boolean submitFeedback(long consultationId, long userId, short rating, String comment) throws SQLException;

    List<ConsultationRequests> findByUser(long userId) throws SQLException;

    List<AdvisorQueueItemDTO> findAssignedQueuePrioritized(long advisorId) throws SQLException;

    List<Long> findDistinctAssignedUserIds(long advisorId) throws SQLException;

    AdvisorStatsDTO getAdvisorStats(long advisorId) throws SQLException;

    List<AdvisorStatsDTO> findAllAdvisorsWithStats() throws SQLException;

    int countReviewedOrCompletedByAdvisor(long advisorId) throws SQLException;

    int reopenUnreviewedByAdvisor(Connection conn, long advisorId) throws SQLException;

    int deleteReviewedOrCompletedByAdvisor(Connection conn, long advisorId) throws SQLException;
}
