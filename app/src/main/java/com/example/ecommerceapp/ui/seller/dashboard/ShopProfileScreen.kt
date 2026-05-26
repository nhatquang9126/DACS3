package com.example.ecommerceapp.ui.seller.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecommerceapp.domain.model.Shop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopProfileScreen(
    shop: Shop,
    onUpdateShop: (Shop) -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf(shop.name) }
    var description by remember { mutableStateOf(shop.description) }
    var address by remember { mutableStateOf(shop.address) }
    var phoneNumber by remember { mutableStateOf(shop.phoneNumber) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hồ sơ Shop") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Tên Shop") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Địa chỉ") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Số điện thoại") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onUpdateShop(shop.copy(
                        name = name,
                        description = description,
                        address = address,
                        phoneNumber = phoneNumber
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Cập nhật thông tin")
            }
        }
    }
}
