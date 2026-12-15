package com.example.parksync.model

data class CameraScanEvent(
    val id: String,
    val lotId: String,
    val cameraName: String,
    val plateNumber: String,
    val confidenceScore: Double,
    val timestamp: String
)
