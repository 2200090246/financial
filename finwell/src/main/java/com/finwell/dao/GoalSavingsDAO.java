package com.finwell.dao;

import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.FinancialGoals;
import com.finwell.entity.Savings;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code financial_goals} and {@code savings}.
 */
public interface GoalSavingsDAO {

    long insertGoal(FinancialGoals goal) throws SQLException;

    boolean updateGoalStatus(long goalId, long userId, String status) throws SQLException;

    List<FinancialGoals> findGoalsByUser(long userId) throws SQLException;

    List<GoalProgressDTO> findGoalProgressByUser(long userId) throws SQLException;

    long insertSavings(Savings savings) throws SQLException;

    double sumSavingsByType(long userId, String savingsType) throws SQLException;

    double sumAllSavings(long userId) throws SQLException;
}
