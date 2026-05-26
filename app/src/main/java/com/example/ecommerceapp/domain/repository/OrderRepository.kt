package com.example.ecommerceapp.domain.repository

import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.CartItem
import com.example.ecommerceapp.domain.model.Order
import com.example.ecommerceapp.domain.model.PaymentMethod
import com.example.ecommerceapp.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class OrderRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    suspend fun placeOrder(
        items: List<CartItem>,
        shippingAddress: Address,
        totalPrice: Long,
        voucherId: String? = null,
        discountAmount: Long = 0L,
        paymentMethod: PaymentMethod = PaymentMethod.COD
    ): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("User chưa đăng nhập")
        val orderRef = firestore.collection("orders").document()
        val sellerIds = items.map { it.shopId }.distinct()

        val isPaid = paymentMethod == PaymentMethod.WALLET

        val order = Order(
            id = orderRef.id,
            userId = uid,
            sellerIds = sellerIds,
            timestamp = System.currentTimeMillis(),
            items = items,
            totalPrice = totalPrice,
            shippingAddress = shippingAddress,
            status = "PENDING",
            isRated = false,
            voucherId = voucherId,
            discountAmount = discountAmount,
            paymentMethod = paymentMethod.name,
            isPaid = isPaid
        )

        val batch = firestore.batch()
        
        // Nếu dùng ví, trừ tiền ví ngay lập tức
        if (paymentMethod == PaymentMethod.WALLET) {
            val userRef = firestore.collection("users").document(uid)
            val userSnapshot = userRef.get().await()
            val currentBalance = userSnapshot.getLong("walletBalance") ?: 0L
            if (currentBalance < totalPrice) {
                throw IllegalStateException("Số dư ví không đủ")
            }
            batch.update(userRef, "walletBalance", FieldValue.increment(-totalPrice))
        }

        batch.set(orderRef, order)

        // Xóa sản phẩm khỏi giỏ hàng
        val cartCollection = firestore.collection("users").document(uid).collection("cart")
        items.forEach { item ->
            batch.delete(cartCollection.document(item.id))
        }
        
        // Đánh dấu voucher đã sử dụng (nếu có)
        if (voucherId != null) {
            val userVoucherRef = firestore.collection("users").document(uid).collection("vouchers").document(voucherId)
            batch.delete(userVoucherRef) 
        }

        batch.commit().await()
        return orderRef.id
    }

    fun getUserOrders(userId: String, status: String? = null): Flow<List<Order>> = callbackFlow {
        val query = firestore.collection("orders").whereEqualTo("userId", userId)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            val orders = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val order = doc.toObject(Order::class.java)
                    if (order != null) {
                        order.id = doc.id
                        if (order.timestamp == 0L) {
                            val rawTs = doc.get("timestamp")
                            if (rawTs is com.google.firebase.Timestamp) {
                                order.timestamp = rawTs.toDate().time
                            }
                        }
                        if (status == null || status == "ALL" || order.status == status) {
                            order
                        } else null
                    } else null
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
            trySend(orders)
        }
        awaitClose { listener.remove() }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        val orderRef = firestore.collection("orders").document(orderId)
        
        if (newStatus == "COMPLETED") {
            // Khi đơn hàng hoàn thành, xử lý thanh toán COD và cập nhật doanh thu
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(orderRef)
                val order = snapshot.toObject(Order::class.java) ?: return@runTransaction
                
                val updates = mutableMapOf<String, Any>("status" to "COMPLETED")
                
                // Nếu là COD, đánh dấu là đã thanh toán
                if (order.paymentMethod == "COD") {
                    updates["isPaid"] = true
                }
                
                transaction.update(orderRef, updates)
                
                // Cập nhật doanh thu cho shop (giả định có hệ thống ví shop hoặc tương tự)
                // Ở đây ta có thể cập nhật vào một collection stats hoặc dashboard
                // Theo yêu cầu: "doanh thu tăng và sản phẩm đó được tính là đã thanh toán"
            }.await()
        } else {
            orderRef.update("status", newStatus).await()
        }
    }

    suspend fun updateOrderRating(orderId: String, isRated: Boolean) {
        firestore.collection("orders").document(orderId)
            .update("isRated", isRated)
            .await()
    }
}
