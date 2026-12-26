package com.finwell.testcase;

import com.finwell.daoimpl.UserDAOImpl;
import com.finwell.entity.Users;
import com.finwell.jdbc.DBConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Mockito unit tests for {@link UserDAOImpl} without requiring a live PostgreSQL database.
 */
@ExtendWith(MockitoExtension.class)
class MockUserDAOTest {

    private UserDAOImpl userDAO;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @BeforeEach
    void setUp() {
        userDAO = new UserDAOImpl();
    }

    private void stubMappedUserRow(long id, String role, String email, String hash,
                                   String name, String phone, String status) throws SQLException {
        when(resultSet.getLong("user_id")).thenReturn(id);
        when(resultSet.getString("role")).thenReturn(role);
        when(resultSet.getString("email")).thenReturn(email);
        when(resultSet.getString("password_hash")).thenReturn(hash);
        when(resultSet.getString("full_name")).thenReturn(name);
        when(resultSet.getString("phone")).thenReturn(phone);
        when(resultSet.getString("status")).thenReturn(status);
    }

    @Test
    @DisplayName("insertUser binds parameters, defaults status to ACTIVE, and returns generated ID")
    void insertUser_returnsGeneratedId() throws SQLException {
        Users user = new Users(null, "USER", "mahesh@test.com", "hashedPw", "Mahesh", "9000000001", null);

        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(10L);

        long generatedId = userDAO.insertUser(connection, user);

        assertEquals(10L, generatedId);
        verify(preparedStatement).setString(1, "USER");
        verify(preparedStatement).setString(2, "mahesh@test.com");
        verify(preparedStatement).setString(3, "hashedPw");
        verify(preparedStatement).setString(4, "Mahesh");
        verify(preparedStatement).setString(5, "9000000001");
        verify(preparedStatement).setString(6, "ACTIVE");
        verify(preparedStatement).executeUpdate();
    }

    @Test
    @DisplayName("insertUser throws SQLException when no generated key is returned")
    void insertUser_throwsWhenNoGeneratedKey() throws SQLException {
        Users user = new Users(null, "USER", "mahesh@test.com", "hashedPw", "Mahesh", "9000000001", "ACTIVE");

        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(preparedStatement);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        SQLException ex = assertThrows(SQLException.class, () -> userDAO.insertUser(connection, user));
        assertTrue(ex.getMessage().contains("generated user_id"));
    }

    @Test
    @DisplayName("findByEmail returns mapped Users object when record exists")
    void findByEmail_returnsMappedUser() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        stubMappedUserRow(5L, "USER", "rahul@test.com", "hash123", "Rahul Verma", "9000000001", "ACTIVE");

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            Users result = userDAO.findByEmail("rahul@test.com");

            assertNotNull(result);
            assertEquals(5L, result.getUserId());
            assertEquals("USER", result.getRole());
            assertEquals("rahul@test.com", result.getEmail());
            assertEquals("Rahul Verma", result.getFullName());
            assertEquals("ACTIVE", result.getStatus());
            verify(preparedStatement).setString(1, "rahul@test.com");
        }
    }

    @Test
    @DisplayName("findByEmail returns null when no user matches email")
    void findByEmail_returnsNullWhenNotFound() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            assertNull(userDAO.findByEmail("missing@test.com"));
        }
    }

    @Test
    @DisplayName("findById returns mapped Users object when found")
    void findById_returnsMappedUser() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        stubMappedUserRow(2L, "ADVISOR", "priya@finwell.com", "hashAdv", "Priya Sharma", "9876543210", "ACTIVE");

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            Users result = userDAO.findById(2L);

            assertNotNull(result);
            assertEquals(2L, result.getUserId());
            assertEquals("ADVISOR", result.getRole());
            verify(preparedStatement).setLong(1, 2L);
        }
    }

    @Test
    @DisplayName("updateUserStatus returns true when 1 row updated and false when 0 rows updated")
    void updateUserStatus_handlesAffectedRows() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1, 0);

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            assertTrue(userDAO.updateUserStatus(5L, "SUSPENDED"));
            assertFalse(userDAO.updateUserStatus(999L, "SUSPENDED"));

            verify(preparedStatement, times(2)).setString(1, "SUSPENDED");
            verify(preparedStatement).setLong(2, 5L);
            verify(preparedStatement).setLong(2, 999L);
        }
    }

    @Test
    @DisplayName("updatePasswordHash returns true when password row is updated")
    void updatePasswordHash_updatesRow() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            assertTrue(userDAO.updatePasswordHash(5L, "newHashedValue"));
            verify(preparedStatement).setString(1, "newHashedValue");
            verify(preparedStatement).setLong(2, 5L);
        }
    }

    @Test
    @DisplayName("findAllByRole returns all matching Users from ResultSet")
    void findAllByRole_returnsUserList() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getLong("user_id")).thenReturn(2L, 3L);
        when(resultSet.getString("role")).thenReturn("ADVISOR", "ADVISOR");
        when(resultSet.getString("email")).thenReturn("priya@finwell.com", "arjun@finwell.com");
        when(resultSet.getString("password_hash")).thenReturn("h1", "h2");
        when(resultSet.getString("full_name")).thenReturn("Priya Sharma", "Arjun Rao");
        when(resultSet.getString("phone")).thenReturn("9876543210", "9876543211");
        when(resultSet.getString("status")).thenReturn("ACTIVE", "ACTIVE");

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            List<Users> advisors = userDAO.findAllByRole("ADVISOR");

            assertEquals(2, advisors.size());
            assertEquals("Priya Sharma", advisors.get(0).getFullName());
            assertEquals("Arjun Rao", advisors.get(1).getFullName());
            verify(preparedStatement).setString(1, "ADVISOR");
        }
    }
}
