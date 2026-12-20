package com.example.moneymate.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.moneymate.data.dao.BudgetDao
import com.example.moneymate.data.dao.CategoryDao
import com.example.moneymate.data.dao.TransactionDao
import com.example.moneymate.data.dao.UserDao
import com.example.moneymate.data.entity.BudgetEntity
import com.example.moneymate.data.entity.CategoryEntity
import com.example.moneymate.data.entity.NotificationEntity
import com.example.moneymate.data.entity.TransactionEntity
import com.example.moneymate.data.entity.UserEntity

@Database(
    entities = [UserEntity::class, CategoryEntity::class, TransactionEntity::class, BudgetEntity::class, NotificationEntity::class],
    version = 3,
    exportSchema = false
)
abstract class MoneyMateDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: MoneyMateDatabase? = null

        fun getDatabase(context: Context): MoneyMateDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoneyMateDatabase::class.java,
                    "moneymate_database"
                ).fallbackToDestructiveMigration(false).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
