package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class Address(
    @DocumentId
    var id: String = "",
    var receiverName: String = "",
    var phoneNumber: String = "",
    var province: String = "",
    var district: String = "",
    var ward: String = "",
    var detailedAddress: String = "",
    @get:PropertyName("isDefault")
    @set:PropertyName("isDefault")
    var isDefault: Boolean = false
)
