package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val barcode: String,
    val name: String,
    val priceRetail: Double,
    val priceWholesale: Double,
    val wholesaleThreshold: Int, // e.g. 10 units for wholesale pricing
    val stockQuantity: Int,
    val category: String,
    val imageUrl: String = ""
)
