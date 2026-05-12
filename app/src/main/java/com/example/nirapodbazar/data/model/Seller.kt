package com.example.nirapodbazar.data.model

data class Seller(
    val id: String = "",
    val name: String = "",
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val trustScore: Int = 100,
    val verifiedSeller: Boolean = false
)