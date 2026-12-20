package com.example.moneymate.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneymate.data.entity.TransactionEntity
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(viewModel: MoneyMateViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var type by remember { mutableStateOf("Chi") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Ăn uống") }
    var note by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm giao dịch", fontWeight = FontWeight.Bold) },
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { type = "Chi" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = if (type == "Chi") PastelPink else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text("Khoản Chi")
                }
                Button(
                    onClick = { type = "Thu" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = if (type == "Thu") PastelPink else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text("Khoản Thu")
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Số tiền (VNĐ)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Danh mục (Ăn uống, Lương, Mua sắm...)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Ghi chú") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val amt = amount.toLongOrNull()
                    if (amt == null || amt <= 0) {
                        Toast.makeText(context, "Vui lòng nhập số tiền hợp lệ", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val t = TransactionEntity(
                        amount = amt,
                        type = type,
                        categoryName = category.ifEmpty { "Khác" },
                        date = currentDate,
                        timestamp = System.currentTimeMillis(),
                        note = note
                    )
                    viewModel.insertTransaction(t)
                    Toast.makeText(context, "Đã thêm giao dịch thành công!", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PastelPink)
            ) {
                Text("LƯU GIAO DỊCH", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
