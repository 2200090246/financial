package com.finwell.testcase;

import com.finwell.dao.AuditLogDAO;
import com.finwell.dao.UserDAO;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;
import com.finwell.exception.AuthenticationException;
import com.finwell.exception.DatabaseException;
import com.finwell.exception.DuplicateResourceException;
import com.finwell.exception.ResourceNotFoundException;
import com.finwell.jdbc.DBConnection;
import com.finwell.service.PasswordUtil;
import com.finwell.serviceimpl.AuthServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Mockito unit tests for {@link AuthServiceImpl} with mocked {@link UserDAO} and {@link AuditLogDAO}.
 */
@ExtendWith(MockitoExtension.class)
class MockAuthServiceTest {

    private AuthServiceImpl authService;

    @Mock
    private UserDAO userDAO;

    @Mock
    private AuditLogDAO auditLogDAO;

    @Mock
    private Connection connection;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl();
        ReflectionTestUtils.setField(authService, "userDAO", userDAO);
        ReflectionTestUtils.setField(authService, "auditLogDAO", auditLogDAO);
    }

    @Test
    @DisplayName("registerUser inserts user, writes audit log, commits transaction, and returns user")
    void registerUser_successCommitsAndLogsAudit() throws Exception {
        when(userDAO.findByEmail("mahesh@finwell.com")).thenReturn(null);
        when(userDAO.insertUser(eq(connection), any(Users.class))).thenReturn(15L);

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            Users created = authService.registerUser("Mahesh", "  Mahesh@FinWell.com  ", "9000000001", "secret123");

            assertNotNull(created);
            assertEquals(15L, created.getUserId());
            assertEquals("mahesh@finwell.com", created.getEmail());
            assertEquals("USER", created.getRole());
            assertEquals("ACTIVE", created.getStatus());

            verify(connection).setAutoCommit(false);
            verify(userDAO).insertUser(eq(connection), any(Users.class));
            verify(auditLogDAO).insertLog(connection, 15L, "USER_REGISTERED", "users", 15L);
            verify(connection).commit();
            verify(connection, never()).rollback();
            mockedDb.verify(() -> DBConnection.closeConnection(connection));
        }
    }

    @Test
    @DisplayName("registerUser throws DuplicateResourceException when email already exists")
    void registerUser_duplicateEmailThrows() throws Exception {
        Users existing = new Users(5L, "USER", "rahul@test.com", "hash", "Rahul", "9000000001", "ACTIVE");
        when(userDAO.findByEmail("rahul@test.com")).thenReturn(existing);

        DuplicateResourceException ex = assertThrows(
                DuplicateResourceException.class,
                () -> authService.registerUser("Rahul", "rahul@test.com", "9000000001", "secret123")
        );

        assertEquals("DUPLICATE_EMAIL", ex.getErrorCode());
        verify(userDAO, never()).insertUser(any(), any());
        verify(auditLogDAO, never()).insertLog(any(), anyLong(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("registerUser rolls back transaction and throws DatabaseException on SQLException")
    void registerUser_sqlErrorRollsBack() throws Exception {
        when(userDAO.findByEmail("fail@test.com")).thenReturn(null);
        when(userDAO.insertUser(eq(connection), any(Users.class))).thenThrow(new SQLException("DB write error"));

        try (MockedStatic<DBConnection> mockedDb = Mockito.mockStatic(DBConnection.class)) {
            mockedDb.when(DBConnection::getConnection).thenReturn(connection);

            assertThrows(
                    DatabaseException.class,
                    () -> authService.registerUser("Fail User", "fail@test.com", "9000000001", "secret123")
            );

            verify(connection).rollback();
            verify(connection, never()).commit();
            mockedDb.verify(() -> DBConnection.closeConnection(connection));
        }
    }

    @Test
    @DisplayName("login succeeds for active user with valid password and logs USER_LOGIN audit")
    void login_success() throws Exception {
        Users stored = new Users(5L, "USER", "rahul@test.com",
                PasswordUtil.hashPassword("rahul123"), "Rahul", "9000000001", "ACTIVE");
        when(userDAO.findByEmail("rahul@test.com")).thenReturn(stored);

        Users loggedIn = authService.login("Rahul@Test.com", "rahul123");

        assertNotNull(loggedIn);
        assertEquals(5L, loggedIn.getUserId());
        verify(auditLogDAO).insertLog(5L, "USER_LOGIN", "users", 5L);
    }

    @Test
    @DisplayName("login throws AuthenticationException when password is wrong")
    void login_wrongPasswordThrows() throws Exception {
        Users stored = new Users(5L, "USER", "rahul@test.com",
                PasswordUtil.hashPassword("rahul123"), "Rahul", "9000000001", "ACTIVE");
        when(userDAO.findByEmail("rahul@test.com")).thenReturn(stored);

        assertThrows(AuthenticationException.class, () -> authService.login("rahul@test.com", "wrongPass"));
        verify(auditLogDAO, never()).insertLog(anyLong(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("login throws ACCOUNT_DISABLED for suspended user")
    void login_suspendedUserThrows() throws Exception {
        Users stored = new Users(5L, "USER", "rahul@test.com",
                PasswordUtil.hashPassword("rahul123"), "Rahul", "9000000001", "SUSPENDED");
        when(userDAO.findByEmail("rahul@test.com")).thenReturn(stored);

        AuthenticationException ex = assertThrows(
                AuthenticationException.class,
                () -> authService.login("rahul@test.com", "rahul123")
        );

        assertEquals("ACCOUNT_DISABLED", ex.getErrorCode());
        verify(auditLogDAO, never()).insertLog(anyLong(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("changePassword updates password hash and logs PASSWORD_CHANGED audit")
    void changePassword_success() throws Exception {
        Users stored = new Users(5L, "USER", "rahul@test.com",
                PasswordUtil.hashPassword("oldPass1"), "Rahul", "9000000001", "ACTIVE");
        when(userDAO.findById(5L)).thenReturn(stored);
        when(userDAO.updatePasswordHash(eq(5L), anyString())).thenReturn(true);

        authService.changePassword(5L, "oldPass1", "newPass2", "newPass2");

        verify(userDAO).updatePasswordHash(eq(5L), eq(PasswordUtil.hashPassword("newPass2")));
        verify(auditLogDAO).insertLog(5L, "PASSWORD_CHANGED", "users", 5L);
    }

    @Test
    @DisplayName("changePassword throws AuthenticationException if current password is wrong")
    void changePassword_wrongCurrentPasswordThrows() throws Exception {
        Users stored = new Users(5L, "USER", "rahul@test.com",
                PasswordUtil.hashPassword("oldPass1"), "Rahul", "9000000001", "ACTIVE");
        when(userDAO.findById(5L)).thenReturn(stored);

        assertThrows(
                AuthenticationException.class,
                () -> authService.changePassword(5L, "wrongOld", "newPass2", "newPass2")
        );

        verify(userDAO, never()).updatePasswordHash(anyLong(), anyString());
    }

    @Test
    @DisplayName("changePassword throws ResourceNotFoundException when user does not exist")
    void changePassword_userNotFoundThrows() throws Exception {
        when(userDAO.findById(999L)).thenReturn(null);

        assertThrows(
                ResourceNotFoundException.class,
                () -> authService.changePassword(999L, "oldPass1", "newPass2", "newPass2")
        );
    }

    @Test
    @DisplayName("saveUserProfile upserts profile and writes PROFILE_UPDATED audit log")
    void saveUserProfile_success() throws Exception {
        Date dob = Date.valueOf("1995-05-10");

        authService.saveUserProfile(5L, dob, 55000.0);

        verify(userDAO).upsertUserProfile(any(UserProfiles.class));
        verify(auditLogDAO).insertLog(5L, "PROFILE_UPDATED", "user_profiles", 5L);
    }
}
