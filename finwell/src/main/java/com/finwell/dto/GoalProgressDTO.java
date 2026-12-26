package com.finwell.dto;

import java.sql.Date;

/**
 * Goal progress summary displayed on the User Dashboard.
 */
public class GoalProgressDTO {

    private long goalId;
    private String goalType;
    private Double targetAmount;
    private Double savedAmount;
    private Double progressPercent;
    private Date targetDate;
    private String status;
    private String customLabel;

    public GoalProgressDTO() {
    }

    public GoalProgressDTO(long goalId, String goalType, Double targetAmount,
                           Double savedAmount, Double progressPercent,
                           Date targetDate, String status) {
        this(goalId, goalType, targetAmount, savedAmount, progressPercent, targetDate, status, null);
    }

    public GoalProgressDTO(long goalId, String goalType, Double targetAmount,
                           Double savedAmount, Double progressPercent,
                           Date targetDate, String status, String customLabel) {
        this.goalId = goalId;
        this.goalType = goalType;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.progressPercent = progressPercent;
        this.targetDate = targetDate;
        this.status = status;
        this.customLabel = customLabel;
    }

    public long getGoalId() {
        return goalId;
    }

    public void setGoalId(long goalId) {
        this.goalId = goalId;
    }

    public String getGoalType() {
        return goalType;
    }

    public void setGoalType(String goalType) {
        this.goalType = goalType;
    }

    public Double getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(Double targetAmount) {
        this.targetAmount = targetAmount;
    }

    public Double getSavedAmount() {
        return savedAmount;
    }

    public void setSavedAmount(Double savedAmount) {
        this.savedAmount = savedAmount;
    }

    public Double getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Double progressPercent) {
        this.progressPercent = progressPercent;
    }

    public Date getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(Date targetDate) {
        this.targetDate = targetDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCustomLabel() {
        return customLabel;
    }

    public void setCustomLabel(String customLabel) {
        this.customLabel = customLabel;
    }
}
