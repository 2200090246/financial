package com.finwell.daoimpl;

import com.finwell.dao.UserDAO;
import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;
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
 * Pure JDBC implementation of {@link UserDAO}.
 */
public class UserDAOImpl implements UserDAO {

    @Override
    public long insertUser(Connection conn, Users user) throws SQLException {
        String sql = "INSERT INTO users (role, email, password_hash, full_name, phone, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getRole());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated user_id.");
    }

    @Override
    public Users findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id, role, email, password_hash, full_name, phone, status "
                + "FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Users findById(long userId) throws SQLException {
        String sql = "SELECT user_id, role, email, password_hash, full_name, phone, status "
                + "FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean existsByIdAndRole(long userId, String role) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND role = ? AND status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean updateUserStatus(long userId, String newStatus) throws SQLException {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean updatePasswordHash(long userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<Users> findAllByRole(String role) throws SQLException {
        String sql = "SELECT user_id, role, email, password_hash, full_name, phone, status "
                + "FROM users WHERE role = ? ORDER BY user_id ASC";
        List<Users> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Users> findAllUsers() throws SQLException {
        String sql = "SELECT user_id, role, email, password_hash, full_name, phone, status "
                + "FROM users ORDER BY user_id ASC";
        List<Users> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    @Override
    public void upsertUserProfile(UserProfiles profile) throws SQLException {
        String sql = "INSERT INTO user_profiles (user_id, date_of_birth, monthly_income_declared) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT (user_id) DO UPDATE SET "
                + "date_of_birth = EXCLUDED.date_of_birth, "
                + "monthly_income_declared = EXCLUDED.monthly_income_declared";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, profile.getUserId());
            ps.setDate(2, profile.getDateOfBirth());
            if (profile.getMonthlyIncomeDeclared() != null) {
                ps.setDouble(3, profile.getMonthlyIncomeDeclared());
            } else {
                ps.setNull(3, Types.NUMERIC);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public UserProfiles findUserProfile(long userId) throws SQLException {
        String sql = "SELECT user_id, date_of_birth, monthly_income_declared "
                + "FROM user_profiles WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double income = rs.getDouble("monthly_income_declared");
                    Double incomeObj = rs.wasNull() ? null : income;
                    return new UserProfiles(
                            rs.getLong("user_id"),
                            rs.getDate("date_of_birth"),
                            incomeObj
                    );
                }
            }
        }
        return null;
    }

    @Override
    public void insertCompanyProfile(Connection conn, CompanyProfiles profile) throws SQLException {
        String sql = "INSERT INTO company_profiles (staff_id, employee_code, specialization) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, profile.getStaffId());
            ps.setString(2, profile.getEmployeeCode());
            ps.setString(3, profile.getSpecialization());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean deleteCompanyProfile(Connection conn, long staffId) throws SQLException {
        String sql = "DELETE FROM company_profiles WHERE staff_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, staffId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteUserById(Connection conn, long userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public CompanyProfiles findCompanyProfile(long staffId) throws SQLException {
        String sql = "SELECT staff_id, employee_code, specialization FROM company_profiles WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CompanyProfiles(
                            rs.getLong("staff_id"),
                            rs.getString("employee_code"),
                            rs.getString("specialization")
                    );
                }
            }
        }
        return null;
    }

    private Users mapUser(ResultSet rs) throws SQLException {
        return new Users(
                rs.getLong("user_id"),
                rs.getString("role"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("status")
        );
    }
}
