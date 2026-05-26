package com.example.ecommerceapp.ui.voucher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.VoucherType
import com.google.firebase.auth.FirebaseAuth
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVoucherScreen(
    viewModel: VoucherViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val auth = FirebaseAuth.getInstance()
    val snackbarHostState = remember { SnackbarHostState() }

    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var discountValue by remember { mutableStateOf("") }
    var minOrderAmount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(VoucherType.CASH) }
    var expanded by remember { mutableStateOf(false) }

    // Xử lý thông báo thành công hoặc lỗi
    LaunchedEffect(uiState.isSuccess, uiState.error) {
        if (uiState.isSuccess) {
            viewModel.resetStatus()
            onBackClick()
        }
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetStatus()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Thêm Voucher mới") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                value = code,
                onValueChange = { code = it.uppercase() },
                label = { Text("Mã Voucher (VD: GIAM20K)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tiêu đề") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = when (type) {
                        VoucherType.CASH -> "Giảm tiền mặt"
                        VoucherType.PERCENTAGE -> "Giảm theo %"
                        VoucherType.FREE_SHIP -> "Miễn phí vận chuyển"
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Loại Voucher") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Giảm tiền mặt") },
                        onClick = { type = VoucherType.CASH; expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Giảm theo %") },
                        onClick = { type = VoucherType.PERCENTAGE; expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Miễn phí vận chuyển") },
                        onClick = { type = VoucherType.FREE_SHIP; expanded = false }
                    )
                }
            }

            if (type != VoucherType.FREE_SHIP) {
                OutlinedTextField(
                    value = discountValue,
                    onValueChange = { discountValue = it },
                    label = { Text(if (type == VoucherType.CASH) "Số tiền giảm (₫)" else "Phần trăm giảm (%)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            OutlinedTextField(
                value = minOrderAmount,
                onValueChange = { minOrderAmount = it },
                label = { Text("Giá trị đơn hàng tối thiểu (₫)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Button(
                onClick = {
                    val shopId = auth.currentUser?.uid
                    val voucher = Voucher(
                        code = code.trim(),
                        title = title.trim(),
                        description = description.trim(),
                        discountAmount = if (type == VoucherType.CASH) discountValue.toLongOrNull() ?: 0L else 0L,
                        discountPercentage = if (type == VoucherType.PERCENTAGE) discountValue.toIntOrNull() ?: 0 else 0,
                        minOrderAmount = minOrderAmount.toLongOrNull() ?: 0L,
                        type = type,
                        shopId = shopId,
                        expiryDate = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.time
                    )
                    viewModel.addVoucher(voucher)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !uiState.isLoading && code.isNotBlank() && title.isNotBlank()
            ) {
                if (uiState.isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Tạo Voucher")
            }
        }
    }
}
