package com.finwell.service;

import com.finwell.dto.GoalProgressDTO;
import com.finwell.entity.Budgets;
import com.finwell.entity.Debts;
import com.finwell.entity.FinancialTransactions;
import com.finwell.entity.InsurancePolicies;
import com.finwell.entity.TransactionCategories;
import com.finwell.exception.FinWellException;

import java.sql.Date;
import java.util.List;

/**
 * Service contract for income/expenses, budgets, debts, insurance, goals, and savings.
 */
public interface FinancialService {

    List<TransactionCategories> getCategories() throws FinWellException;

    long addTransaction(long userId, int categoryId, double amount, Date transactionDate,
                        Long debtId, Long policyId) throws FinWellException;

    long addTransaction(long userId, int categoryId, double amount, Date transactionDate,
                        Long debtId, Long policyId, String customLabel) throws FinWellException;

    List<FinancialTransactions> getTransactions(long userId) throws FinWellException;

    long addDebt(long userId, String debtType, double originalAmount,
                 double interestRate, double monthlyPayment) throws FinWellException;

    long addDebt(long userId, String debtType, double originalAmount,
                 double interestRate, double monthlyPayment, String customLabel) throws FinWellException;

    List<Debts> getDebts(long userId) throws FinWellException;

    long addInsurancePolicy(long userId, String insuranceType, double coverageAmount,
                            double annualPremium, Date endDate) throws FinWellException;

    long addInsurancePolicy(long userId, String insuranceType, double coverageAmount,
                            double annualPremium, Date endDate, String customLabel) throws FinWellException;

    List<InsurancePolicies> getPolicies(long userId) throws FinWellException;

    long setBudget(long userId, int categoryId, Date anyDateInMonth, double plannedAmount,
                   Long debtId, Long policyId) throws FinWellException;

    List<Budgets> getBudgets(long userId) throws FinWellException;

    long addGoal(long userId, String goalType, double targetAmount, Date targetDate) throws FinWellException;

    long addGoal(long userId, String goalType, double targetAmount, Date targetDate, String customLabel) throws FinWellException;

    void updateGoalStatus(long userId, long goalId, String status) throws FinWellException;

    List<GoalProgressDTO> getGoalProgress(long userId) throws FinWellException;

    long addSavings(long userId, String savingsType, Long goalId, double amount, Date entryDate) throws FinWellException;
}
