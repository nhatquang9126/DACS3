package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId

data class Chat(
    @DocumentId
    val id: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val shopId: String = "",
    val userId: String = "",
    val unreadCount: Int = 0
)

data class Message(
    @DocumentId
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "TEXT", // TEXT, IMAGE
    val seen: Boolean = false
)

