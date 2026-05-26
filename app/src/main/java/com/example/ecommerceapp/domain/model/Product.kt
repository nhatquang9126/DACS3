package com.example.ecommerceapp.domain.model

import java.text.NumberFormat
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Date
import java.util.Locale

data class ProductVariant(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val imageUrl: String = ""
)

@IgnoreExtraProperties
data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val sellerId: String = "",
    val category: String = "",
    val brand: String = "",
    val images: List<String> = emptyList(),
    val oldPrice: Double = 0.0,
    val newPrice: Double = 0.0,
    val discount: Double = 0.0,
    val stars: Double = 0.0,
    val reviewCount: Int = 0,
    val freeShip: Boolean = false,
    val sold: Int = 0,
    val address: String = "",
    val displayCity: String = "",
    val description: String = "",
    val quantity: Int = 0,
    val variants: List<ProductVariant> = emptyList(),
    
    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true,

    @get:PropertyName("active")
    @set:PropertyName("active")
    var activeCompat: Boolean = true,

    val favoritedBy: List<String> = emptyList(),
    var createdAt: Date? = null,
    var deletedAt: Date? = null
) {
    @get:Exclude
    val isInStock: Boolean
        get() = if (variants.isNotEmpty()) variants.any { it.quantity > 0 } else quantity > 0 && (isActive || activeCompat)

    @get:Exclude
    val mainImage: String
        get() = images.firstOrNull() ?: ""

    @get:Exclude
    val formattedNewPrice: String
        get() = NumberFormat.getCurrencyInstance(Locale("vi", "VN")).format(newPrice)
}
