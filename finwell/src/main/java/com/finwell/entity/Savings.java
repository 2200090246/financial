package com.finwell.entity;

import java.sql.Date;

public class Savings {

    private Long savingsId;
    private Long userId;
    private String savingsType;
    private Long goalId;
    private Double amount;
    private Date entryDate;

    public Savings() {
    }

    public Savings(Long savingsId, Long userId, String savingsType, Long goalId, Double amount, Date entryDate) {
        this.savingsId = savingsId;
        this.userId = userId;
        this.savingsType = savingsType;
        this.goalId = goalId;
        this.amount = amount;
        this.entryDate = entryDate;
    }

    public Long getSavingsId() {
        return savingsId;
    }

    public void setSavingsId(Long savingsId) {
        this.savingsId = savingsId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSavingsType() {
        return savingsType;
    }

    public void setSavingsType(String savingsType) {
        this.savingsType = savingsType;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }

    @Override
    public String toString() {
        return "Savings{" +
                "savingsId=" + savingsId +
                ", userId=" + userId +
                ", savingsType='" + savingsType + '\'' +
                ", goalId=" + goalId +
                ", amount=" + amount +
                ", entryDate=" + entryDate +
                '}';
    }
}
