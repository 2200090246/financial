package com.finwell.service;

import com.finwell.entity.CompanyProfiles;
import com.finwell.entity.UserProfiles;
import com.finwell.entity.Users;
import com.finwell.exception.FinWellException;

import java.sql.Date;

/**
 * Service contract for registration, login, and profile management.
 */
public interface AuthService {

    Users registerUser(String fullName, String email, String phone, String password) throws FinWellException;

    Users login(String email, String password) throws FinWellException;

    void changePassword(long userId, String currentPassword, String newPassword, String confirmPassword)
            throws FinWellException;

    void saveUserProfile(long userId, Date dateOfBirth, Double monthlyIncomeDeclared) throws FinWellException;

    UserProfiles getUserProfile(long userId) throws FinWellException;

    CompanyProfiles getCompanyProfile(long staffId) throws FinWellException;
}
