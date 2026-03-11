package com.example.financas.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incomes")
data class Income(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val source: String,
    val amount: Double,
    val date: Long,
    val referenceMonth: Int,
    val referenceYear: Int,
    val isRecurring: Boolean = false,
    val recurrenceFrequency: String?,
    val recurrenceEndDate: Long?
)
