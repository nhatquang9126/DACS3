package com.example.ecommerceapp.domain.repository

import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.VoucherType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class VoucherRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    /**
     * Lấy danh sách voucher trong ví của người dùng
     */
    fun getUserVouchers(): Flow<List<Voucher>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: run {
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(uid).collection("vouchers")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val vouchers = snapshot?.documents?.mapNotNull { it.toObject(Voucher::class.java) } ?: emptyList()
                trySend(vouchers)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Lấy các voucher khả dụng của hệ thống hoặc của Shop cụ thể
     */
    suspend fun getAvailableVouchers(shopIds: List<String>): List<Voucher> {
        return try {
            // Lấy voucher hệ thống (shopId == null)
            val globalVouchers = firestore.collection("vouchers")
                .whereEqualTo("shopId", null)
                .get().await()
                .toObjects(Voucher::class.java)

            // Lấy voucher của các Shop trong đơn hàng
            val shopVouchers = if (shopIds.isNotEmpty()) {
                firestore.collection("vouchers")
                    .whereIn("shopId", shopIds)
                    .get().await()
                    .toObjects(Voucher::class.java)
            } else emptyList()

            (globalVouchers + shopVouchers).filter { 
                it.expiryDate == null || it.expiryDate!!.after(java.util.Date()) 
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Lưu voucher vào ví
     */
    suspend fun collectVoucher(voucher: Voucher): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: throw Exception("Chưa đăng nhập")
        firestore.collection("users").document(uid).collection("vouchers")
            .document(voucher.id).set(voucher).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Thêm voucher mới (Admin hoặc Seller)
     */
    suspend fun addVoucher(voucher: Voucher): Result<Unit> = try {
        val docRef = firestore.collection("vouchers").document()
        val newVoucher = voucher.copy(id = docRef.id)
        docRef.set(newVoucher).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Lấy tất cả voucher của một shop
     */
    fun getShopVouchers(shopId: String?): Flow<List<Voucher>> = callbackFlow {
        val listener = firestore.collection("vouchers")
            .whereEqualTo("shopId", shopId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val vouchers = snapshot?.documents?.mapNotNull { it.toObject(Voucher::class.java) } ?: emptyList()
                trySend(vouchers)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Xóa voucher
     */
    suspend fun deleteVoucher(voucherId: String): Result<Unit> = try {
        firestore.collection("vouchers").document(voucherId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
