package com.example.ecommerceapp.domain.repository

import android.util.Log
import com.example.ecommerceapp.domain.model.Address
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AddressRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    private val userId: String?
        get() = auth.currentUser?.uid

    private val addressCollection
        get() = userId?.let {
            firestore.collection("users")
                .document(it)
                .collection("addresses")
        }

    // =====================================
    // REALTIME LISTENER
    // =====================================
    fun getAddresses(): Flow<List<Address>> = callbackFlow {
        val collection = addressCollection
        if (collection == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("AddressRepository", "Error fetching addresses: ${error.message}")
                // Trả về danh sách trống thay vì đóng flow với lỗi để tránh crash app
                trySend(emptyList())
                return@addSnapshotListener
            }

            val addresses = snapshot?.documents?.mapNotNull { document ->
                document.toObject(Address::class.java)?.copy(id = document.id)
            } ?: emptyList()

            trySend(addresses.sortedByDescending { it.isDefault })
        }

        awaitClose { listener.remove() }
    }

    // =====================================
    // ADD ADDRESS
    // =====================================
    suspend fun addAddress(address: Address) {
        if (address.isDefault) {
            clearDefaultAddresses()
        }
        addressCollection?.add(address)?.await()
    }

    // =====================================
    // UPDATE ADDRESS
    // =====================================
    suspend fun updateAddress(address: Address) {
        if (address.isDefault) {
            clearDefaultAddresses()
        }
        addressCollection?.document(address.id)?.set(address)?.await()
    }

    // =====================================
    // DELETE ADDRESS
    // =====================================
    suspend fun deleteAddress(addressId: String) {
        addressCollection?.document(addressId)?.delete()?.await()
    }

    // =====================================
    // SET DEFAULT
    // =====================================
    suspend fun setDefaultAddress(addressId: String) {
        clearDefaultAddresses()
        addressCollection?.document(addressId)?.update("isDefault", true)?.await()
    }

    // =====================================
    // CLEAR DEFAULT
    // =====================================
    private suspend fun clearDefaultAddresses() {
        val snapshot = addressCollection?.get()?.await()
        snapshot?.documents?.forEach { document ->
            document.reference.update("isDefault", false).await()
        }
    }
}
