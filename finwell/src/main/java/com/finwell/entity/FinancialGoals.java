package com.finwell.entity;

import java.sql.Date;

public class FinancialGoals {

    private Long goalId;
    private Long userId;
    private String goalType;
    private Double targetAmount;
    private Date targetDate;
    private String status;
    private String customLabel;

    public FinancialGoals() {
    }

    public FinancialGoals(Long goalId, Long userId, String goalType, Double targetAmount, Date targetDate, String status) {
        this(goalId, userId, goalType, targetAmount, targetDate, status, null);
    }

    public FinancialGoals(Long goalId, Long userId, String goalType, Double targetAmount, Date targetDate, String status, String customLabel) {
        this.goalId = goalId;
        this.userId = userId;
        this.goalType = goalType;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
        this.status = status;
        this.customLabel = customLabel;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    @Override
    public String toString() {
        return "FinancialGoals{" +
                "goalId=" + goalId +
                ", userId=" + userId +
                ", goalType='" + goalType + '\'' +
                ", targetAmount=" + targetAmount +
                ", targetDate=" + targetDate +
                ", status='" + status + '\'' +
                ", customLabel='" + customLabel + '\'' +
                '}';
    }
}
