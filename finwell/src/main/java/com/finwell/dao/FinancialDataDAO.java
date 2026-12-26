package com.finwell.dao;

import com.finwell.entity.Budgets;
import com.finwell.entity.Debts;
import com.finwell.entity.FinancialTransactions;
import com.finwell.entity.InsurancePolicies;
import com.finwell.entity.TransactionCategories;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO contract for {@code transaction_categories}, {@code debts},
 * {@code insurance_policies}, {@code financial_transactions}, and {@code budgets}.
 */
public interface FinancialDataDAO {

    List<TransactionCategories> findAllCategories() throws SQLException;

    long insertDebt(Debts debt) throws SQLException;

    List<Debts> findDebtsByUser(long userId) throws SQLException;

    long insertPolicy(InsurancePolicies policy) throws SQLException;

    List<InsurancePolicies> findPoliciesByUser(long userId) throws SQLException;

    long insertTransaction(FinancialTransactions tx) throws SQLException;

    List<FinancialTransactions> findTransactionsByUser(long userId) throws SQLException;

    long upsertBudget(Budgets budget) throws SQLException;

    List<Budgets> findBudgetsByUser(long userId) throws SQLException;

    double sumTransactionsByType(long userId, String type) throws SQLException;

    double sumExpensesByEssentialFlag(long userId, boolean isEssential) throws SQLException;

    double sumPlannedBudgetForMonth(long userId, Date monthStart) throws SQLException;

    double sumExpensesForMonth(long userId, Date monthStart) throws SQLException;
}
