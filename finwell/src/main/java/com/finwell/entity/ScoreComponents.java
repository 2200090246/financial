package com.finwell.entity;

public class ScoreComponents {

    private Long scoreId;
    private String component;
    private Short componentScore;

    public ScoreComponents() {
    }

    public ScoreComponents(Long scoreId, String component, Short componentScore) {
        this.scoreId = scoreId;
        this.component = component;
        this.componentScore = componentScore;
    }

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public Short getComponentScore() {
        return componentScore;
    }

    public void setComponentScore(Short componentScore) {
        this.componentScore = componentScore;
    }

    @Override
    public String toString() {
        return "ScoreComponents{" +
                "scoreId=" + scoreId +
                ", component='" + component + '\'' +
                ", componentScore=" + componentScore +
                '}';
    }
}
