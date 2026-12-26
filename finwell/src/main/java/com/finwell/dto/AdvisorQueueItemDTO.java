package com.finwell.dto;

import java.sql.Timestamp;

/**
 * Consultation row enriched with user details and latest wellness score
 * so advisors can prioritize reviews from lowest score upward.
 */
public class AdvisorQueueItemDTO {

    private long consultationId;
    private long userId;
    private String userFullName;
    private String userEmail;
    private String specialization;
    private String description;
    private String status;
    private Short latestWellnessScore;
    private Timestamp requestedAt;
    private Timestamp acceptedAt;
    private Timestamp reviewedAt;
    private Timestamp completedAt;
    private Short feedbackRating;
    private String feedbackComment;

    public AdvisorQueueItemDTO() {
    }

    public long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(long consultationId) {
        this.consultationId = consultationId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Short getLatestWellnessScore() {
        return latestWellnessScore;
    }

    public void setLatestWellnessScore(Short latestWellnessScore) {
        this.latestWellnessScore = latestWellnessScore;
    }

    public Timestamp getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(Timestamp requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Timestamp getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Timestamp acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Timestamp getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Timestamp reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public Short getFeedbackRating() {
        return feedbackRating;
    }

    public void setFeedbackRating(Short feedbackRating) {
        this.feedbackRating = feedbackRating;
    }

    public String getFeedbackComment() {
        return feedbackComment;
    }

    public void setFeedbackComment(String feedbackComment) {
        this.feedbackComment = feedbackComment;
    }
}
