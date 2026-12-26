package com.finwell.daoimpl;

import com.finwell.dao.WellnessScoreDAO;
import com.finwell.dto.RiskAlertDTO;
import com.finwell.entity.IdentifiedFinancialRisks;
import com.finwell.entity.RiskTypes;
import com.finwell.entity.ScoreComponents;
import com.finwell.entity.WellnessScores;
import com.finwell.jdbc.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure JDBC implementation of {@link WellnessScoreDAO}.
 */
public class WellnessScoreDAOImpl implements WellnessScoreDAO {

    @Override
    public long insertWellnessScore(Connection conn, long userId, short score) throws SQLException {
        String sql = "INSERT INTO wellness_scores (user_id, score) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.setShort(2, score);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated score_id.");
    }

    @Override
    public void insertScoreComponents(Connection conn, long scoreId,
                                      List<ScoreComponents> components) throws SQLException {
        String sql = "INSERT INTO score_components (score_id, component, component_score) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (ScoreComponents c : components) {
                ps.setLong(1, scoreId);
                ps.setString(2, c.getComponent());
                ps.setShort(3, c.getComponentScore());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public void insertIdentifiedRisks(Connection conn, long scoreId,
                                      List<IdentifiedFinancialRisks> risks) throws SQLException {
        if (risks == null || risks.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO identified_financial_risks (score_id, risk_type_id, severity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (IdentifiedFinancialRisks r : risks) {
                ps.setLong(1, scoreId);
                ps.setShort(2, r.getRiskTypeId());
                ps.setString(3, r.getSeverity());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public WellnessScores findLatestByUser(long userId) throws SQLException {
        String sql = "SELECT score_id, user_id, score, calculated_at FROM wellness_scores "
                + "WHERE user_id = ? ORDER BY calculated_at DESC, score_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new WellnessScores(
                            rs.getLong("score_id"),
                            rs.getLong("user_id"),
                            rs.getShort("score"),
                            rs.getTimestamp("calculated_at")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public List<WellnessScores> findHistoryByUser(long userId) throws SQLException {
        String sql = "SELECT score_id, user_id, score, calculated_at FROM wellness_scores "
                + "WHERE user_id = ? ORDER BY calculated_at DESC, score_id DESC";
        List<WellnessScores> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new WellnessScores(
                            rs.getLong("score_id"),
                            rs.getLong("user_id"),
                            rs.getShort("score"),
                            rs.getTimestamp("calculated_at")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public List<ScoreComponents> findComponentsByScoreId(long scoreId) throws SQLException {
        String sql = "SELECT score_id, component, component_score FROM score_components "
                + "WHERE score_id = ? ORDER BY component ASC";
        List<ScoreComponents> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, scoreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ScoreComponents(
                            rs.getLong("score_id"),
                            rs.getString("component"),
                            rs.getShort("component_score")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public Map<String, RiskTypes> findAllRiskTypesMap() throws SQLException {
        String sql = "SELECT risk_type_id, name, recommendation_text FROM risk_types";
        Map<String, RiskTypes> map = new HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RiskTypes rt = new RiskTypes(
                        rs.getShort("risk_type_id"),
                        rs.getString("name"),
                        rs.getString("recommendation_text")
                );
                map.put(rt.getName(), rt);
            }
        }
        return map;
    }

    @Override
    public List<RiskAlertDTO> findRiskAlertsByScoreId(long scoreId) throws SQLException {
        String sql = "SELECT rt.risk_type_id, rt.name, ifr.severity, rt.recommendation_text "
                + "FROM identified_financial_risks ifr "
                + "JOIN risk_types rt ON ifr.risk_type_id = rt.risk_type_id "
                + "WHERE ifr.score_id = ? "
                + "ORDER BY CASE ifr.severity WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, rt.name ASC";
        List<RiskAlertDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, scoreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RiskAlertDTO(
                            rs.getShort("risk_type_id"),
                            rs.getString("name"),
                            rs.getString("severity"),
                            rs.getString("recommendation_text")
                    ));
                }
            }
        }
        return list;
    }
}
