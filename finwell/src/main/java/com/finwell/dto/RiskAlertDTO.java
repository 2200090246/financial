package com.finwell.dto;

/**
 * Enriched risk alert combining {@code identified_financial_risks} with {@code risk_types}.
 */
public class RiskAlertDTO {

    private short riskTypeId;
    private String riskName;
    private String severity;
    private String recommendationText;

    public RiskAlertDTO() {
    }

    public RiskAlertDTO(short riskTypeId, String riskName, String severity, String recommendationText) {
        this.riskTypeId = riskTypeId;
        this.riskName = riskName;
        this.severity = severity;
        this.recommendationText = recommendationText;
    }

    public short getRiskTypeId() {
        return riskTypeId;
    }

    public void setRiskTypeId(short riskTypeId) {
        this.riskTypeId = riskTypeId;
    }

    public String getRiskName() {
        return riskName;
    }

    public void setRiskName(String riskName) {
        this.riskName = riskName;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getRecommendationText() {
        return recommendationText;
    }

    public void setRecommendationText(String recommendationText) {
        this.recommendationText = recommendationText;
    }
}
