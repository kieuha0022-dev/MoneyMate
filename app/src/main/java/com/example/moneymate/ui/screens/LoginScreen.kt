package com.example.moneymate.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.utils.SecurityUtils
import com.example.moneymate.viewmodel.MoneyMateViewModel

@Composable
fun LoginScreen(
    viewModel: MoneyMateViewModel,
    onLoginSuccess: (Int) -> Unit,
    onNavigateRegister: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("admin@moneymate.com") }
    var password by remember { mutableStateOf("123456") }
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("🌸 Đăng nhập MoneyMate", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PastelPink)
                Text("💡 Test nhanh: admin@moneymate.com / 123456", fontSize = 11.sp, color = PastelPink)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email đăng nhập") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Vui lòng nhập đầy đủ email và mật khẩu!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val hashed = SecurityUtils.hashPassword(password)
                        viewModel.loginUser(email.trim(), hashed) { success, msg, userId ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) {
                                onLoginSuccess(userId)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelPink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đăng nhập", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showForgotDialog = true }) {
                        Text("Quên mật khẩu?", color = PastelPink, fontSize = 13.sp)
                    }
                    TextButton(onClick = onNavigateRegister) {
                        Text("Đăng ký tài khoản", color = PastelPink, fontSize = 13.sp)
                    }
                }
            }
        }

        if (showForgotDialog) {
            AlertDialog(
                onDismissRequest = { showForgotDialog = false },
                title = { Text("Khôi phục mật khẩu") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Nhập email tài khoản của bạn để nhận hướng dẫn khôi phục:")
                        OutlinedTextField(
                            value = forgotEmail,
                            onValueChange = { forgotEmail = it },
                            label = { Text("Email đăng ký") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (forgotEmail.isNotBlank()) {
                            Toast.makeText(context, "Đã gửi hướng dẫn khôi phục mật khẩu tới ${forgotEmail.trim()}!", Toast.LENGTH_LONG).show()
                            showForgotDialog = false
                            forgotEmail = ""
                        } else {
                            Toast.makeText(context, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("Gửi yêu cầu") }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotDialog = false }) { Text("Hủy") }
                }
            )
        }
    }
}
