package com.example.financas.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.financas.data.entity.FixedExpense
import com.example.financas.data.entity.Income
import com.example.financas.data.entity.VariableExpense
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // ================== FIXED EXPENSES ==================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFixedExpense(expense: FixedExpense)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFixedExpenses(expenses: List<FixedExpense>)

    @Update
    suspend fun updateFixedExpense(expense: FixedExpense)

    @Delete
    suspend fun deleteFixedExpense(expense: FixedExpense)

    @Query("SELECT * FROM fixed_expenses WHERE referenceMonth = :month AND referenceYear = :year ORDER BY dueDate ASC")
    fun getFixedExpensesByMonth(month: Int, year: Int): Flow<List<FixedExpense>>

    @Query("SELECT * FROM fixed_expenses WHERE isRecurring = 1 AND referenceMonth = :month AND referenceYear = :year")
    suspend fun getRecurringFixedExpenses(month: Int, year: Int): List<FixedExpense>

    @Query("DELETE FROM fixed_expenses WHERE name = :name AND amount = :amount AND isRecurring = 1 AND (referenceYear > :year OR (referenceYear = :year AND referenceMonth > :month))")
    suspend fun deleteFutureFixedExpenses(name: String, amount: Double, month: Int, year: Int)

    // ================== VARIABLE EXPENSES ==================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariableExpense(expense: VariableExpense)

    @Update
    suspend fun updateVariableExpense(expense: VariableExpense)

    @Delete
    suspend fun deleteVariableExpense(expense: VariableExpense)

    // Using strftime to extract month/year from timestamp (assumes timestamp is in milliseconds)
    // To simplify for Room, we will query between start and end timestamps of the month.
    @Query("SELECT * FROM variable_expenses WHERE date >= :startOfMonth AND date <= :endOfMonth ORDER BY date DESC")
    fun getVariableExpensesByDateRange(startOfMonth: Long, endOfMonth: Long): Flow<List<VariableExpense>>

    // ================== INCOMES ==================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: Income)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncomes(incomes: List<Income>)

    @Update
    suspend fun updateIncome(income: Income)

    @Delete
    suspend fun deleteIncome(income: Income)

    @Query("SELECT * FROM incomes WHERE referenceMonth = :month AND referenceYear = :year ORDER BY date DESC")
    fun getIncomesByMonth(month: Int, year: Int): Flow<List<Income>>

    @Query("SELECT * FROM incomes WHERE isRecurring = 1 AND referenceMonth = :month AND referenceYear = :year")
    suspend fun getRecurringIncomes(month: Int, year: Int): List<Income>

    @Query("DELETE FROM incomes WHERE source = :source AND amount = :amount AND isRecurring = 1 AND (referenceYear > :year OR (referenceYear = :year AND referenceMonth > :month))")
    suspend fun deleteFutureIncomes(source: String, amount: Double, month: Int, year: Int)

    // ================== PROCESSED MONTHS ==================
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProcessedMonth(processedMonth: com.example.financas.data.entity.ProcessedMonth)

    @Query("SELECT EXISTS(SELECT 1 FROM processed_months WHERE monthYearId = :monthYearId)")
    suspend fun isMonthProcessed(monthYearId: String): Boolean
}
