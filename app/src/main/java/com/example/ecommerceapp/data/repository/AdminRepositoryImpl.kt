package com.example.ecommerceapp.data.repository

import android.util.Log
import com.example.ecommerceapp.domain.model.*
import com.example.ecommerceapp.domain.repository.AdminRepository
import com.example.ecommerceapp.domain.repository.AdminStats
import com.example.ecommerceapp.domain.repository.Category
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*

class AdminRepositoryImpl(
    private val firestore: FirebaseFirestore
) : AdminRepository {

    override suspend fun getDashboardStats(): Result<AdminStats> = try {
        // Tối ưu: Lấy snapshot đơn hàng và tính toán
        val ordersSnapshot = firestore.collection("orders").get().await()
        val productsCount = firestore.collection("products").get().await().size()
        val usersCount = firestore.collection("users").get().await().size()
        
        val orders = ordersSnapshot.toObjects(Order::class.java)
        val totalRevenue = orders.filter { it.status == "DELIVERED" }.sumOf { it.totalPrice }
        val pendingOrders = orders.count { it.status == "PENDING" }
        
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val todayRevenue = orders.filter { it.status == "DELIVERED" && it.timestamp >= startOfToday }
            .sumOf { it.totalPrice }

        Result.success(AdminStats(
            totalProducts = productsCount,
            totalOrders = orders.size,
            totalUsers = usersCount,
            totalRevenue = totalRevenue,
            pendingOrders = pendingOrders,
            todayRevenue = todayRevenue
        ))
    } catch (e: Exception) {
        Log.e("AdminRepository", "Stats error: ${e.message}")
        Result.failure(e)
    }

    override fun getAllProducts(): Flow<List<Product>> = callbackFlow {
        val listener = firestore.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Product::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> = try {
        firestore.collection("products").document(productId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getAllOrders(): Flow<List<Order>> = callbackFlow {
        // Lưu ý: Rule của bạn có thể chặn cái này nếu user không có token admin: true
        val listener = firestore.collection("orders")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminRepository", "Orders Error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { it.toObject(Order::class.java)?.apply { id = it.id } } ?: emptyList()
                trySend(orders.sortedByDescending { it.timestamp })
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> = try {
        firestore.collection("orders").document(orderId).update("status", status).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminRepository", "Users Error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(User::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateUserStatus(userId: String, isActive: Boolean): Result<Unit> = try {
        firestore.collection("users").document(userId).update("isActive", isActive).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateUserRole(userId: String, role: String): Result<Unit> = try {
        firestore.collection("users").document(userId).update("role", role).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getAllCategories(): Flow<List<Category>> = callbackFlow {
        val listener = firestore.collection("categories")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Category::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addCategory(category: Category): Result<Unit> = try {
        val ref = firestore.collection("categories").document()
        ref.set(category.copy(id = ref.id)).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit> = try {
        firestore.collection("categories").document(categoryId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
