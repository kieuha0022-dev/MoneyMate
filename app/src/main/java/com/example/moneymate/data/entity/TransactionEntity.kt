package com.example.moneymate.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 1,
    val amount: Long,
    val type: String, // "Thu" hoặc "Chi"
    val categoryName: String,
    val date: String, // dd/MM/yyyy
    val timestamp: Long,
    val note: String
)
