package com.example.ecommerceapp.ui.seller.products

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.domain.model.ProductVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    viewModel: ProductManagementViewModel,
    shopId: String,
    product: Product? = null,
    onBackClick: () -> Unit
) {
    var name by remember(product) { mutableStateOf(product?.name ?: "") }
    var description by remember(product) { mutableStateOf(product?.description ?: "") }
    var price by remember(product) { mutableStateOf(product?.newPrice?.toString() ?: "") }
    var quantity by remember(product) { mutableStateOf(product?.quantity?.toString() ?: "") }
    var category by remember(product) { mutableStateOf(product?.category ?: "") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    
    var variants by remember(product) { 
        mutableStateOf(product?.variants ?: emptyList()) 
    }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isOperationSuccess) {
        if (uiState.isOperationSuccess) {
            viewModel.resetOperationStatus()
            onBackClick()
        }
    }

    val mainImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedImages = uris
    }

    // Launcher để chọn ảnh cho Variant
    var currentVariantIndexForImage by remember { mutableIntStateOf(-1) }
    val variantImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && currentVariantIndexForImage != -1) {
            variants = variants.mapIndexed { index, variant ->
                if (index == currentVariantIndexForImage) {
                    variant.copy(imageUrl = uri.toString())
                } else variant
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (product == null) "Thêm sản phẩm" else "Sửa sản phẩm") },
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
            Text("Thông tin cơ bản", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Tên sản phẩm") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Danh mục") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Giá gốc (₫)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Tổng kho") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            HorizontalDivider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Phân loại hàng (Variants)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                IconButton(onClick = { 
                    variants = variants + ProductVariant(id = System.currentTimeMillis().toString()) 
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Variant", tint = MaterialTheme.colorScheme.primary)
                }
            }

            variants.forEachIndexed { index, variant ->
                VariantItemEdit(
                    variant = variant,
                    onDelete = { variants = variants.filterIndexed { i, _ -> i != index } },
                    onUpdate = { updated ->
                        variants = variants.mapIndexed { i, v -> if (i == index) updated else v }
                    },
                    onPickImage = {
                        currentVariantIndexForImage = index
                        variantImageLauncher.launch("image/*")
                    }
                )
            }

            HorizontalDivider()

            Text("Hình ảnh sản phẩm", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            
            Button(
                onClick = { mainImageLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (selectedImages.isEmpty()) "Chọn hình ảnh chính" else "Đã chọn ${selectedImages.size} ảnh")
            }
            
            if (product != null && selectedImages.isEmpty()) {
                Text("Sẽ giữ nguyên các ảnh cũ nếu không chọn ảnh mới.", fontSize = 12.sp, color = Color.Gray)
            }

            if (uiState.error != null) {
                Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val finalPrice = price.toDoubleOrNull() ?: 0.0
                    val finalQuantity = quantity.toIntOrNull() ?: 0
                    
                    val updatedProduct = (product ?: Product()).copy(
                        name = name,
                        description = description,
                        newPrice = finalPrice,
                        oldPrice = finalPrice,
                        quantity = finalQuantity,
                        category = category,
                        sellerId = shopId,
                        variants = variants,
                        createdAt = product?.createdAt
                    )
                    
                    if (product == null) {
                        viewModel.addProduct(updatedProduct, selectedImages)
                    } else {
                        viewModel.updateProduct(updatedProduct, selectedImages)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !uiState.isLoading && name.isNotBlank() && price.isNotBlank(),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Lưu sản phẩm")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun VariantItemEdit(
    variant: ProductVariant,
    onDelete: () -> Unit,
    onUpdate: (ProductVariant) -> Unit,
    onPickImage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Phân loại", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                // Variant Image Box
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                        .clickable { onPickImage() },
                    contentAlignment = Alignment.Center
                ) {
                    if (variant.imageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = variant.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = variant.name,
                        onValueChange = { onUpdate(variant.copy(name = it)) },
                        label = { Text("Tên phân loại") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodySmall
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = if (variant.price == 0.0) "" else variant.price.toInt().toString(),
                            onValueChange = { onUpdate(variant.copy(price = it.toDoubleOrNull() ?: 0.0)) },
                            label = { Text("Giá") },
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = if (variant.quantity == 0) "" else variant.quantity.toString(),
                            onValueChange = { onUpdate(variant.copy(quantity = it.toIntOrNull() ?: 0)) },
                            label = { Text("Kho") },
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
