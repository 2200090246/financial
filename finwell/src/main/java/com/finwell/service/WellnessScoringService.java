package com.finwell.service;

import com.finwell.dto.UserDashboardDTO;
import com.finwell.entity.WellnessScores;
import com.finwell.exception.FinWellException;

import java.util.List;

/**
 * Service contract for Financial Wellness Score calculation and dashboard aggregation.
 */
public interface WellnessScoringService {

    WellnessScores calculateAndSaveScore(long userId) throws FinWellException;

    UserDashboardDTO getUserDashboard(long userId) throws FinWellException;

    List<WellnessScores> getScoreHistory(long userId) throws FinWellException;
}
