package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.util.Date

data class Shop(

    @DocumentId
    val id: String = "",

    val ownerId: String = "",
    val name: String = "",
    val description: String = "",

    val logoUrl: String = "",

    val address: String = "",
    val phoneNumber: String = "",

    val status: String = "PENDING",

    val rating: Double = 0.0,
    val followersCount: Int = 0,
    val productCount: Int = 0,

    val totalRevenue: Long = 0L,

    @get:PropertyName("createdAt")
    @set:PropertyName("createdAt")
    var createdAt: Date? = null
) {

    @get:Exclude
    val createdAtDate: Date?
        get() = createdAt
}