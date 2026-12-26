package com.finwell.dao;

import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code users}, {@code user_profiles}, and {@code company_profiles}.
 */
public interface UserDAO {

    long insertUser(Connection conn, Users user) throws SQLException;

    Users findByEmail(String email) throws SQLException;

    Users findById(long userId) throws SQLException;

    boolean existsByIdAndRole(long userId, String role) throws SQLException;

    boolean updateUserStatus(long userId, String newStatus) throws SQLException;

    boolean updatePasswordHash(long userId, String newPasswordHash) throws SQLException;

    List<Users> findAllByRole(String role) throws SQLException;

    List<Users> findAllUsers() throws SQLException;

    void upsertUserProfile(UserProfiles profile) throws SQLException;

    UserProfiles findUserProfile(long userId) throws SQLException;

    void insertCompanyProfile(Connection conn, CompanyProfiles profile) throws SQLException;

    boolean deleteCompanyProfile(Connection conn, long staffId) throws SQLException;

    boolean deleteUserById(Connection conn, long userId) throws SQLException;

    CompanyProfiles findCompanyProfile(long staffId) throws SQLException;
}
