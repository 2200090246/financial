package com.finwell.service;

import com.finwell.dto.AdvisorQueueItemDTO;
import com.finwell.dto.AdvisorStatsDTO;
import com.finwell.entity.ActionPlanItems;
import com.finwell.entity.ActionPlans;
import com.finwell.entity.ConsultationRequests;
import com.finwell.entity.Notifications;
import com.finwell.exception.FinWellException;

import java.sql.Date;
import java.util.List;
import java.util.Set;

/**
 * Service contract for consultations, advisor claiming, action plans,
 * broadcasts, notifications, and feedback.
 */
public interface AdvisoryService {

    Set<String> VALID_SPECIALIZATIONS = Set.of(
            "DEBT_MANAGEMENT", "RETIREMENT_PLANNING", "INVESTMENT",
            "INSURANCE", "BUDGETING_AND_SAVINGS", "TAX_PLANNING", "GENERAL");

    long createConsultationRequest(long userId, String specialization, String description) throws FinWellException;

    List<ConsultationRequests> getUserConsultations(long userId) throws FinWellException;

    List<AdvisorQueueItemDTO> getOpenRequestsForAdvisor(long advisorId) throws FinWellException;

    void acceptRequest(long advisorId, long consultationId) throws FinWellException;

    List<AdvisorQueueItemDTO> getPrioritizedQueue(long advisorId) throws FinWellException;

    AdvisorStatsDTO getAdvisorStats(long advisorId) throws FinWellException;

    void markReviewed(long advisorId, long consultationId) throws FinWellException;

    long createActionPlan(long advisorId, long consultationId, String recommendations) throws FinWellException;

    long addActionPlanItem(long advisorId, long planId, String description, Date dueDate) throws FinWellException;

    List<ActionPlans> getActionPlans(long consultationId) throws FinWellException;

    List<ActionPlanItems> getActionPlanItems(long planId) throws FinWellException;

    void updateActionPlanItemStatus(long userId, long itemId, String status) throws FinWellException;

    void completeConsultation(long advisorId, long consultationId) throws FinWellException;

    void submitFeedback(long userId, long consultationId, short rating, String comment) throws FinWellException;

    int broadcastToAssignedUsers(long advisorId, String title, String message) throws FinWellException;

    List<Notifications> getNotifications(long userId, boolean markRead) throws FinWellException;
}
