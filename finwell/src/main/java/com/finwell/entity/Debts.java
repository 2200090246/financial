package com.finwell.entity;

public class Debts {

    private Long debtId;
    private Long userId;
    private String debtType;
    private Double originalAmount;
    private Double interestRate;
    private Double monthlyPayment;
    private String customLabel;

    public Debts() {
    }

    public Debts(Long debtId, Long userId, String debtType, Double originalAmount, Double interestRate, Double monthlyPayment) {
        this(debtId, userId, debtType, originalAmount, interestRate, monthlyPayment, null);
    }

    public Debts(Long debtId, Long userId, String debtType, Double originalAmount, Double interestRate, Double monthlyPayment, String customLabel) {
        this.debtId = debtId;
        this.userId = userId;
        this.debtType = debtType;
        this.originalAmount = originalAmount;
        this.interestRate = interestRate;
        this.monthlyPayment = monthlyPayment;
        this.customLabel = customLabel;
    }

    public Long getDebtId() {
        return debtId;
    }

    public void setDebtId(Long debtId) {
        this.debtId = debtId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDebtType() {
        return debtType;
    }

    public void setDebtType(String debtType) {
        this.debtType = debtType;
    }

    public Double getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(Double originalAmount) {
        this.originalAmount = originalAmount;
    }

    public Double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(Double interestRate) {
        this.interestRate = interestRate;
    }

    public Double getMonthlyPayment() {
        return monthlyPayment;
    }

    public void setMonthlyPayment(Double monthlyPayment) {
        this.monthlyPayment = monthlyPayment;
    }

    public String getCustomLabel() {
        return customLabel;
    }

    public void setCustomLabel(String customLabel) {
        this.customLabel = customLabel;
    }

    @Override
    public String toString() {
        return "Debts{" +
                "debtId=" + debtId +
                ", userId=" + userId +
                ", debtType='" + debtType + '\'' +
                ", originalAmount=" + originalAmount +
                ", interestRate=" + interestRate +
                ", monthlyPayment=" + monthlyPayment +
                ", customLabel='" + customLabel + '\'' +
                '}';
    }
}
