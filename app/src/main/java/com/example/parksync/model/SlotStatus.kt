package com.example.parksync.model

data class SlotStatus(
    val id: String,
    val lotId: String,
    val slotNumber: String,
    val isOccupied: Boolean,
    val occupiedPlate: String? = null,
    val lastUpdated: String
)
