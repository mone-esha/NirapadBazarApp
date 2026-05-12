package com.example.nirapodbazar.data.model

data class PriceEntry(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val price: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)