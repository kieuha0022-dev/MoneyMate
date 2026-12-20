package com.example.moneymate.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.moneymate.data.entity.TransactionEntity

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllTransactionsByUser(userId: Int): LiveData<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND date LIKE '%' || :monthYear ORDER BY timestamp DESC")
    fun getTransactionsByMonthAndUser(userId: Int, monthYear: String): LiveData<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Thu' AND date LIKE '%' || :monthYear")
    fun getTotalIncomeByUserAndMonth(userId: Int, monthYear: String): LiveData<Long?>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Chi' AND date LIKE '%' || :monthYear")
    fun getTotalExpenseByUserAndMonth(userId: Int, monthYear: String): LiveData<Long?>

    @Query("SELECT * FROM transactions WHERE date = :date")
    suspend fun getTransactionsByDateSync(date: String): List<TransactionEntity>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
}
