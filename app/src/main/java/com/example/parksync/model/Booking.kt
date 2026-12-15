package com.example.parksync.model

data class Booking(
    val id: String,
    val driverId: String,
    val orgId: String,
    val lotId: String,
    val lotName: String,
    val plate: String,
    val spot: String,
    val hours: Int,
    val amount: Double,
    val entryCode: String,
    val status: String, // "Waiting", "Parked", "Left", "Cancelled", "Expired"
    val createdAt: String,
    val qrToken: String = "qr_$entryCode"
)
