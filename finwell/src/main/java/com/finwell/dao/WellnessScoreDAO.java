package com.finwell.dao;

import com.finwell.dto.RiskAlertDTO;
import com.finwell.entity.IdentifiedFinancialRisks;
import com.finwell.entity.RiskTypes;
import com.finwell.entity.ScoreComponents;
import com.finwell.entity.WellnessScores;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO contract for {@code wellness_scores}, {@code score_components},
 * {@code risk_types}, and {@code identified_financial_risks}.
 */
public interface WellnessScoreDAO {

    long insertWellnessScore(Connection conn, long userId, short score) throws SQLException;

    void insertScoreComponents(Connection conn, long scoreId,
                               List<ScoreComponents> components) throws SQLException;

    void insertIdentifiedRisks(Connection conn, long scoreId,
                               List<IdentifiedFinancialRisks> risks) throws SQLException;

    WellnessScores findLatestByUser(long userId) throws SQLException;

    List<WellnessScores> findHistoryByUser(long userId) throws SQLException;

    List<ScoreComponents> findComponentsByScoreId(long scoreId) throws SQLException;

    Map<String, RiskTypes> findAllRiskTypesMap() throws SQLException;

    List<RiskAlertDTO> findRiskAlertsByScoreId(long scoreId) throws SQLException;
}
