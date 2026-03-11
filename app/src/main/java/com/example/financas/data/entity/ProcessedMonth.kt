package com.example.financas.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "processed_months")
data class ProcessedMonth(
    @PrimaryKey
    val monthYearId: String // Format: "MM-YYYY"
)
