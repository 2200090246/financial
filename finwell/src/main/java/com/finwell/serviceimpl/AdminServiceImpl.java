package com.finwell.serviceimpl;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.ConsultationDAO;
import com.finwell.dao.NotificationDAO;
import com.finwell.dao.UserDAO;
import com.finwell.daoimpl.AuditLogDAOImpl;
import com.finwell.daoimpl.ConsultationDAOImpl;
import com.finwell.daoimpl.NotificationDAOImpl;
import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.AuditLogs;
import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.Notifications;
import com.finwell.entity.Users;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.DuplicateResourceException;
import com.finwell.exception.FinWellException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.AdminService;
import com.finwell.service.AdvisoryService;
import com.finwell.service.PasswordUtil;

/**
 * Implementation of {@link AdminService}.
 */
public class AdminServiceImpl implements AdminService {

    private final UserDAO userDAO = new UserDAOImpl();
    private final ConsultationDAO consultationDAO = new ConsultationDAOImpl();
    private final NotificationDAO notificationDAO = new NotificationDAOImpl();
    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public Users createAdvisor(long adminId, String fullName, String email, String phone,
                               String password, String employeeCode, String specialization)
            throws FinWellException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Advisor full name is required.");
        }
        if (email == null || !email.contains("@")) {
            throw new ValidationException("A valid email address is required.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new ValidationException("Phone number is required.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (employeeCode == null || employeeCode.trim().isEmpty()) {
            throw new ValidationException("Employee code is required.");
        }
        String spec = specialization != null ? specialization.trim().toUpperCase() : "GENERAL";
        if (!AdvisoryService.VALID_SPECIALIZATIONS.contains(spec)) {
            throw new ValidationException(
                    "Invalid specialization. Allowed: " + AdvisoryService.VALID_SPECIALIZATIONS);
        }

        String normalizedEmail = email.trim().toLowerCase();
        try {
            if (userDAO.findByEmail(normalizedEmail) != null) {
                throw new DuplicateResourceException("DUPLICATE_EMAIL", "Email is already registered.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to verify email uniqueness: " + e.getMessage(), e);
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Users advisor = new Users(0L, "ADVISOR", normalizedEmail,
                    PasswordUtil.hashPassword(password), fullName.trim(), phone.trim(), "ACTIVE");
            long advisorId = userDAO.insertUser(conn, advisor);
            advisor.setUserId(advisorId);

            userDAO.insertCompanyProfile(conn,
                    new CompanyProfiles(advisorId, employeeCode.trim().toUpperCase(), spec));
            auditLogDAO.insertLog(conn, adminId, "ADVISOR_CREATED", "users", advisorId);

            conn.commit();
            return advisor;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Failed to create advisor: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DBConnection.closeConnection(conn);
            }
        }
    }

    @Override
    public List<AdvisorStatsDTO> getAllAdvisorsWithStats() throws FinWellException {
        try {
            return consultationDAO.findAllAdvisorsWithStats();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load advisor stats: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateAdvisorStatus(long adminId, long advisorId, String newStatus)
            throws FinWellException {
        String status = newStatus != null ? newStatus.trim().toUpperCase() : "";
        if (!Set.of("ACTIVE", "INACTIVE", "SUSPENDED").contains(status)) {
            throw new ValidationException("Status must be ACTIVE, INACTIVE, or SUSPENDED.");
        }
        try {
            Users target = userDAO.findById(advisorId);
            if (target == null || !"ADVISOR".equals(target.getRole())) {
                throw new ResourceNotFoundException("Advisor account not found.");
            }
            userDAO.updateUserStatus(advisorId, status);
            auditLogDAO.insertLog(adminId, "ADVISOR_STATUS_" + status, "users", advisorId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update advisor status: " + e.getMessage(), e);
        }
    }

    @Override
    public int countProtectedConsultationsForAdvisor(long advisorId) throws FinWellException {
        try {
            Users target = userDAO.findById(advisorId);
            if (target == null || !"ADVISOR".equals(target.getRole())) {
                throw new ResourceNotFoundException("Advisor account not found.");
            }
            return consultationDAO.countReviewedOrCompletedByAdvisor(advisorId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to inspect advisor consultations: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteAdvisor(long adminId, long advisorId, boolean forceDeleteHistory)
            throws FinWellException {
        int protectedCount;
        try {
            Users target = userDAO.findById(advisorId);
            if (target == null || !"ADVISOR".equals(target.getRole())) {
                throw new ResourceNotFoundException("Advisor account not found.");
            }
            protectedCount = consultationDAO.countReviewedOrCompletedByAdvisor(advisorId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to validate advisor deletion: " + e.getMessage(), e);
        }

        if (protectedCount > 0 && !forceDeleteHistory) {
            throw new ValidationException(
                    "Advisor #" + advisorId + " has " + protectedCount
                            + " reviewed/completed consultation(s). Set status to INACTIVE instead, "
                            + "or confirm force deletion to also remove that history.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (protectedCount > 0) {
                consultationDAO.deleteReviewedOrCompletedByAdvisor(conn, advisorId);
            }
            consultationDAO.reopenUnreviewedByAdvisor(conn, advisorId);
            auditLogDAO.unlinkActor(conn, advisorId);
            notificationDAO.unlinkSender(conn, advisorId);
            userDAO.deleteCompanyProfile(conn, advisorId);
            userDAO.deleteUserById(conn, advisorId);
            auditLogDAO.insertLog(conn, adminId, "ADVISOR_DELETED", "users", advisorId);

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Failed to delete advisor: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DBConnection.closeConnection(conn);
            }
        }
    }

    @Override
    public void sendAdminMessage(long adminId, long recipientUserId, String notificationType,
                                 String title, String message) throws FinWellException {
        String type = notificationType != null ? notificationType.trim().toUpperCase() : "ADMIN_NOTICE";
        if (!Set.of("ADMIN_WARNING", "ADMIN_NOTICE").contains(type)) {
            throw new ValidationException("Type must be ADMIN_WARNING or ADMIN_NOTICE.");
        }
        if (title == null || title.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            throw new ValidationException("Title and message are required.");
        }
        try {
            Users recipient = userDAO.findById(recipientUserId);
            if (recipient == null) {
                throw new ResourceNotFoundException("Recipient user not found.");
            }
            long notifId = notificationDAO.insertNotification(new Notifications(
                    0L, recipientUserId, adminId, type, null, title.trim(), message.trim(), false, null));
            auditLogDAO.insertLog(adminId, type + "_SENT", "notifications", notifId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to send message: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Users> getAllUsers() throws FinWellException {
        try {
            return userDAO.findAllUsers();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list users: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AuditLogs> getRecentAuditLogs(int limit) throws FinWellException {
        try {
            return auditLogDAO.findRecent(Math.max(1, limit));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load audit logs: " + e.getMessage(), e);
        }
    }
}
