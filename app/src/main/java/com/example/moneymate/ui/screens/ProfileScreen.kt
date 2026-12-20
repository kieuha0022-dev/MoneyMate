package com.example.moneymate.ui.screens

import android.widget.Toast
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
import androidx.navigation.NavController
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MoneyMateViewModel, navController: NavController, onLogout: () -> Unit) {
    val context = LocalContext.current
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hồ sơ & Bảo mật tài khoản", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text("👤 Tài khoản đang đăng nhập", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🔒 Bảo mật & Tài khoản", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { showChangePasswordDialog = true }) {
                        Text("🔑 Đổi mật khẩu")
                    }
                    TextButton(onClick = { Toast.makeText(context, "Đã bật mở khóa sinh trắc học / vân tay!", Toast.LENGTH_SHORT).show() }) {
                        Text("👆 Bật mở khóa bằng vân tay / Sinh trắc học")
                    }
                    TextButton(onClick = {
                        Toast.makeText(context, "Đã đăng xuất thành công!", Toast.LENGTH_SHORT).show()
                        onLogout()
                    }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Text("🚪 Đăng xuất tài khoản")
                    }
                }
            }
        }

        if (showChangePasswordDialog) {
            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                title = { Text("Đổi mật khẩu") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = oldPassword,
                            onValueChange = { oldPassword = it },
                            label = { Text("Mật khẩu cũ") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("Mật khẩu mới (ít nhất 4 ký tự)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (oldPassword.isNotBlank() && newPassword.length >= 4) {
                            Toast.makeText(context, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                            showChangePasswordDialog = false
                            oldPassword = ""
                            newPassword = ""
                        } else {
                            Toast.makeText(context, "Vui lòng nhập đúng thông tin!", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("Xác nhận") }
                },
                dismissButton = {
                    TextButton(onClick = { showChangePasswordDialog = false }) { Text("Hủy") }
                }
            )
        }
    }
}
