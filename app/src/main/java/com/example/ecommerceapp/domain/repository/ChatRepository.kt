package com.example.ecommerceapp.domain.repository

import android.net.Uri
import com.example.ecommerceapp.domain.model.Chat
import com.example.ecommerceapp.domain.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ChatRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    fun getChatList(): Flow<List<Chat>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: return@callbackFlow
        val listener = firestore.collection("chats")
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val chats = snapshot?.documents?.mapNotNull { it.toObject(Chat::class.java) } ?: emptyList()
                trySend(chats)
            }
        awaitClose { listener.remove() }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: return@callbackFlow
        val listener = firestore.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(chatId: String, text: String, type: String = "TEXT") {
        val uid = auth.currentUser?.uid ?: return
        val message = Message(
            senderId = uid,
            text = text,
            timestamp = System.currentTimeMillis(),
            type = type
        )
        
        val chatRef = firestore.collection("chats").document(chatId)
        firestore.runTransaction { transaction ->
            val msgRef = chatRef.collection("messages").document()
            transaction.set(msgRef, message)
            transaction.update(chatRef, mapOf(
                "lastMessage" to if (type == "IMAGE") "[Hình ảnh]" else text,
                "lastMessageTimestamp" to message.timestamp
            ))
        }.await()
    }

    suspend fun getOrCreateChat(shopId: String): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")
        if (uid == shopId) throw IllegalStateException("Cannot chat with yourself")

        // QUAN TRỌNG: Phải dùng whereArrayContains để khớp với Security Rules
        val existing = firestore.collection("chats")
            .whereArrayContains("participants", uid)
            .whereEqualTo("shopId", shopId)
            .get().await()

        if (!existing.isEmpty) return existing.documents[0].id

        val chatRef = firestore.collection("chats").document()
        val chat = Chat(
            id = chatRef.id,
            participants = listOf(uid, shopId),
            userId = uid,
            shopId = shopId,
            lastMessage = "",
            lastMessageTimestamp = System.currentTimeMillis()
        )
        chatRef.set(chat).await()
        return chatRef.id
    }

    suspend fun uploadImage(uri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(uri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    continuation.resume(resultData?.get("secure_url") as String)
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    continuation.resumeWithException(Exception(error?.description ?: "Unknown Cloudinary error"))
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            }).dispatch()
    }
}
