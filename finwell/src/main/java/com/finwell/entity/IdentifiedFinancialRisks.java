package com.finwell.entity;

public class IdentifiedFinancialRisks {

    private Long scoreId;
    private Short riskTypeId;
    private String severity;

    public IdentifiedFinancialRisks() {
    }

    public IdentifiedFinancialRisks(Long scoreId, Short riskTypeId, String severity) {
        this.scoreId = scoreId;
        this.riskTypeId = riskTypeId;
        this.severity = severity;
    }

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
    }

    public Short getRiskTypeId() {
        return riskTypeId;
    }

    public void setRiskTypeId(Short riskTypeId) {
        this.riskTypeId = riskTypeId;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    @Override
    public String toString() {
        return "IdentifiedFinancialRisks{" +
                "scoreId=" + scoreId +
                ", riskTypeId=" + riskTypeId +
                ", severity='" + severity + '\'' +
                '}';
    }
}
