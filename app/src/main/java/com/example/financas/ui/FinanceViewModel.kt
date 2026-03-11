package com.example.financas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financas.data.entity.FixedExpense
import com.example.financas.data.entity.Income
import com.example.financas.data.entity.VariableExpense
import com.example.financas.domain.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class FinanceState(
    val currentMonth: Int = 0,
    val currentYear: Int = 0,
    val totalBalance: Double = 0.0,
    val totalIncomes: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val fixedExpenses: List<FixedExpense> = emptyList(),
    val variableExpenses: List<VariableExpense> = emptyList(),
    val incomes: List<Income> = emptyList()
)

class FinanceViewModel(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _selectedMonthYear = MutableStateFlow(Pair(getCurrentMonth(), getCurrentYear()))
    
    // Switch map for fixed expenses based on the selected month/year
    val fixedExpenses: StateFlow<List<FixedExpense>> = _selectedMonthYear.flatMapLatest { (month, year) ->
        repository.getFixedExpenses(month, year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val variableExpenses: StateFlow<List<VariableExpense>> = _selectedMonthYear.flatMapLatest { (month, year) ->
        repository.getVariableExpenses(month, year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomes: StateFlow<List<Income>> = _selectedMonthYear.flatMapLatest { (month, year) ->
        repository.getIncomes(month, year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val state: StateFlow<FinanceState> = combine(
        _selectedMonthYear,
        fixedExpenses,
        variableExpenses,
        incomes
    ) { (month, year), fExpenses, vExpenses, inc ->
        val sumIncomes = inc.sumOf { it.amount }
        val sumFixed = fExpenses.sumOf { it.amount }
        val sumVariable = vExpenses.sumOf { it.amount }
        val totalExpenses = sumFixed + sumVariable
        val balance = sumIncomes - totalExpenses

        FinanceState(
            currentMonth = month,
            currentYear = year,
            totalBalance = balance,
            totalIncomes = sumIncomes,
            totalExpenses = totalExpenses,
            fixedExpenses = fExpenses,
            variableExpenses = vExpenses,
            incomes = inc
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinanceState())

    init {
        // Optional initialization
    }

    private fun getCurrentMonth(): Int {
        return Calendar.getInstance().get(Calendar.MONTH) + 1
    }

    private fun getCurrentYear(): Int {
        return Calendar.getInstance().get(Calendar.YEAR)
    }

    fun changeMonth(monthOffset: Int) {
        val (currentMonth, currentYear) = _selectedMonthYear.value
        val calendar = Calendar.getInstance().apply {
            set(Calendar.MONTH, currentMonth - 1)
            set(Calendar.YEAR, currentYear)
            add(Calendar.MONTH, monthOffset)
        }
        val newMonth = calendar.get(Calendar.MONTH) + 1
        val newYear = calendar.get(Calendar.YEAR)

        // Prevent race condition duplication by immediately setting the state visually
        _selectedMonthYear.value = Pair(newMonth, newYear)

        viewModelScope.launch {
            // Only propagate recurring items forward chronologically to avoid backward pollution
            val isForwardTime = newYear > currentYear || (newYear == currentYear && newMonth > currentMonth)
            
            if (isForwardTime) {
                repository.copyRecurringItemsToNewMonth(
                    previousMonth = currentMonth,
                    previousYear = currentYear,
                    currentMonth = newMonth,
                    currentYear = newYear
                )
            }
        }
    }

    // --- Actions ---

    fun toggleFixedExpensePaid(expense: FixedExpense, isPaid: Boolean) {
        viewModelScope.launch {
            repository.updateFixedExpense(expense.copy(isPaid = isPaid))
        }
    }

    fun addFixedExpense(expense: FixedExpense) {
        viewModelScope.launch {
            repository.insertFixedExpense(expense)
        }
    }

    fun addVariableExpense(expense: VariableExpense) {
        viewModelScope.launch {
            repository.insertVariableExpense(expense)
        }
    }

    fun addIncome(income: Income) {
        viewModelScope.launch {
            repository.insertIncome(income)
        }
    }

    fun updateFixedExpense(expense: FixedExpense) {
        viewModelScope.launch {
            repository.updateFixedExpense(expense)
        }
    }

    fun updateVariableExpense(expense: VariableExpense) {
        viewModelScope.launch {
            repository.updateVariableExpense(expense)
        }
    }

    fun updateIncome(income: Income) {
        viewModelScope.launch {
            repository.updateIncome(income)
        }
    }

    fun deleteFixedExpense(expense: FixedExpense) {
        viewModelScope.launch {
            repository.deleteFixedExpense(expense)
        }
    }

    fun deleteVariableExpense(expense: VariableExpense) {
        viewModelScope.launch {
            repository.deleteVariableExpense(expense)
        }
    }

    fun deleteIncome(income: Income) {
        viewModelScope.launch {
            repository.deleteIncome(income)
        }
    }
}
