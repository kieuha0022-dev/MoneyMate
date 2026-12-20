package com.example.moneymate.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: MoneyMateViewModel) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Quản lý ngân sách", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Thiết lập hạn mức chi tiêu hàng tháng cho từng danh mục.")
        }
    }
}
