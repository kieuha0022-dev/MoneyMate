package com.example.moneymate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moneymate.ui.screens.LoginScreen
import com.example.moneymate.ui.screens.MainScreen
import com.example.moneymate.ui.screens.RegisterScreen
import com.example.moneymate.ui.theme.MoneyMateTheme
import com.example.moneymate.viewmodel.MoneyMateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoneyMateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: MoneyMateViewModel = viewModel()
                    var isLoggedIn by remember { mutableStateOf(false) }
                    var isRegistering by remember { mutableStateOf(false) }

                    if (!isLoggedIn) {
                        if (isRegistering) {
                            RegisterScreen(
                                viewModel = viewModel,
                                onRegisterSuccess = { isRegistering = false },
                                onBackToLogin = { isRegistering = false }
                            )
                        } else {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = { userId ->
                                    viewModel.setCurrentUserId(userId)
                                    isLoggedIn = true
                                },
                                onNavigateRegister = { isRegistering = true }
                            )
                        }
                    } else {
                        MainScreen(viewModel, onLogout = { isLoggedIn = false })
                    }
                }
            }
        }
    }
}
