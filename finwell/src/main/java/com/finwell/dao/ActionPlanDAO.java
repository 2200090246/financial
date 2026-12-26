package com.finwell.dao;

import com.finwell.entity.ActionPlanItems;
import com.finwell.entity.ActionPlans;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code action_plans} and {@code action_plan_items}.
 */
public interface ActionPlanDAO {

    long createActionPlan(ActionPlans plan) throws SQLException;

    List<ActionPlans> findPlansByConsultation(long consultationId) throws SQLException;

    long addActionPlanItem(ActionPlanItems item) throws SQLException;

    List<ActionPlanItems> findItemsByPlan(long planId) throws SQLException;

    boolean updateItemStatus(long itemId, String status) throws SQLException;
}
