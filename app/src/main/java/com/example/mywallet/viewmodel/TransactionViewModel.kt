package com.example.mywallet.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.mywallet.data.database.AppDatabase
import com.example.mywallet.data.entity.TransactionEntity
import com.example.mywallet.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
    }

    // Selected month format: MM/yyyy (e.g., "10/2023")
    private val _selectedMonthYear = MutableLiveData<String>().apply {
        value = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())
    }
    val selectedMonthYear: LiveData<String> get() = _selectedMonthYear

    fun setSelectedMonthYear(monthYear: String) {
        _selectedMonthYear.value = monthYear
    }

    val transactionsByMonth: LiveData<List<TransactionEntity>> = _selectedMonthYear.switchMap { month ->
        repository.getTransactionsByMonth(month)
    }

    val totalIncomeByMonth: LiveData<Long?> = _selectedMonthYear.switchMap { month ->
        repository.getTotalIncomeByMonth(month)
    }

    val totalExpenseByMonth: LiveData<Long?> = _selectedMonthYear.switchMap { month ->
        repository.getTotalExpenseByMonth(month)
    }

    fun search(query: String): LiveData<List<TransactionEntity>> {
        val month = _selectedMonthYear.value ?: ""
        return repository.searchTransactions(month, query)
    }

    fun filter(type: String, category: String): LiveData<List<TransactionEntity>> {
        val month = _selectedMonthYear.value ?: ""
        return repository.filterTransactions(month, type, category)
    }

    fun insert(transaction: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(transaction)
    }

    fun update(transaction: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(transaction)
    }

    fun delete(transaction: TransactionEntity) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(transaction)
    }
}
