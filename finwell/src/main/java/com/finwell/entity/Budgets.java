package com.finwell.entity;

import java.sql.Date;

public class Budgets {

    private Long budgetId;
    private Long userId;
    private Integer categoryId;
    private Date budgetMonth;
    private Double plannedAmount;
    private Long debtId;
    private Long policyId;

    public Budgets() {
    }

    public Budgets(Long budgetId, Long userId, Integer categoryId, Date budgetMonth, Double plannedAmount, Long debtId, Long policyId) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.budgetMonth = budgetMonth;
        this.plannedAmount = plannedAmount;
        this.debtId = debtId;
        this.policyId = policyId;
    }

    public Long getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(Long budgetId) {
        this.budgetId = budgetId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Date getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(Date budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public Double getPlannedAmount() {
        return plannedAmount;
    }

    public void setPlannedAmount(Double plannedAmount) {
        this.plannedAmount = plannedAmount;
    }

    public Long getDebtId() {
        return debtId;
    }

    public void setDebtId(Long debtId) {
        this.debtId = debtId;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    @Override
    public String toString() {
        return "Budgets{" +
                "budgetId=" + budgetId +
                ", userId=" + userId +
                ", categoryId=" + categoryId +
                ", budgetMonth=" + budgetMonth +
                ", plannedAmount=" + plannedAmount +
                ", debtId=" + debtId +
                ", policyId=" + policyId +
                '}';
    }
}
