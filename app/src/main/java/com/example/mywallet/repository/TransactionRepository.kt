package com.example.mywallet.repository

import androidx.lifecycle.LiveData
import com.example.mywallet.data.dao.TransactionDao
import com.example.mywallet.data.entity.TransactionEntity

class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions: LiveData<List<TransactionEntity>> = transactionDao.getAllTransactions()

    fun getTransactionsByMonth(monthYear: String): LiveData<List<TransactionEntity>> {
        return transactionDao.getTransactionsByMonth(monthYear)
    }

    fun getTotalIncomeByMonth(monthYear: String): LiveData<Long?> {
        return transactionDao.getTotalIncomeByMonth(monthYear)
    }

    fun getTotalExpenseByMonth(monthYear: String): LiveData<Long?> {
        return transactionDao.getTotalExpenseByMonth(monthYear)
    }

    fun filterTransactions(monthYear: String, type: String, category: String): LiveData<List<TransactionEntity>> {
        return transactionDao.filterTransactions(monthYear, type, category)
    }

    fun searchTransactions(monthYear: String, query: String): LiveData<List<TransactionEntity>> {
        return transactionDao.searchTransactions(monthYear, query)
    }

    suspend fun insert(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun update(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun delete(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }
}
