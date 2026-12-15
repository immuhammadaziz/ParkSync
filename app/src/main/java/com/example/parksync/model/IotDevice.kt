package com.example.parksync.model

data class IotDevice(
    val id: String,
    val lotId: String,
    val lotName: String,
    val name: String,
    val type: String,
    val status: String,
    val lastPlateScanned: String?,
    val lastScanTime: String,
    val activeSensorsCount: Int,
    val totalSensorsCount: Int
)
