package com.example.moneymate.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneymate.data.entity.CategoryEntity
import com.example.moneymate.ui.theme.PastelPink
import com.example.moneymate.viewmodel.MoneyMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(viewModel: MoneyMateViewModel) {
    val categories by viewModel.allCategories.observeAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryType by remember { mutableStateOf("Chi") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý danh mục", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PastelPink)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = PastelPink) {
                Icon(Icons.Default.Add, contentDescription = "Thêm danh mục")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Danh mục thu & chi", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (categories.isEmpty()) {
                LaunchedEffect(Unit) {
                    val defaults = listOf(
                        CategoryEntity(name = "Ăn uống", type = "Chi"),
                        CategoryEntity(name = "Mua sắm", type = "Chi"),
                        CategoryEntity(name = "Đi lại", type = "Chi"),
                        CategoryEntity(name = "Học tập", type = "Chi"),
                        CategoryEntity(name = "Giải trí", type = "Chi"),
                        CategoryEntity(name = "Lương", type = "Thu"),
                        CategoryEntity(name = "Tiền thưởng", type = "Thu"),
                        CategoryEntity(name = "Khác", type = "Thu/Chi")
                    )
                    defaults.forEach { viewModel.insertCategory(it) }
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(categories) { cat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Loại: ${cat.type}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.deleteCategory(cat) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Thêm danh mục mới") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            label = { Text("Tên danh mục") }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { newCategoryType = "Chi" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (newCategoryType == "Chi") PastelPink else MaterialTheme.colorScheme.surfaceVariant)
                            ) { Text("Chi") }
                            Button(
                                onClick = { newCategoryType = "Thu" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (newCategoryType == "Thu") PastelPink else MaterialTheme.colorScheme.surfaceVariant)
                            ) { Text("Thu") }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            viewModel.insertCategory(CategoryEntity(name = newCategoryName.trim(), type = newCategoryType))
                            newCategoryName = ""
                            showAddDialog = false
                        }
                    }) { Text("Thêm") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) { Text("Hủy") }
                }
            )
        }
    }
}
