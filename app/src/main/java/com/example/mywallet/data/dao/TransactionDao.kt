package com.example.mywallet.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mywallet.data.entity.TransactionEntity

@Dao
interface TransactionDao {

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    fun getAllTransactions(): LiveData<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date LIKE '%' || :monthYear ORDER BY timestamp DESC, id DESC")
    fun getTransactionsByMonth(monthYear: String): LiveData<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Thu' AND date LIKE '%' || :monthYear")
    fun getTotalIncomeByMonth(monthYear: String): LiveData<Long?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Chi' AND date LIKE '%' || :monthYear")
    fun getTotalExpenseByMonth(monthYear: String): LiveData<Long?>

    @Query("SELECT * FROM transactions WHERE (:type = '' OR type = :type) AND (:category = '' OR category = :category) AND date LIKE '%' || :monthYear ORDER BY timestamp DESC, id DESC")
    fun filterTransactions(monthYear: String, type: String, category: String): LiveData<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE (note LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%') AND date LIKE '%' || :monthYear ORDER BY timestamp DESC, id DESC")
    fun searchTransactions(monthYear: String, query: String): LiveData<List<TransactionEntity>>
}
