package com.example.ecommerceapp.data.repository

import android.util.Log
import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.domain.model.Review
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductRepository {

    private val db = FirebaseFirestore.getInstance()
    private val productRef = db.collection("products")
    private val reviewRef = db.collection("reviews")

    private var lastVisibleDocument: DocumentSnapshot? = null

    fun searchProducts(keyword: String): Flow<List<Product>> = callbackFlow {
        val query = if (keyword.isEmpty()) {
            productRef.limit(20)
        } else {
            productRef.orderBy("name")
                .startAt(keyword)
                .endAt(keyword + "\uf8ff")
                .limit(20)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
            trySend(products)
        }
        awaitClose { listener.remove() }
    }

    suspend fun getProductById(productId: String): Product? {
        return try {
            val snapshot = productRef.document(productId).get().await()
            snapshot.toObject(Product::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Gửi đánh giá sản phẩm.
     * Lưu ý: Transaction này sẽ thất bại nếu Firestore Rules không cho phép 
     * user cập nhật collection 'products' (để update stars và reviewCount).
     */
    suspend fun submitReview(review: Review) {
        try {
            db.runTransaction { transaction ->
                val productDocRef = productRef.document(review.productId)
                val productSnapshot = transaction.get(productDocRef)
                
                if (!productSnapshot.exists()) {
                    throw FirebaseFirestoreException("Sản phẩm không tồn tại", FirebaseFirestoreException.Code.NOT_FOUND)
                }
                
                val product = productSnapshot.toObject(Product::class.java)
                if (product != null) {
                    // Tính toán lại số sao trung bình
                    val newReviewCount = product.reviewCount + 1
                    val newStars = ((product.stars * product.reviewCount) + review.rating) / newReviewCount

                    // Cập nhật Product (Yêu cầu quyền write trên collection 'products')
                    transaction.update(productDocRef, "stars", newStars)
                    transaction.update(productDocRef, "reviewCount", newReviewCount)
                    
                    // Lưu Review (Yêu cầu quyền write trên collection 'reviews')
                    val newReviewRef = reviewRef.document()
                    transaction.set(newReviewRef, review)
                }
            }.await()
        } catch (e: Exception) {
            Log.e("ProductRepository", "Transaction failed: ${e.message}")
            throw e
        }
    }

    suspend fun getProductReviews(productId: String): List<Review> {
        return try {
            val snapshot = reviewRef
                .whereEqualTo("productId", productId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(Review::class.java)
        } catch (e: Exception) {
            Log.e("ProductRepository", "Error getting reviews: ${e.message}")
            emptyList()
        }
    }

    suspend fun getProductsPaginated(): List<Product> {
        return try {
            val baseQuery = productRef.limit(10)
            val query = if (lastVisibleDocument == null) baseQuery else baseQuery.startAfter(lastVisibleDocument!!)
            val snapshot = query.get().await()
            if (!snapshot.isEmpty) {
                lastVisibleDocument = snapshot.documents.last()
            }
            snapshot.documents.mapNotNull { it.toObject(Product::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun resetPagination() {
        lastVisibleDocument = null
    }
}
