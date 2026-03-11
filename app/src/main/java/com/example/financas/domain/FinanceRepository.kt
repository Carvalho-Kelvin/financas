package com.example.financas.domain

import com.example.financas.data.dao.AppDao
import com.example.financas.data.entity.FixedExpense
import com.example.financas.data.entity.Income
import com.example.financas.data.entity.VariableExpense
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class FinanceRepository(private val appDao: AppDao) {

    // ================== FIXED EXPENSES ==================
    fun getFixedExpenses(month: Int, year: Int): Flow<List<FixedExpense>> {
        return appDao.getFixedExpensesByMonth(month, year)
    }

    suspend fun insertFixedExpense(expense: FixedExpense) {
        if (!expense.isRecurring || (expense.recurrenceFrequency != "WEEKLY" && expense.recurrenceFrequency != "BI-WEEKLY")) {
            appDao.insertFixedExpense(expense)
            return
        }

        val occurrences = mutableListOf<FixedExpense>()
        occurrences.add(expense)

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = expense.dueDate
        val step = if (expense.recurrenceFrequency == "WEEKLY") 7 else 14
        
        var currentInst = expense.currentInstallment

        while (true) {
            calendar.add(Calendar.DAY_OF_YEAR, step)
            val nextMonth = calendar.get(Calendar.MONTH) + 1
            val nextYear = calendar.get(Calendar.YEAR)

            if (nextMonth == expense.referenceMonth && nextYear == expense.referenceYear) {
                currentInst = currentInst?.let { it + 1 }
                if (expense.totalInstallments != null && currentInst != null && currentInst > expense.totalInstallments) {
                    break
                }
                occurrences.add(expense.copy(id = 0, dueDate = calendar.timeInMillis, currentInstallment = currentInst))
            } else {
                break
            }
        }
        appDao.insertFixedExpenses(occurrences)
    }

    suspend fun updateFixedExpense(expense: FixedExpense) {
        appDao.updateFixedExpense(expense)
    }

    suspend fun deleteFixedExpense(expense: FixedExpense) {
        appDao.deleteFixedExpense(expense)
        if (expense.isRecurring) {
            appDao.deleteFutureFixedExpenses(expense.name, expense.amount, expense.referenceMonth, expense.referenceYear)
        }
    }

    // ================== VARIABLE EXPENSES ==================
    fun getVariableExpenses(month: Int, year: Int): Flow<List<VariableExpense>> {
        // Calculate start and end timestamps for the month
        val calendar = Calendar.getInstance()
        calendar.set(year, month - 1, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val endOfMonth = calendar.timeInMillis

        return appDao.getVariableExpensesByDateRange(startOfMonth, endOfMonth)
    }

    suspend fun insertVariableExpense(expense: VariableExpense) {
        appDao.insertVariableExpense(expense)
    }

    suspend fun deleteVariableExpense(expense: VariableExpense) {
        appDao.deleteVariableExpense(expense)
    }

    suspend fun updateVariableExpense(expense: VariableExpense) {
        appDao.updateVariableExpense(expense)
    }

    // ================== INCOMES ==================
    fun getIncomes(month: Int, year: Int): Flow<List<Income>> {
        return appDao.getIncomesByMonth(month, year)
    }

    suspend fun insertIncome(income: Income) {
        if (!income.isRecurring || (income.recurrenceFrequency != "WEEKLY" && income.recurrenceFrequency != "BI-WEEKLY")) {
            appDao.insertIncome(income)
            return
        }

        val occurrences = mutableListOf<Income>()
        occurrences.add(income)

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = income.date
        val step = if (income.recurrenceFrequency == "WEEKLY") 7 else 14

        while (true) {
            calendar.add(Calendar.DAY_OF_YEAR, step)
            val nextMonth = calendar.get(Calendar.MONTH) + 1
            val nextYear = calendar.get(Calendar.YEAR)

            if (nextMonth == income.referenceMonth && nextYear == income.referenceYear) {
                occurrences.add(income.copy(id = 0, date = calendar.timeInMillis))
            } else {
                break
            }
        }
        appDao.insertIncomes(occurrences)
    }

    suspend fun updateIncome(income: Income) {
        appDao.updateIncome(income)
    }

    suspend fun deleteIncome(income: Income) {
        appDao.deleteIncome(income)
        if (income.isRecurring) {
            appDao.deleteFutureIncomes(income.source, income.amount, income.referenceMonth, income.referenceYear)
        }
    }

    // ================== MONTH TRANSITION LOGIC ==================
    suspend fun copyRecurringItemsToNewMonth(previousMonth: Int, previousYear: Int, currentMonth: Int, currentYear: Int) {
        val recurringExpenses = appDao.getRecurringFixedExpenses(previousMonth, previousYear)
        val recurringIncomes = appDao.getRecurringIncomes(previousMonth, previousYear)

        // For yearly, we look exactly 1 year back
        val yearlyExpenses = appDao.getRecurringFixedExpenses(currentMonth, currentYear - 1).filter { it.recurrenceFrequency == "YEARLY" }
        val yearlyIncomes = appDao.getRecurringIncomes(currentMonth, currentYear - 1).filter { it.recurrenceFrequency == "YEARLY" }

        val calendar = Calendar.getInstance()
        val currentTime = System.currentTimeMillis()

        // Fetch existing items in the current month to prevent duplicates from manual adds
        val existingExpenses = appDao.getRecurringFixedExpenses(currentMonth, currentYear)
        val existingIncomes = appDao.getRecurringIncomes(currentMonth, currentYear)

        val newExpenses = mutableListOf<FixedExpense>()
        val groupedExpenses = (recurringExpenses + yearlyExpenses).groupBy { "${it.name}-${it.recurrenceFrequency}" }
        groupedExpenses.values.forEach { group ->
            val latestExpense = group.maxByOrNull { it.dueDate } ?: return@forEach
            
            if (latestExpense.recurrenceEndDate != null && latestExpense.recurrenceEndDate < currentTime) return@forEach
            // Use name and frequency for existence check to allow amount changes without duplication
            if (existingExpenses.any { it.name == latestExpense.name && it.recurrenceFrequency == latestExpense.recurrenceFrequency }) return@forEach
            
            calendar.timeInMillis = latestExpense.dueDate
            
            when (latestExpense.recurrenceFrequency) {
                "WEEKLY" -> {
                    calendar.timeInMillis = latestExpense.dueDate
                    var currentInst = latestExpense.currentInstallment
                    
                    calendar.add(Calendar.DAY_OF_YEAR, 7)
                    while (calendar.get(Calendar.MONTH) + 1 <= currentMonth && calendar.get(Calendar.YEAR) <= currentYear) {
                        currentInst = currentInst?.let { it + 1 }
                        if (latestExpense.totalInstallments != null && currentInst != null && currentInst > latestExpense.totalInstallments) {
                            break
                        }

                        if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                            newExpenses.add(
                                latestExpense.copy(
                                    id = 0, isPaid = false, referenceMonth = currentMonth, referenceYear = currentYear, 
                                    dueDate = calendar.timeInMillis,
                                    currentInstallment = currentInst
                                )
                            )
                        }
                        calendar.add(Calendar.DAY_OF_YEAR, 7)
                    }
                }
                "BI-WEEKLY" -> {
                    calendar.timeInMillis = latestExpense.dueDate
                    var currentInst = latestExpense.currentInstallment

                    calendar.add(Calendar.DAY_OF_YEAR, 14)
                    while (calendar.get(Calendar.MONTH) + 1 <= currentMonth && calendar.get(Calendar.YEAR) <= currentYear) {
                        currentInst = currentInst?.let { it + 1 }
                        if (latestExpense.totalInstallments != null && currentInst != null && currentInst > latestExpense.totalInstallments) {
                            break
                        }

                        if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                            newExpenses.add(
                                latestExpense.copy(
                                    id = 0, isPaid = false, referenceMonth = currentMonth, referenceYear = currentYear, 
                                    dueDate = calendar.timeInMillis,
                                    currentInstallment = currentInst
                                )
                            )
                        }
                        calendar.add(Calendar.DAY_OF_YEAR, 14)
                    }
                }
                "YEARLY" -> {
                    calendar.timeInMillis = latestExpense.dueDate
                    val nextInst = latestExpense.currentInstallment?.let { it + 1 }
                    if (latestExpense.totalInstallments != null && nextInst != null && nextInst > latestExpense.totalInstallments) {
                        // Limit reached
                    } else {
                        calendar.add(Calendar.YEAR, 1)
                        if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                            newExpenses.add(
                                latestExpense.copy(
                                    id = 0, isPaid = false, referenceMonth = currentMonth, referenceYear = currentYear, 
                                    dueDate = calendar.timeInMillis,
                                    currentInstallment = nextInst
                                )
                            )
                        }
                    }
                }
                // Default to MONTHLY (or if null)
                else -> {
                    // Installment check
                    val nextInstallment = latestExpense.currentInstallment?.let { it + 1 }
                    if (latestExpense.totalInstallments != null && nextInstallment != null && nextInstallment > latestExpense.totalInstallments) {
                        return@forEach // Limit reached
                    }

                    calendar.set(Calendar.MONTH, currentMonth - 1)
                    calendar.set(Calendar.YEAR, currentYear)
                    newExpenses.add(
                        latestExpense.copy(
                            id = 0, 
                            isPaid = false, 
                            referenceMonth = currentMonth, 
                            referenceYear = currentYear, 
                            dueDate = calendar.timeInMillis,
                            currentInstallment = nextInstallment
                        )
                    )
                }
            }
        }

        val newIncomes = mutableListOf<Income>()
        val groupedIncomes = (recurringIncomes + yearlyIncomes).groupBy { "${it.source}-${it.recurrenceFrequency}" }
        groupedIncomes.values.forEach { group ->
            val latestIncome = group.maxByOrNull { it.date } ?: return@forEach
            
            if (latestIncome.recurrenceEndDate != null && latestIncome.recurrenceEndDate < currentTime) return@forEach
            // Use source and frequency for existence check to allow amount changes without duplication
            if (existingIncomes.any { it.source == latestIncome.source && it.recurrenceFrequency == latestIncome.recurrenceFrequency }) return@forEach
            
            calendar.timeInMillis = latestIncome.date
            
            when (latestIncome.recurrenceFrequency) {
                "WEEKLY" -> {
                    calendar.add(Calendar.DAY_OF_YEAR, 7)
                    while (calendar.get(Calendar.MONTH) + 1 <= currentMonth && calendar.get(Calendar.YEAR) <= currentYear) {
                        if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                            newIncomes.add(
                                latestIncome.copy(
                                    id = 0, referenceMonth = currentMonth, referenceYear = currentYear, date = calendar.timeInMillis
                                )
                            )
                        }
                        calendar.add(Calendar.DAY_OF_YEAR, 7)
                    }
                }
                "BI-WEEKLY" -> {
                    calendar.add(Calendar.DAY_OF_YEAR, 14)
                    while (calendar.get(Calendar.MONTH) + 1 <= currentMonth && calendar.get(Calendar.YEAR) <= currentYear) {
                        if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                            newIncomes.add(
                                latestIncome.copy(
                                    id = 0, referenceMonth = currentMonth, referenceYear = currentYear, date = calendar.timeInMillis
                                )
                            )
                        }
                        calendar.add(Calendar.DAY_OF_YEAR, 14)
                    }
                }
                "YEARLY" -> {
                    calendar.add(Calendar.YEAR, 1)
                    if (calendar.get(Calendar.MONTH) + 1 == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                        newIncomes.add(
                            latestIncome.copy(
                                id = 0, referenceMonth = currentMonth, referenceYear = currentYear, date = calendar.timeInMillis
                            )
                        )
                    }
                }
                // Default to MONTHLY (or if null)
                else -> {
                    calendar.set(Calendar.MONTH, currentMonth - 1)
                    calendar.set(Calendar.YEAR, currentYear)
                    newIncomes.add(
                        latestIncome.copy(
                            id = 0, referenceMonth = currentMonth, referenceYear = currentYear, date = calendar.timeInMillis
                        )
                    )
                }
            }
        }

        if (newExpenses.isNotEmpty()) {
            appDao.insertFixedExpenses(newExpenses)
        }
        if (newIncomes.isNotEmpty()) {
            appDao.insertIncomes(newIncomes)
        }
    }
}
