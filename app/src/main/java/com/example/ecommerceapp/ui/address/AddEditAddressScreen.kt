package com.example.ecommerceapp.ui.address

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecommerceapp.domain.model.Address

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAddressScreen(
    viewModel: AddressViewModel = viewModel(),
    address: Address? = null,
    onBackClick: () -> Unit
) {

    var receiverName by remember {
        mutableStateOf(address?.receiverName ?: "")
    }

    var phoneNumber by remember {
        mutableStateOf(address?.phoneNumber ?: "")
    }

    var province by remember {
        mutableStateOf(address?.province ?: "")
    }

    var district by remember {
        mutableStateOf(address?.district ?: "")
    }

    var ward by remember {
        mutableStateOf(address?.ward ?: "")
    }

    var detailedAddress by remember {
        mutableStateOf(address?.detailedAddress ?: "")
    }

    var isDefault by remember {
        mutableStateOf(address?.isDefault ?: false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (address == null)
                            "Thêm địa chỉ mới"
                        else
                            "Chỉnh sửa địa chỉ"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = receiverName,
                onValueChange = {
                    receiverName = it
                },
                label = {
                    Text("Tên người nhận")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {
                    phoneNumber = it
                },
                label = {
                    Text("Số điện thoại")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = province,
                onValueChange = {
                    province = it
                },
                label = {
                    Text("Tỉnh/Thành phố")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = district,
                onValueChange = {
                    district = it
                },
                label = {
                    Text("Quận/Huyện")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ward,
                onValueChange = {
                    ward = it
                },
                label = {
                    Text("Phường/Xã")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = detailedAddress,
                onValueChange = {
                    detailedAddress = it
                },
                label = {
                    Text("Địa chỉ cụ thể")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text("Đặt làm mặc định")

                Switch(
                    checked = isDefault,
                    onCheckedChange = {
                        isDefault = it
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {

                    val newAddress = Address(
                        id = address?.id ?: "",
                        receiverName = receiverName,
                        phoneNumber = phoneNumber,
                        province = province,
                        district = district,
                        ward = ward,
                        detailedAddress = detailedAddress,
                        isDefault = isDefault
                    )

                    if (address == null) {
                        viewModel.addAddress(newAddress)
                    } else {
                        viewModel.updateAddress(newAddress)
                    }

                    onBackClick()
                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(8.dp)
            ) {

                Text("Lưu địa chỉ")
            }
        }
    }
}