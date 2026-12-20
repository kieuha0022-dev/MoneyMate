package com.example.moneymate.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneymate.ui.theme.ExpenseRed
import com.example.moneymate.ui.theme.IncomeGreen
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.utils.AiAssistantHelper
import com.example.moneymate.viewmodel.MoneyMateViewModel
import java.text.DecimalFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: MoneyMateViewModel) {
    val transactions by viewModel.transactionsByMonth.observeAsState(emptyList())
    val totalIncome by viewModel.totalIncomeByMonth.observeAsState(0L)
    val totalExpense by viewModel.totalExpenseByMonth.observeAsState(0L)
    val selectedMonth by viewModel.selectedMonthYear.observeAsState("10/2023")

    val income = totalIncome ?: 0L
    val expense = totalExpense ?: 0L
    val balance = income - expense
    val decimalFormat = DecimalFormat("#,###")

    val expenseMap = transactions.filter { it.type == "Chi" }.groupBy { it.categoryName }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val totalExpenseFloat = expenseMap.values.sum().toFloat()

    // Expanded unique pastel color palette for each category
    val pastelColors = listOf(
        Color(0xFFFFB6C1), // Light Pink
        Color(0xFFFF8DA1), // Primary Pink
        Color(0xFFFFB74D), // Soft Orange
        Color(0xFFFFE082), // Soft Yellow
        Color(0xFFBA68C8), // Soft Purple
        Color(0xFFCE93D8), // Lavender
        Color(0xFF4DB6AC), // Soft Teal
        Color(0xFF80CBC4), // Mint
        Color(0xFF64B5F6), // Soft Blue
        Color(0xFF90CAF9), // Light Blue
        Color(0xFFE57373), // Soft Red
        Color(0xFF81C784)  // Soft Green
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thống kê thu chi - Tháng $selectedMonth", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Báo cáo tài chính tháng", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tổng thu:")
                        Text("+${decimalFormat.format(income)} VNĐ", color = IncomeGreen, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tổng chi:")
                        Text("-${decimalFormat.format(expense)} VNĐ", color = ExpenseRed, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Chênh lệch:", fontWeight = FontWeight.Bold)
                        Text("${decimalFormat.format(balance)} VNĐ", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // AI Financial Advisor Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("🤖 Trợ lý Cố vấn Tài chính AI", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PastelPink)
                    val advice = AiAssistantHelper.generateAiFinancialAdvice(income, expense, transactions)
                    Text(advice, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Text("📊 Biểu đồ tỷ lệ chi tiêu theo danh mục", fontWeight = FontWeight.Bold, fontSize = 16.sp)

            if (expenseMap.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                    Text("Chưa có dữ liệu chi tiêu trong tháng này", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Draw Pie Chart with distinct pastel colors
                    Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (totalExpenseFloat > 0f) {
                                var startAngle = 0f
                                expenseMap.entries.forEachIndexed { index, entry ->
                                    val sweepAngle = (entry.value.toFloat() / totalExpenseFloat) * 360f
                                    drawArc(
                                        color = pastelColors[index % pastelColors.size],
                                        startAngle = startAngle,
                                        sweepAngle = sweepAngle,
                                        useCenter = true,
                                        size = Size(size.width, size.height)
                                    )
                                    startAngle += sweepAngle
                                }
                            }
                        }
                    }

                    // Legend with distinct colors, exact ratios & amounts
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .height(160.dp)
                            .padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(expenseMap.entries.toList()) { entry ->
                            val index = expenseMap.keys.toList().indexOf(entry.key)
                            val percentage = if (totalExpenseFloat > 0f) (entry.value.toFloat() / totalExpenseFloat) * 100f else 0f
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(12.dp),
                                    shape = CircleShape,
                                    color = pastelColors[index % pastelColors.size]
                                ) {}
                                Text(
                                    text = "${entry.key}: ${String.format(Locale.getDefault(), "%.1f", percentage)}% (${decimalFormat.format(entry.value)}đ)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
