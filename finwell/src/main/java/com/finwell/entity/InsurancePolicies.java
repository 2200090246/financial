package com.finwell.entity;

import java.sql.Date;

public class InsurancePolicies {

    private Long policyId;
    private Long userId;
    private String insuranceType;
    private Double coverageAmount;
    private Double annualPremium;
    private Date endDate;
    private String customLabel;

    public InsurancePolicies() {
    }

    public InsurancePolicies(Long policyId, Long userId, String insuranceType, Double coverageAmount, Double annualPremium, Date endDate) {
        this(policyId, userId, insuranceType, coverageAmount, annualPremium, endDate, null);
    }

    public InsurancePolicies(Long policyId, Long userId, String insuranceType, Double coverageAmount, Double annualPremium, Date endDate, String customLabel) {
        this.policyId = policyId;
        this.userId = userId;
        this.insuranceType = insuranceType;
        this.coverageAmount = coverageAmount;
        this.annualPremium = annualPremium;
        this.endDate = endDate;
        this.customLabel = customLabel;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getInsuranceType() {
        return insuranceType;
    }

    public void setInsuranceType(String insuranceType) {
        this.insuranceType = insuranceType;
    }

    public Double getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(Double coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public Double getAnnualPremium() {
        return annualPremium;
    }

    public void setAnnualPremium(Double annualPremium) {
        this.annualPremium = annualPremium;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getCustomLabel() {
        return customLabel;
    }

    public void setCustomLabel(String customLabel) {
        this.customLabel = customLabel;
    }

    @Override
    public String toString() {
        return "InsurancePolicies{" +
                "policyId=" + policyId +
                ", userId=" + userId +
                ", insuranceType='" + insuranceType + '\'' +
                ", coverageAmount=" + coverageAmount +
                ", annualPremium=" + annualPremium +
                ", endDate=" + endDate +
                ", customLabel='" + customLabel + '\'' +
                '}';
    }
}
