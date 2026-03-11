package com.example.financas.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "variable_expenses")
data class VariableExpense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val place: String,
    val category: String,
    val amount: Double,
    val date: Long,
    val description: String?
)
