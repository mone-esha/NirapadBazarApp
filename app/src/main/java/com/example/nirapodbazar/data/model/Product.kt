package com.example.nirapodbazar.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val barcode: String = "",
    val averagePrice: Double = 0.0
)