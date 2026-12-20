package com.example.moneymate.repository

import androidx.lifecycle.LiveData
import com.example.moneymate.data.dao.BudgetDao
import com.example.moneymate.data.dao.CategoryDao
import com.example.moneymate.data.dao.TransactionDao
import com.example.moneymate.data.dao.UserDao
import com.example.moneymate.data.entity.BudgetEntity
import com.example.moneymate.data.entity.CategoryEntity
import com.example.moneymate.data.entity.TransactionEntity
import com.example.moneymate.data.entity.UserEntity

class MoneyMateRepository(
    private val userDao: UserDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allCategories: LiveData<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun getUserByEmail(email: String) = userDao.getUserByEmail(email)
    suspend fun getUserById(userId: Int) = userDao.getUserById(userId)
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    fun getTransactionsByMonth(userId: Int, monthYear: String) = transactionDao.getTransactionsByMonthAndUser(userId, monthYear)
    fun getTotalIncomeByMonth(userId: Int, monthYear: String) = transactionDao.getTotalIncomeByUserAndMonth(userId, monthYear)
    fun getTotalExpenseByMonth(userId: Int, monthYear: String) = transactionDao.getTotalExpenseByUserAndMonth(userId, monthYear)
    fun getBudgetsByMonth(userId: Int, monthYear: String) = budgetDao.getBudgetsByUserAndMonth(userId, monthYear)

    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)
    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    suspend fun insertTransaction(transaction: TransactionEntity) = transactionDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: TransactionEntity) = transactionDao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: TransactionEntity) = transactionDao.deleteTransaction(transaction)

    suspend fun insertOrUpdateBudget(budget: BudgetEntity) = budgetDao.insertOrUpdateBudget(budget)
    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.deleteBudget(budget)
}
