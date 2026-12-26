package com.finwell.entity;

import java.sql.Timestamp;

public class WellnessScores {

    private Long scoreId;
    private Long userId;
    private Short score;
    private Timestamp calculatedAt;

    public WellnessScores() {
    }

    public WellnessScores(Long scoreId, Long userId, Short score, Timestamp calculatedAt) {
        this.scoreId = scoreId;
        this.userId = userId;
        this.score = score;
        this.calculatedAt = calculatedAt;
    }

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Short getScore() {
        return score;
    }

    public void setScore(Short score) {
        this.score = score;
    }

    public Timestamp getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(Timestamp calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    @Override
    public String toString() {
        return "WellnessScores{" +
                "scoreId=" + scoreId +
                ", userId=" + userId +
                ", score=" + score +
                ", calculatedAt=" + calculatedAt +
                '}';
    }
}
