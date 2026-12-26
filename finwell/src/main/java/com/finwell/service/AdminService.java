package com.finwell.service;

import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.AuditLogs;
import com.finwell.entity.Users;
import com.finwell.exception.FinWellException;

import java.util.List;

/**
 * Service contract for Admin operations.
 */
public interface AdminService {

    Users createAdvisor(long adminId, String fullName, String email, String phone,
                        String password, String employeeCode, String specialization) throws FinWellException;

    List<AdvisorStatsDTO> getAllAdvisorsWithStats() throws FinWellException;

    void updateAdvisorStatus(long adminId, long advisorId, String newStatus) throws FinWellException;

    int countProtectedConsultationsForAdvisor(long advisorId) throws FinWellException;

    void deleteAdvisor(long adminId, long advisorId, boolean forceDeleteHistory) throws FinWellException;

    void sendAdminMessage(long adminId, long recipientUserId, String notificationType,
                          String title, String message) throws FinWellException;

    List<Users> getAllUsers() throws FinWellException;

    List<AuditLogs> getRecentAuditLogs(int limit) throws FinWellException;
}
