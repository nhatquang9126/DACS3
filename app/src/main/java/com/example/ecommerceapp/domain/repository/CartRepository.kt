package com.example.ecommerceapp.domain.repository

import android.util.Log
import com.example.ecommerceapp.domain.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CartRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    private val userId: String?
        get() = auth.currentUser?.uid

    private val cartCollection
        get() = userId?.let {
            firestore.collection("users")
                .document(it)
                .collection("cart")
        }

    fun getCartItems(): Flow<List<CartItem>> = callbackFlow {
        val collection = cartCollection
        if (collection == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("CartRepository", "Error fetching cart items: ${error.message}")
                trySend(emptyList())
                return@addSnapshotListener
            }

            val items = snapshot?.documents?.mapNotNull { document ->
                document.toObject(CartItem::class.java)?.copy(id = document.id)
            } ?: emptyList()
            trySend(items)
        }
        awaitClose { listener.remove() }
    }

    suspend fun addToCart(item: CartItem) {
        val collection = cartCollection ?: return
        val docRef = collection.document(item.id)

        try {
            // Kiểm tra cache địa phương trước để lấy số lượng hiện tại (hỗ trợ offline)
            val snapshot = docRef.get().await()
            val finalItem = if (snapshot.exists()) {
                val currentQty = snapshot.getLong("quantity") ?: 0L
                item.copy(
                    quantity = (currentQty.toInt() + item.quantity),
                    selected = true
                )
            } else {
                item.copy(selected = true)
            }
            
            // Sử dụng set thay vì transaction để lệnh có thể lưu vào hàng chờ khi mất mạng
            docRef.set(finalItem).await()
            Log.d("CART_DEBUG", "Add to cart success: ${item.name}")
        } catch (e: Exception) {
            Log.e("CART_DEBUG", "Add cart failed: ${e.message}", e)
            // Nếu lỗi do mạng, Firebase sẽ tự đồng bộ sau, nhưng await() sẽ throw exception
            // Chúng ta có thể bỏ qua lỗi await nếu muốn user thấy mượt mà hơn
        }
    }

    suspend fun updateQuantity(cartItemId: String, isIncrement: Boolean) {
        val docRef = cartCollection?.document(cartItemId) ?: return
        try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) return

            val currentQty = snapshot.getLong("quantity") ?: 1L
            val stock = snapshot.getLong("stock") ?: 0L
            val newQty = if (isIncrement) currentQty + 1 else currentQty - 1

            if (newQty <= 0) docRef.delete().await()
            else if (newQty <= stock) docRef.update("quantity", newQty).await()
        } catch (e: Exception) {
            Log.e("CART_DEBUG", "Update quantity failed", e)
        }
    }

    suspend fun removeFromCart(cartItemId: String) {
        cartCollection?.document(cartItemId)?.delete()?.await()
    }

    suspend fun updateSelectedState(cartItemId: String, isSelected: Boolean) {
        cartCollection?.document(cartItemId)?.update("isSelected", isSelected)?.await()
    }
}
