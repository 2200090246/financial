package com.finwell.entity;

public class RiskTypes {

    private Short riskTypeId;
    private String name;
    private String recommendationText;

    public RiskTypes() {
    }

    public RiskTypes(Short riskTypeId, String name, String recommendationText) {
        this.riskTypeId = riskTypeId;
        this.name = name;
        this.recommendationText = recommendationText;
    }

    public Short getRiskTypeId() {
        return riskTypeId;
    }

    public void setRiskTypeId(Short riskTypeId) {
        this.riskTypeId = riskTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRecommendationText() {
        return recommendationText;
    }

    public void setRecommendationText(String recommendationText) {
        this.recommendationText = recommendationText;
    }

    @Override
    public String toString() {
        return "RiskTypes{" +
                "riskTypeId=" + riskTypeId +
                ", name='" + name + '\'' +
                ", recommendationText='" + recommendationText + '\'' +
                '}';
    }
}
