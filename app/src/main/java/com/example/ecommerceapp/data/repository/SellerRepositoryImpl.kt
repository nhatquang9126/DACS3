package com.example.ecommerceapp.data.repository

import android.net.Uri
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.ecommerceapp.domain.model.*
import com.example.ecommerceapp.domain.repository.SellerAnalytics
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class SellerRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : SellerRepository {

    override suspend fun registerShop(shop: Shop): Result<Unit> = try {
        firestore.collection("shops").document(shop.ownerId).set(shop).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getShopInfo(ownerId: String): Flow<Shop?> = callbackFlow {
        val listener = firestore.collection("shops").document(ownerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SellerRepository", "Error fetching shop info: ${error.message}")
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(Shop::class.java))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateShopInfo(shop: Shop): Result<Unit> = try {
        firestore.collection("shops").document(shop.id).set(shop).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getSellerProducts(shopId: String): Flow<List<Product>> = callbackFlow {
        // Lấy shopId từ auth nếu tham số truyền vào bị trống
        val targetShopId = shopId.ifBlank { auth.currentUser?.uid ?: "" }
        Log.d("SellerRepository", "Fetching products for targetShopId: '$targetShopId'")
        
        if (targetShopId.isBlank()) {
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = firestore.collection("products")
            .whereEqualTo("sellerId", targetShopId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SellerRepository", "Firestore Error in getSellerProducts: ${error.message}")
                    // Nếu lỗi do thiếu Index, Firestore sẽ in ra link trong logcat. Click vào đó để tạo.
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                Log.d("SellerRepository", "Found ${products.size} products for shop $targetShopId")
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    override fun getAllProducts(): Flow<List<Product>> = callbackFlow {
        val listener = firestore.collection("products")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SellerRepository", "Error fetching all products: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addProduct(product: Product, images: List<Uri>): Result<Unit> = try {
        val currentUid = auth.currentUser?.uid ?: throw Exception("User not logged in")
        val docRef = firestore.collection("products").document()
        
        // Đảm bảo sellerId luôn được gán UID của người dùng hiện tại
        val sellerId = product.sellerId.ifBlank { currentUid }
        
        val mainImageUrls = uploadImages(images)
        
        // Upload ảnh cho từng Variant
        val updatedVariants = product.variants.map { variant ->
            if (variant.imageUrl.isNotEmpty() && variant.imageUrl.startsWith("content://")) {
                Log.d("SellerRepository", "Uploading variant image for: ${variant.name}")
                variant.copy(imageUrl = uploadImageToCloudinary(Uri.parse(variant.imageUrl)))
            } else variant
        }

        // Tự động gộp ảnh variant vào danh sách ảnh chung
        val allImages = (mainImageUrls + updatedVariants.map { it.imageUrl })
            .filter { it.isNotEmpty() }
            .distinct()

        val newProduct = product.copy(
            id = docRef.id,
            sellerId = sellerId,
            images = allImages,
            variants = updatedVariants,
            createdAt = Date()
        )
        
        docRef.set(newProduct).await()
        Log.d("SellerRepository", "Product added successfully with ID: ${docRef.id}")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e("SellerRepository", "Add product error: ${e.message}")
        Result.failure(e)
    }

    override suspend fun updateProduct(product: Product, newImages: List<Uri>): Result<Unit> = try {
        val mainImageUrls = if (newImages.isNotEmpty()) uploadImages(newImages) else product.images
        
        val updatedVariants = product.variants.map { variant ->
            if (variant.imageUrl.isNotEmpty() && variant.imageUrl.startsWith("content://")) {
                variant.copy(imageUrl = uploadImageToCloudinary(Uri.parse(variant.imageUrl)))
            } else variant
        }

        val allImages = (mainImageUrls + updatedVariants.map { it.imageUrl })
            .filter { it.isNotEmpty() }
            .distinct()

        val updatedProduct = product.copy(
            images = allImages,
            variants = updatedVariants
        )
        firestore.collection("products").document(product.id).set(updatedProduct).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e("SellerRepository", "Update product error: ${e.message}")
        Result.failure(e)
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> = try {
        firestore.collection("products").document(productId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getSellerOrders(shopId: String): Flow<List<Order>> = callbackFlow {
        val listener = firestore.collection("orders")
            .whereArrayContains("sellerIds", shopId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SellerRepository", "Error fetching seller orders: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val orders = snapshot?.toObjects(Order::class.java) ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> = try {
        firestore.collection("orders").document(orderId).update("status", newStatus).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getSellerAnalytics(shopId: String): Result<SellerAnalytics> = try {
        val productsQuery = firestore.collection("products").whereEqualTo("sellerId", shopId).get().await()
        
        val ordersQuery = firestore.collection("orders")
            .whereArrayContains("sellerIds", shopId)
            .get().await()
            
        val sellerOrders = ordersQuery.toObjects(Order::class.java)

        val totalRevenue = sellerOrders.sumOf { order -> 
            order.items.filter { it.shopId == shopId }.sumOf { it.price * it.quantity }
        }

        Result.success(SellerAnalytics(
            totalRevenue = totalRevenue,
            totalOrders = sellerOrders.size,
            totalProducts = productsQuery.size(),
            todayOrders = sellerOrders.count { isToday(it.timestamp) }
        ))
    } catch (e: Exception) {
        Log.e("SellerRepository", "Analytics error: ${e.message}")
        Result.failure(e)
    }

    private suspend fun uploadImages(uris: List<Uri>): List<String> {
        return uris.map { uri ->
            uploadImageToCloudinary(uri)
        }
    }

    private suspend fun uploadImageToCloudinary(uri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(uri)
            .option("folder", "products")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String ?: resultData["url"] as String
                    continuation.resume(url)
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception("Cloudinary Error: ${error.description}"))
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }

    private fun isToday(timestamp: Long): Boolean {
        val today = Calendar.getInstance()
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
               today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }
}
