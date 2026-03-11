package com.example.financas.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fixed_expenses")
data class FixedExpense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val amount: Double,
    val dueDate: Long,
    val isPaid: Boolean,
    val referenceMonth: Int,
    val referenceYear: Int,
    val isRecurring: Boolean = true,
    val recurrenceFrequency: String?,
    val recurrenceEndDate: Long?,
    val installmentInfo: String?,
    val totalInstallments: Int? = null,
    val currentInstallment: Int? = null
)
