package com.example.moneymate.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moneymate.ui.theme.ExpenseRed
import com.example.moneymate.ui.theme.IncomeGreen
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MoneyMateViewModel, navController: NavController) {
    val transactions by viewModel.transactionsByMonth.observeAsState(emptyList())
    val totalIncome by viewModel.totalIncomeByMonth.observeAsState(0L)
    val totalExpense by viewModel.totalExpenseByMonth.observeAsState(0L)
    val selectedMonth by viewModel.selectedMonthYear.observeAsState("10/2023")

    val income = totalIncome ?: 0L
    val expense = totalExpense ?: 0L
    val balance = income - expense
    val decimalFormat = DecimalFormat("#,###")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MoneyMate - Tháng $selectedMonth", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.Add.route) },
                containerColor = PastelPink
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm giao dịch")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Balance Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PastelPink)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Số dư hiện tại", fontSize = 14.sp)
                    Text("${decimalFormat.format(balance)} VNĐ", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tổng thu", fontSize = 12.sp)
                            Text("+${decimalFormat.format(income)} VNĐ", color = IncomeGreen, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Tổng chi", fontSize = 12.sp)
                            Text("-${decimalFormat.format(expense)} VNĐ", color = ExpenseRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Giao dịch gần đây", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Chưa có giao dịch nào trong tháng này", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(transactions) { t ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(t.categoryName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(t.note.ifEmpty { t.date }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val amountStr = "${decimalFormat.format(t.amount)} VNĐ"
                                Text(
                                    text = if (t.type == "Thu") "+$amountStr" else "-$amountStr",
                                    color = if (t.type == "Thu") IncomeGreen else ExpenseRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
