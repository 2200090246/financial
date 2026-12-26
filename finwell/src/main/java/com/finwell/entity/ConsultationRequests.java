package com.finwell.entity;

import java.sql.Timestamp;

public class ConsultationRequests {

    private Long consultationId;
    private Long userId;
    private String specialization;
    private String description;
    private String status;
    private Timestamp requestedAt;
    private Long advisorId;
    private Timestamp acceptedAt;
    private Timestamp reviewedAt;
    private Timestamp completedAt;
    private Short feedbackRating;
    private String feedbackComment;

    public ConsultationRequests() {
    }

    public ConsultationRequests(Long consultationId, Long userId, String specialization, String description, String status, Timestamp requestedAt, Long advisorId, Timestamp acceptedAt, Timestamp reviewedAt, Timestamp completedAt, Short feedbackRating, String feedbackComment) {
        this.consultationId = consultationId;
        this.userId = userId;
        this.specialization = specialization;
        this.description = description;
        this.status = status;
        this.requestedAt = requestedAt;
        this.advisorId = advisorId;
        this.acceptedAt = acceptedAt;
        this.reviewedAt = reviewedAt;
        this.completedAt = completedAt;
        this.feedbackRating = feedbackRating;
        this.feedbackComment = feedbackComment;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Timestamp getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(Timestamp requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Long getAdvisorId() {
        return advisorId;
    }

    public void setAdvisorId(Long advisorId) {
        this.advisorId = advisorId;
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

    @Override
    public String toString() {
        return "ConsultationRequests{" +
                "consultationId=" + consultationId +
                ", userId=" + userId +
                ", specialization='" + specialization + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", requestedAt=" + requestedAt +
                ", advisorId=" + advisorId +
                ", acceptedAt=" + acceptedAt +
                ", reviewedAt=" + reviewedAt +
                ", completedAt=" + completedAt +
                ", feedbackRating=" + feedbackRating +
                ", feedbackComment='" + feedbackComment + '\'' +
                '}';
    }
}
