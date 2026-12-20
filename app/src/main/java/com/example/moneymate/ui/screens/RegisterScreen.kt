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
import com.example.moneymate.data.entity.UserEntity
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.utils.SecurityUtils
import com.example.moneymate.viewmodel.MoneyMateViewModel

@Composable
fun RegisterScreen(viewModel: MoneyMateViewModel, onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
                Text("🌸 Đăng ký tài khoản", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PastelPink)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Họ tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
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
                        if (name.isBlank() || email.isBlank() || password.length < 4) {
                            Toast.makeText(context, "Vui lòng điền thông tin và mật khẩu ít nhất 4 ký tự!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val hashed = SecurityUtils.hashPassword(password)
                        val newUser = UserEntity(
                            name = name.trim(),
                            email = email.trim(),
                            passwordHash = hashed
                        )
                        viewModel.registerUser(newUser) { success, msg, _ ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) {
                                onRegisterSuccess()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PastelPink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đăng ký", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                TextButton(onClick = onBackToLogin) {
                    Text("Đã có tài khoản? Đăng nhập", color = PastelPink)
                }
            }
        }
    }
}
