package com.finwell.serviceimpl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.finwell.dao.ActionPlanDAO;
import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.ConsultationDAO;
import com.finwell.dao.NotificationDAO;
import com.finwell.dao.UserDAO;
import com.finwell.daoimpl.ActionPlanDAOImpl;
import com.finwell.daoimpl.AuditLogDAOImpl;
import com.finwell.daoimpl.ConsultationDAOImpl;
import com.finwell.daoimpl.NotificationDAOImpl;
import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.dto.AdvisorQueueItemDTO;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.ActionPlanItems;
import com.finwell.entity.ActionPlans;
import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.ConsultationRequests;
import com.finwell.entity.Notifications;
import com.finwell.exception.AlreadyAcceptedException;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.FinWellException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.exception.UnauthorizedAccessException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.AdvisoryService;

/**
 * Implementation of {@link AdvisoryService}.
 */
public class AdvisoryServiceImpl implements AdvisoryService {

    private final ConsultationDAO consultationDAO = new ConsultationDAOImpl();
    private final ActionPlanDAO actionPlanDAO = new ActionPlanDAOImpl();
    private final NotificationDAO notificationDAO = new NotificationDAOImpl();
    private final UserDAO userDAO = new UserDAOImpl();
    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public long createConsultationRequest(long userId, String specialization, String description)
            throws FinWellException {
        if (specialization == null) {
            throw new ValidationException("Specialization is required.");
        }
        String spec = specialization.trim().toUpperCase();
        if (!VALID_SPECIALIZATIONS.contains(spec)) {
            throw new ValidationException(
                    "Invalid specialization. Allowed: " + VALID_SPECIALIZATIONS);
        }
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Please describe what you need help with.");
        }
        try {
            ConsultationRequests req = new ConsultationRequests();
            req.setUserId(userId);
            req.setSpecialization(spec);
            req.setDescription(description.trim());
            long id = consultationDAO.createRequest(req);
            auditLogDAO.insertLog(userId, "CONSULTATION_REQUESTED", "consultation_requests", id);
            return id;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create consultation request: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ConsultationRequests> getUserConsultations(long userId) throws FinWellException {
        try {
            return consultationDAO.findByUser(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load consultations: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AdvisorQueueItemDTO> getOpenRequestsForAdvisor(long advisorId) throws FinWellException {
        try {
            CompanyProfiles cp = userDAO.findCompanyProfile(advisorId);
            if (cp == null) {
                throw new ResourceNotFoundException("Advisor company profile not found.");
            }
            return consultationDAO.findOpenRequestsBySpecialization(cp.getSpecialization());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load open requests: " + e.getMessage(), e);
        }
    }

    @Override
    public void acceptRequest(long advisorId, long consultationId) throws FinWellException {
        try {
            if (!userDAO.existsByIdAndRole(advisorId, "ADVISOR")) {
                throw new UnauthorizedAccessException("Only active advisors can accept requests.");
            }
            CompanyProfiles cp = userDAO.findCompanyProfile(advisorId);
            ConsultationRequests req = consultationDAO.findById(consultationId);
            if (req == null) {
                throw new ResourceNotFoundException("Consultation request not found.");
            }
            if (cp != null && !cp.getSpecialization().equals(req.getSpecialization())) {
                throw new UnauthorizedAccessException(
                        "This request requires specialization " + req.getSpecialization() + ".");
            }
            boolean won = consultationDAO.acceptRequestAtomically(consultationId, advisorId);
            if (!won) {
                throw new AlreadyAcceptedException(
                        "This request has already been accepted by another advisor or is no longer open.");
            }
            notificationDAO.insertNotification(new Notifications(
                    0L, req.getUserId(), advisorId, "REQUEST_UPDATE", null,
                    "Advisor Assigned",
                    "Your consultation request #" + consultationId + " has been accepted by an advisor.",
                    false, null));
            auditLogDAO.insertLog(advisorId, "CONSULTATION_ACCEPTED", "consultation_requests", consultationId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to accept request: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AdvisorQueueItemDTO> getPrioritizedQueue(long advisorId) throws FinWellException {
        try {
            return consultationDAO.findAssignedQueuePrioritized(advisorId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load advisor queue: " + e.getMessage(), e);
        }
    }

    @Override
    public AdvisorStatsDTO getAdvisorStats(long advisorId) throws FinWellException {
        try {
            AdvisorStatsDTO stats = consultationDAO.getAdvisorStats(advisorId);
            if (stats == null) {
                throw new ResourceNotFoundException("Advisor stats not found.");
            }
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load advisor stats: " + e.getMessage(), e);
        }
    }

    @Override
    public void markReviewed(long advisorId, long consultationId) throws FinWellException {
        try {
            if (!consultationDAO.markReviewed(consultationId, advisorId)) {
                throw new ResourceNotFoundException(
                        "Consultation not found, not assigned to you, or not in ACCEPTED status.");
            }
            auditLogDAO.insertLog(advisorId, "CONSULTATION_REVIEWED", "consultation_requests", consultationId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to mark consultation reviewed: " + e.getMessage(), e);
        }
    }

    @Override
    public long createActionPlan(long advisorId, long consultationId, String recommendations)
            throws FinWellException {
        if (recommendations == null || recommendations.trim().isEmpty()) {
            throw new ValidationException("Recommendations text is required.");
        }
        try {
            ConsultationRequests req = consultationDAO.findById(consultationId);
            if (req == null || req.getAdvisorId() == null || req.getAdvisorId() != advisorId) {
                throw new UnauthorizedAccessException("You are not assigned to this consultation.");
            }
            long planId = actionPlanDAO.createActionPlan(new ActionPlans(
                    0L, consultationId, recommendations.trim(), "ACTIVE"));
            consultationDAO.markReviewed(consultationId, advisorId);
            auditLogDAO.insertLog(advisorId, "ACTION_PLAN_CREATED", "action_plans", planId);
            return planId;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create action plan: " + e.getMessage(), e);
        }
    }

    @Override
    public long addActionPlanItem(long advisorId, long planId, String description, Date dueDate)
            throws FinWellException {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Action item description is required.");
        }
        try {
            long itemId = actionPlanDAO.addActionPlanItem(new ActionPlanItems(
                    0L, planId, description.trim(), dueDate, "PENDING"));
            auditLogDAO.insertLog(advisorId, "ACTION_ITEM_ADDED", "action_plan_items", itemId);
            return itemId;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add action item: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ActionPlans> getActionPlans(long consultationId) throws FinWellException {
        try {
            return actionPlanDAO.findPlansByConsultation(consultationId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load action plans: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ActionPlanItems> getActionPlanItems(long planId) throws FinWellException {
        try {
            return actionPlanDAO.findItemsByPlan(planId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load action plan items: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateActionPlanItemStatus(long userId, long itemId, String status) throws FinWellException {
        String s = status != null ? status.trim().toUpperCase() : "";
        if (!Set.of("PENDING", "IN_PROGRESS", "DONE").contains(s)) {
            throw new ValidationException("Status must be PENDING, IN_PROGRESS, or DONE.");
        }
        try {
            if (!actionPlanDAO.updateItemStatus(itemId, s)) {
                throw new ResourceNotFoundException("Action plan item not found.");
            }
            auditLogDAO.insertLog(userId, "ACTION_ITEM_STATUS_" + s, "action_plan_items", itemId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update action item: " + e.getMessage(), e);
        }
    }

    @Override
    public void completeConsultation(long advisorId, long consultationId) throws FinWellException {
        try {
            ConsultationRequests req = consultationDAO.findById(consultationId);
            if (!consultationDAO.markCompleted(consultationId, advisorId)) {
                throw new ResourceNotFoundException(
                        "Consultation not found, not assigned to you, or not in ACCEPTED status.");
            }
            if (req != null) {
                notificationDAO.insertNotification(new Notifications(
                        0L, req.getUserId(), advisorId, "REQUEST_UPDATE", null,
                        "Consultation Completed",
                        "Your consultation #" + consultationId + " is complete. Please rate your advisor.",
                        false, null));
            }
            auditLogDAO.insertLog(advisorId, "CONSULTATION_COMPLETED", "consultation_requests", consultationId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to complete consultation: " + e.getMessage(), e);
        }
    }

    @Override
    public void submitFeedback(long userId, long consultationId, short rating, String comment)
            throws FinWellException {
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5.");
        }
        try {
            String cleanComment = (comment != null && !comment.trim().isEmpty()) ? comment.trim() : null;
            if (!consultationDAO.submitFeedback(consultationId, userId, rating, cleanComment)) {
                throw new ValidationException(
                        "Feedback can only be submitted on your own COMPLETED consultations.");
            }
            auditLogDAO.insertLog(userId, "ADVISOR_FEEDBACK_SUBMITTED", "consultation_requests", consultationId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to submit feedback: " + e.getMessage(), e);
        }
    }

    @Override
    public int broadcastToAssignedUsers(long advisorId, String title, String message)
            throws FinWellException {
        if (title == null || title.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            throw new ValidationException("Title and message are required.");
        }
        Connection conn = null;
        try {
            List<Long> recipients = consultationDAO.findDistinctAssignedUserIds(advisorId);
            if (recipients.isEmpty()) {
                return 0;
            }
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int sent = notificationDAO.insertBroadcastBatch(
                    conn, recipients, advisorId, "ADVISOR_BROADCAST", title.trim(), message.trim());
            auditLogDAO.insertLog(conn, advisorId, "ADVISOR_BROADCAST_SENT", "notifications", null);

            conn.commit();
            return sent;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Failed to send broadcast: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DBConnection.closeConnection(conn);
            }
        }
    }

    @Override
    public List<Notifications> getNotifications(long userId, boolean markRead) throws FinWellException {
        try {
            List<Notifications> list = notificationDAO.findByRecipient(userId);
            if (markRead && !list.isEmpty()) {
                notificationDAO.markAllAsRead(userId);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load notifications: " + e.getMessage(), e);
        }
    }
}
