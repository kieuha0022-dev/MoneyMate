package com.example.moneymate.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 1,
    val categoryName: String,
    val monthlyLimit: Long,
    val monthYear: String // MM/yyyy
)
