package com.finwell.entity;

import java.sql.Date;

public class FinancialTransactions {

    private Long transactionId;
    private Long userId;
    private Integer categoryId;
    private Double amount;
    private Date transactionDate;
    private Long debtId;
    private Long policyId;
    private String customLabel;

    public FinancialTransactions() {
    }

    public FinancialTransactions(Long transactionId, Long userId, Integer categoryId, Double amount, Date transactionDate, Long debtId, Long policyId) {
        this(transactionId, userId, categoryId, amount, transactionDate, debtId, policyId, null);
    }

    public FinancialTransactions(Long transactionId, Long userId, Integer categoryId, Double amount, Date transactionDate, Long debtId, Long policyId, String customLabel) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.debtId = debtId;
        this.policyId = policyId;
        this.customLabel = customLabel;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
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

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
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

    public String getCustomLabel() {
        return customLabel;
    }

    public void setCustomLabel(String customLabel) {
        this.customLabel = customLabel;
    }

    @Override
    public String toString() {
        return "FinancialTransactions{" +
                "transactionId=" + transactionId +
                ", userId=" + userId +
                ", categoryId=" + categoryId +
                ", amount=" + amount +
                ", transactionDate=" + transactionDate +
                ", debtId=" + debtId +
                ", policyId=" + policyId +
                ", customLabel='" + customLabel + '\'' +
                '}';
    }
}
