package com.example.parksync.model

data class Payment(
    val id: String,
    val bookingId: String,
    val orgId: String,
    val amount: Double,
    val status: String,
    val date: String,
    val paymentIntentId: String? = null,
    val provider: String = "Stripe"
)
