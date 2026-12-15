package com.example.parksync.model

data class CheckoutResult(
    val booking: Booking,
    val baseFee: Double,
    val overstayHours: Int,
    val overstayFee: Double,
    val totalFee: Double
)
