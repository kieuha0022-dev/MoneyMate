package com.example.moneymate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.moneymate.data.database.MoneyMateDatabase
import com.example.moneymate.data.entity.BudgetEntity
import com.example.moneymate.data.entity.CategoryEntity
import com.example.moneymate.data.entity.TransactionEntity
import com.example.moneymate.data.entity.UserEntity
import com.example.moneymate.repository.MoneyMateRepository
import com.example.moneymate.utils.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoneyMateViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MoneyMateRepository

    init {
        val db = MoneyMateDatabase.getDatabase(application)
        repository = MoneyMateRepository(db.userDao(), db.categoryDao(), db.transactionDao(), db.budgetDao())

        // Seed default test user if database has no users
        viewModelScope.launch(Dispatchers.IO) {
            val existing = repository.getUserByEmail("admin@moneymate.com")
            if (existing == null) {
                val defaultUser = UserEntity(
                    name = "MoneyMate Demo",
                    email = "admin@moneymate.com",
                    passwordHash = SecurityUtils.hashPassword("123456")
                )
                repository.insertUser(defaultUser)
            }
        }
    }

    private val _currentUserId = MutableLiveData<Int>(1)
    val currentUserId: LiveData<Int> get() = _currentUserId

    fun setCurrentUserId(userId: Int) {
        _currentUserId.value = userId
    }

    val allCategories: LiveData<List<CategoryEntity>> = repository.allCategories

    private val _selectedMonthYear = MutableLiveData<String>().apply {
        value = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())
    }
    val selectedMonthYear: LiveData<String> get() = _selectedMonthYear

    fun setSelectedMonthYear(monthYear: String) {
        _selectedMonthYear.value = monthYear
    }

    val transactionsByMonth: LiveData<List<TransactionEntity>> = _currentUserId.switchMap { uid ->
        _selectedMonthYear.switchMap { month ->
            repository.getTransactionsByMonth(uid, month)
        }
    }

    val totalIncomeByMonth: LiveData<Long?> = _currentUserId.switchMap { uid ->
        _selectedMonthYear.switchMap { month ->
            repository.getTotalIncomeByMonth(uid, month)
        }
    }

    val totalExpenseByMonth: LiveData<Long?> = _currentUserId.switchMap { uid ->
        _selectedMonthYear.switchMap { month ->
            repository.getTotalExpenseByMonth(uid, month)
        }
    }

    fun getBudgetsByMonth(monthYear: String): LiveData<List<BudgetEntity>> {
        val uid = _currentUserId.value ?: 1
        return repository.getBudgetsByMonth(uid, monthYear)
    }

    fun registerUser(user: UserEntity, onResult: (Boolean, String, Int) -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        val normalizedEmail = user.email.trim().lowercase(Locale.getDefault())
        val existing = repository.getUserByEmail(normalizedEmail)
        if (existing != null) {
            viewModelScope.launch(Dispatchers.Main) { onResult(false, "Email này đã được đăng ký!", 0) }
        } else {
            val id = repository.insertUser(user.copy(email = normalizedEmail)).toInt()
            viewModelScope.launch(Dispatchers.Main) { onResult(true, "Đăng ký thành công!", id) }
        }
    }

    fun loginUser(email: String, passHash: String, onResult: (Boolean, String, Int) -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase(Locale.getDefault())
        val user = repository.getUserByEmail(normalizedEmail)
        if (user == null) {
            viewModelScope.launch(Dispatchers.Main) { onResult(false, "Tài khoản không tồn tại! Hãy đăng ký hoặc dùng tài khoản test.", 0) }
        } else if (user.passwordHash != passHash) {
            viewModelScope.launch(Dispatchers.Main) { onResult(false, "Mật khẩu không chính xác!", 0) }
        } else {
            _currentUserId.postValue(user.id)
            viewModelScope.launch(Dispatchers.Main) { onResult(true, "Đăng nhập thành công!", user.id) }
        }
    }

    fun updateUser(user: UserEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateUser(user)
    }

    fun insertTransaction(t: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        val uid = _currentUserId.value ?: 1
        repository.insertTransaction(t.copy(userId = uid))
    }

    fun updateTransaction(t: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        val uid = _currentUserId.value ?: 1
        repository.updateTransaction(t.copy(userId = uid))
    }

    fun deleteTransaction(t: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteTransaction(t)
    }

    fun insertCategory(c: CategoryEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertCategory(c)
    }

    fun deleteCategory(c: CategoryEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteCategory(c)
    }

    fun saveBudget(b: BudgetEntity) = viewModelScope.launch(Dispatchers.IO) {
        val uid = _currentUserId.value ?: 1
        repository.insertOrUpdateBudget(b.copy(userId = uid))
    }
}
