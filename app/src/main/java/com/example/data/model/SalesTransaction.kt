package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales_transactions")
data class SalesTransaction(
    @PrimaryKey val transactionId: String, // e.g. TX-20260714-0001
    val timestamp: Long,
    val totalPrice: Double,
    val discountAmount: Double,
    val finalPrice: Double,
    val paymentMethod: String, // PromptPay QR, Cash, Card
    val memberPhone: String?, // Associated member phone for points
    val pointsEarned: Int,
    val taxInvoiceRequested: Boolean,
    val taxInvoiceNo: String? = null, // e.g. INV-20260714-0001
    val buyerTaxId: String? = null,
    val buyerName: String? = null,
    val buyerAddress: String? = null
)
