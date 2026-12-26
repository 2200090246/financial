package com.finwell.entity;

import java.sql.Date;

public class UserProfiles {

    private Long userId;
    private Date dateOfBirth;
    private Double monthlyIncomeDeclared;

    public UserProfiles() {
    }

    public UserProfiles(Long userId, Date dateOfBirth, Double monthlyIncomeDeclared) {
        this.userId = userId;
        this.dateOfBirth = dateOfBirth;
        this.monthlyIncomeDeclared = monthlyIncomeDeclared;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Double getMonthlyIncomeDeclared() {
        return monthlyIncomeDeclared;
    }

    public void setMonthlyIncomeDeclared(Double monthlyIncomeDeclared) {
        this.monthlyIncomeDeclared = monthlyIncomeDeclared;
    }

    @Override
    public String toString() {
        return "UserProfiles{" +
                "userId=" + userId +
                ", dateOfBirth=" + dateOfBirth +
                ", monthlyIncomeDeclared=" + monthlyIncomeDeclared +
                '}';
    }
}
