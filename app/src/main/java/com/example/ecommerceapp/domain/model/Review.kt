package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class Review(
    @DocumentId
    val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val createdAt: Date = Date()
)
