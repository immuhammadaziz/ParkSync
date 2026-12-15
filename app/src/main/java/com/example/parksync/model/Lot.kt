package com.example.parksync.model

data class Lot(
    val id: String,
    val orgId: String,
    val name: String,
    val address: String,
    val totalSpots: Int,
    val freeSpots: Int,
    val pricePerHour: Double,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
