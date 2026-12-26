package com.finwell.dto;

import com.finwell.entity.ScoreComponents;
import com.finwell.entity.WellnessScores;

import java.util.List;

/**
 * Aggregated dashboard view for a logged-in FinWell user.
 */
public class UserDashboardDTO {

    private long userId;
    private String fullName;
    private String email;
    private WellnessScores latestScore;
    private List<ScoreComponents> scoreComponents;
    private List<RiskAlertDTO> riskAlerts;
    private Double totalIncome;
    private Double totalExpenses;
    private Double totalMonthlyDebtPayment;
    private Double totalInsuranceCoverage;
    private List<GoalProgressDTO> goals;
    private int unreadNotifications;

    public UserDashboardDTO() {
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public WellnessScores getLatestScore() {
        return latestScore;
    }

    public void setLatestScore(WellnessScores latestScore) {
        this.latestScore = latestScore;
    }

    public List<ScoreComponents> getScoreComponents() {
        return scoreComponents;
    }

    public void setScoreComponents(List<ScoreComponents> scoreComponents) {
        this.scoreComponents = scoreComponents;
    }

    public List<RiskAlertDTO> getRiskAlerts() {
        return riskAlerts;
    }

    public void setRiskAlerts(List<RiskAlertDTO> riskAlerts) {
        this.riskAlerts = riskAlerts;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(Double totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public Double getTotalMonthlyDebtPayment() {
        return totalMonthlyDebtPayment;
    }

    public void setTotalMonthlyDebtPayment(Double totalMonthlyDebtPayment) {
        this.totalMonthlyDebtPayment = totalMonthlyDebtPayment;
    }

    public Double getTotalInsuranceCoverage() {
        return totalInsuranceCoverage;
    }

    public void setTotalInsuranceCoverage(Double totalInsuranceCoverage) {
        this.totalInsuranceCoverage = totalInsuranceCoverage;
    }

    public List<GoalProgressDTO> getGoals() {
        return goals;
    }

    public void setGoals(List<GoalProgressDTO> goals) {
        this.goals = goals;
    }

    public int getUnreadNotifications() {
        return unreadNotifications;
    }

    public void setUnreadNotifications(int unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }
}
