package com.example.moneymate.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.moneymate.data.database.MoneyMateDatabase
import kotlinx.coroutines.runBlocking
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        runBlocking {
            showSmartNotification()
        }
        return Result.success()
    }

    private suspend fun showSmartNotification() {
        val context = applicationContext
        val channelId = "moneymate_reminder_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Nhắc nhở chi tiêu hằng ngày",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Tổng hợp thu chi hằng ngày và nhắc nhở ghi chép"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val db = MoneyMateDatabase.getDatabase(context)
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val todayTransactions = db.transactionDao().getTransactionsByDateSync(todayStr)

        val todayIncome = todayTransactions.filter { it.type == "Thu" }.sumOf { it.amount }
        val todayExpense = todayTransactions.filter { it.type == "Chi" }.sumOf { it.amount }
        val decimalFormat = DecimalFormat("#,###")

        val message = if (todayTransactions.isNotEmpty()) {
            "Hôm nay bạn đã thu +${decimalFormat.format(todayIncome)}đ và chi -${decimalFormat.format(todayExpense)}đ. Mở MoneyMate để kiểm tra lại nhé!"
        } else {
            "Hôm nay bạn chưa ghi chép khoản thu chi nào. Hãy mở MoneyMate ghi lại ngay nhé!"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("💡 MoneyMate Tổng Kết Ngày")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(1001, builder.build())
    }
}
