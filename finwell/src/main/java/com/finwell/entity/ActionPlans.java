package com.finwell.entity;

/**
 * Entity mapping for the {@code action_plans} table.
 * Statuses: ACTIVE, COMPLETED, CANCELLED.
 */
public class ActionPlans {

    private long planId;
    private long consultationId;
    private String recommendations;
    private String status;

    public ActionPlans() {
    }

    public ActionPlans(long planId, long consultationId, String recommendations, String status) {
        this.planId = planId;
        this.consultationId = consultationId;
        this.recommendations = recommendations;
        this.status = status;
    }

    public long getPlanId() {
        return planId;
    }

    public void setPlanId(long planId) {
        this.planId = planId;
    }

    public long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(long consultationId) {
        this.consultationId = consultationId;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ActionPlans{" +
                "planId=" + planId +
                ", consultationId=" + consultationId +
                ", recommendations='" + recommendations + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
