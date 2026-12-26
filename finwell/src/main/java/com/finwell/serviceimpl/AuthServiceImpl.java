package com.finwell.serviceimpl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.UserDAO;
import com.finwell.daoimpl.AuditLogDAOImpl;
import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;
import com.finwell.exception.AuthenticationException;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.DuplicateResourceException;
import com.finwell.exception.FinWellException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.exception.ValidationException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.AuthService;
import com.finwell.service.PasswordUtil;

/**
 * Implementation of {@link AuthService}.
 */
public class AuthServiceImpl implements AuthService {

    private final UserDAO userDAO = new UserDAOImpl();
    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public Users registerUser(String fullName, String email, String phone, String password)
            throws FinWellException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Full name is required.");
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

        String normalizedEmail = email.trim().toLowerCase();
        try {
            if (userDAO.findByEmail(normalizedEmail) != null) {
                throw new DuplicateResourceException("DUPLICATE_EMAIL", "An account with this email already exists.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to verify email uniqueness: " + e.getMessage(), e);
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Users user = new Users();
            user.setRole("USER");
            user.setEmail(normalizedEmail);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setFullName(fullName.trim());
            user.setPhone(phone.trim());
            user.setStatus("ACTIVE");

            long userId = userDAO.insertUser(conn, user);
            user.setUserId(userId);
            auditLogDAO.insertLog(conn, userId, "USER_REGISTERED", "users", userId);

            conn.commit();
            return user;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Failed to register user: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public Users login(String email, String password) throws FinWellException {
        if (email == null || password == null) {
            throw new AuthenticationException("Email and password are required.");
        }
        try {
            Users user = userDAO.findByEmail(email.trim().toLowerCase());
            if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
                throw new AuthenticationException("Invalid email or password.");
            }
            if (!"ACTIVE".equals(user.getStatus())) {
                throw new AuthenticationException("ACCOUNT_DISABLED",
                        "Your account is currently " + user.getStatus() + ". Please contact Admin.");
            }
            auditLogDAO.insertLog(user.getUserId(), "USER_LOGIN", "users", user.getUserId());
            return user;
        } catch (SQLException e) {
            throw new DatabaseException("Login failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void changePassword(long userId, String currentPassword, String newPassword, String confirmPassword)
            throws FinWellException {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new ValidationException("Current password is required.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new ValidationException("New password must be at least 6 characters.");
        }
        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            throw new ValidationException("New password and confirm password do not match.");
        }
        if (currentPassword.equals(newPassword)) {
            throw new ValidationException("New password must be different from your current password.");
        }
        try {
            Users user = userDAO.findById(userId);
            if (user == null) {
                throw new ResourceNotFoundException("User account not found.");
            }
            if (!PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
                throw new AuthenticationException("Current password is incorrect.");
            }
            String newHash = PasswordUtil.hashPassword(newPassword);
            if (!userDAO.updatePasswordHash(userId, newHash)) {
                throw new ResourceNotFoundException("Failed to update password; user not found.");
            }
            user.setPasswordHash(newHash);
            auditLogDAO.insertLog(userId, "PASSWORD_CHANGED", "users", userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to change password: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveUserProfile(long userId, Date dateOfBirth, Double monthlyIncomeDeclared)
            throws FinWellException {
        if (dateOfBirth == null) {
            throw new ValidationException("Date of birth is required.");
        }
        if (monthlyIncomeDeclared != null && monthlyIncomeDeclared < 0) {
            throw new ValidationException("Monthly income cannot be negative.");
        }
        try {
            userDAO.upsertUserProfile(new UserProfiles(
                    userId, dateOfBirth, monthlyIncomeDeclared));
            auditLogDAO.insertLog(userId, "PROFILE_UPDATED", "user_profiles", userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save profile: " + e.getMessage(), e);
        }
    }

    @Override
    public UserProfiles getUserProfile(long userId) throws FinWellException {
        try {
            return userDAO.findUserProfile(userId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load profile: " + e.getMessage(), e);
        }
    }

    @Override
    public CompanyProfiles getCompanyProfile(long staffId) throws FinWellException {
        try {
            return userDAO.findCompanyProfile(staffId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load staff profile: " + e.getMessage(), e);
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            DBConnection.closeConnection(conn);
        }
    }
}
