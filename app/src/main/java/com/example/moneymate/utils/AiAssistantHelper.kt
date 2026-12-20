package com.example.moneymate.utils

import com.example.moneymate.data.entity.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AiAssistantHelper {

    fun parseNaturalLanguageTransaction(input: String): TransactionEntity? {
        val lower = input.lowercase(Locale.getDefault())

        val incomeKeywords = listOf("lương", "thu nhập", "được cho", "thưởng", "nhận")
        val isIncome = incomeKeywords.any { lower.contains(it) }
        val type = if (isIncome) "Thu" else "Chi"

        val category = when {
            lower.contains("ăn") || lower.contains("phở") || lower.contains("cơm") || lower.contains("uống") || lower.contains("cafe") || lower.contains("trà sữa") -> "Ăn uống"
            lower.contains("xăng") || lower.contains("xe") || lower.contains("grab") || lower.contains("taxi") || lower.contains("bus") -> "Đi lại"
            lower.contains("sách") || lower.contains("học") || lower.contains("phí") || lower.contains("trường") || lower.contains("khoá") -> "Học tập"
            lower.contains("mua") || lower.contains("quần áo") || lower.contains("giày") || lower.contains("sắm") -> "Mua sắm"
            lower.contains("xem phim") || lower.contains("chơi") || lower.contains("giải trí") || lower.contains("game") -> "Giải trí"
            lower.contains("điện") || lower.contains("nước") || lower.contains("internet") || lower.contains("wifi") || lower.contains("hóa đơn") -> "Hóa đơn"
            isIncome && lower.contains("lương") -> "Lương"
            isIncome && (lower.contains("cho") || lower.contains("tặng")) -> "Tiền thưởng"
            else -> "Khác"
        }

        val amount = extractAmount(input) ?: return null
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val timestamp = System.currentTimeMillis()

        return TransactionEntity(
            amount = amount,
            type = type,
            categoryName = category,
            date = currentDate,
            timestamp = timestamp,
            note = input
        )
    }

    private fun extractAmount(text: String): Long? {
        val cleaned = text.replace(",", "").replace(".", "")
        val regex = Regex("(\\d+)\\s*(k|nghìn|ngàn|tr|triệu|đ|vnd)?", RegexOption.IGNORE_CASE)
        val match = regex.find(cleaned) ?: return null
        val numberPart = match.groupValues[1].toLongOrNull() ?: return null
        val unit = match.groupValues[2].lowercase(Locale.getDefault())

        return when {
            unit.contains("tr") || unit.contains("triệu") -> numberPart * 1_000_000
            unit.contains("k") || unit.contains("nghìn") || unit.contains("ngàn") -> numberPart * 1_000
            else -> {
                if (numberPart < 1000) numberPart * 1_000 else numberPart
            }
        }
    }

    fun generateAiFinancialAdvice(income: Long, expense: Long, transactions: List<TransactionEntity>): String {
        val balance = income - expense
        if (transactions.isEmpty()) {
            return "🤖 Trợ lý AI: Chưa có dữ liệu giao dịch trong tháng này. Hãy thử nhập vài khoản thu chi bằng tính năng 'Nhập nhanh AI' ở Trang chủ nhé!"
        }

        val expenseMap = mutableMapOf<String, Long>()
        for (t in transactions) {
            if (t.type == "Chi") {
                expenseMap[t.categoryName] = (expenseMap[t.categoryName] ?: 0L) + t.amount
            }
        }
        val topCategory = expenseMap.maxByOrNull { it.value }

        val sb = StringBuilder()
        sb.append("🤖 Trợ lý AI phân tích tài chính:\n")
        if (balance >= 0) {
            sb.append("• Tài chính tháng này đang DƯƠNG. Bạn đang quản lý tiền rất tốt! 🎉\n")
        } else {
            sb.append("• Tài chính tháng này đang ÂM. Hãy cẩn trọng hơn với các khoản chi tiêu sắp tới nhé. ⚠️\n")
        }

        topCategory?.let { (cat, amt) ->
            val percent = if (expense > 0) (amt * 100 / expense) else 0L
            sb.append("• Khoản chi lớn nhất là $cat (chiếm $percent% tổng chi). Cân nhắc tối ưu khoản này để tiết kiệm hơn!")
        }

        return sb.toString()
    }
}
