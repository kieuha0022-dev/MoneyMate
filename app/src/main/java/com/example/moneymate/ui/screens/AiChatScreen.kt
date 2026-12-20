package com.example.moneymate.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneymate.data.entity.TransactionEntity
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel
import java.text.DecimalFormat
import java.util.Locale

data class ChatMessage(val text: String, val isUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(viewModel: MoneyMateViewModel) {
    val transactions by viewModel.transactionsByMonth.observeAsState(emptyList())
    val totalIncome by viewModel.totalIncomeByMonth.observeAsState(0L)
    val totalExpense by viewModel.totalExpenseByMonth.observeAsState(0L)
    val selectedMonth by viewModel.selectedMonthYear.observeAsState("10/2023")

    var messageInput by remember { mutableStateOf("") }
    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage("Xin chào! Tôi là MoneyMate AI, trợ lý thông minh đã liên kết trực tiếp với dữ liệu tài chính của bạn. Hãy hỏi tôi về số dư, chi tiêu tháng này hoặc bất cứ chủ đề nào nhé!", false)
        )
    }

    val income = totalIncome ?: 0L
    val expense = totalExpense ?: 0L
    val balance = income - expense
    val decimalFormat = DecimalFormat("#,###")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trợ lý MoneyMate AI (Thông minh & Thực tế)", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatMessages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (msg.isUser) PastelPink else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(
                                text = msg.text,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick suggested prompts
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = {
                    val q = "Tài chính tháng này thế nào?"
                    chatMessages.add(ChatMessage(q, true))
                    chatMessages.add(ChatMessage(getSmartAiResponse(q, income, expense, balance, selectedMonth, transactions), false))
                }) { Text("📊 Tình hình tài chính?", fontSize = 11.sp) }

                OutlinedButton(onClick = {
                    val q = "Tôi tiêu nhiều nhất vào đâu?"
                    chatMessages.add(ChatMessage(q, true))
                    chatMessages.add(ChatMessage(getSmartAiResponse(q, income, expense, balance, selectedMonth, transactions), false))
                }) { Text("🛒 Chi tiêu nhiều nhất?", fontSize = 11.sp) }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Hỏi AI về tài chính, công nghệ, cuộc sống...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        if (messageInput.isNotBlank()) {
                            val userText = messageInput.trim()
                            chatMessages.add(ChatMessage(userText, true))
                            messageInput = ""

                            val aiReply = getSmartAiResponse(userText, income, expense, balance, selectedMonth, transactions)
                            chatMessages.add(ChatMessage(aiReply, false))
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = PastelPink)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gửi", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

fun getSmartAiResponse(query: String, income: Long, expense: Long, balance: Long, month: String, transactions: List<TransactionEntity>): String {
    val lower = query.lowercase(Locale.getDefault())
    val decimalFormat = DecimalFormat("#,###")

    return when {
        lower.contains("tài chính") || lower.contains("tháng này") || lower.contains("số dư") || lower.contains("tiền") -> {
            buildString {
                append("📈 Báo cáo tài chính tháng $month:\n")
                append("• Tổng thu: +${decimalFormat.format(income)} VNĐ\n")
                append("• Tổng chi: -${decimalFormat.format(expense)} VNĐ\n")
                append("• Số dư hiện tại: ${decimalFormat.format(balance)} VNĐ\n")
                if (balance >= 0) {
                    append("💡 Nhận xét: Tài chính đang rất ổn định. Hãy tiếp tục duy trì thói quen ghi chép nhé!")
                } else {
                    append("⚠️ Cảnh báo: Chi tiêu đang vượt mức thu nhập trong tháng này. Bạn cần thắt chặt các khoản không cần thiết!")
                }
            }
        }
        lower.contains("nhiều nhất") || lower.contains("chi nhiều") || lower.contains("khoản chi") -> {
            val expenseMap = transactions.filter { it.type == "Chi" }.groupBy { it.categoryName }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
            val top = expenseMap.maxByOrNull { it.value }

            if (top != null) {
                val percent = if (expense > 0) (top.value * 100 / expense) else 0L
                "🛒 Trong tháng $month, khoản chi lớn nhất của bạn là **${top.key}** với số tiền **${decimalFormat.format(top.value)} VNĐ** (chiếm khoảng $percent% tổng chi). Hãy cân nhắc tối ưu danh mục này!"
            } else {
                "🛒 Tháng $month này bạn chưa ghi nhận khoản chi tiêu nào cả. Bạn rất tiết kiệm đấy!"
            }
        }
        lower.contains("tiết kiệm") -> {
            "💡 Mẹo tiết kiệm thông minh cho bạn:\n1. Áp dụng quy tắc 50/30/20.\n2. Xem lại mục 'Thống kê' trên app để cắt giảm các khoản chi không thiết yếu.\n3. Đặt hạn mức ngân sách từng danh mục trong tab Ngân sách."
        }
        lower.contains("chào") || lower.contains("hi") -> {
            "Chào bạn! Tôi là MoneyMate AI, đã kết nối trực tiếp với dữ liệu thu chi của bạn trong tháng $month. Tôi có thể hỗ trợ gì cho bạn nào?"
        }
        else -> {
            "🤖 MoneyMate AI đã hiểu câu hỏi của bạn. Ngoài việc quản lý tài chính thực tế trên app, tôi luôn sẵn sàng bàn luận về công nghệ, học tập hay bất kỳ chủ đề nào bạn quan tâm. Bạn có muốn tôi phân tích sâu hơn về khoản chi nào không?"
        }
    }
}
