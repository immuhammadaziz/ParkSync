package com.example.parksync.repository

import com.example.parksync.model.CameraScanEvent
import com.example.parksync.model.IotDevice
import com.example.parksync.model.SampleIotData
import com.example.parksync.model.SlotStatus
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IotRepositoryImpl : IotRepository {
    private val devicesFlow = MutableStateFlow(SampleIotData.sampleIotDevices)
    private val slotsFlow = MutableStateFlow(SampleIotData.sampleSlotStatuses)
    private val scansFlow = MutableStateFlow(SampleIotData.sampleCameraScanEvents)

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    init {
        // Setup real-time Firebase Firestore snapshot listeners for IoT device slot telemetry if Firebase is active
        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("slots").addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null && !snapshot.isEmpty) {
                        val firebaseSlots = snapshot.documents.mapNotNull { doc ->
                            val slotNum = doc.getString("slotNumber") ?: doc.id
                            val lotId = doc.getString("lotId") ?: "lot_1"
                            val isOccupied = doc.getBoolean("isOccupied") ?: false
                            val occupiedPlate = doc.getString("occupiedPlate")
                            val lastUpdated = doc.getString("lastUpdated") ?: "Live"

                            SlotStatus(
                                id = doc.id,
                                lotId = lotId,
                                slotNumber = slotNum,
                                isOccupied = isOccupied,
                                occupiedPlate = occupiedPlate,
                                lastUpdated = lastUpdated
                            )
                        }
                        if (firebaseSlots.isNotEmpty()) {
                            slotsFlow.update { firebaseSlots }
                        }
                    }
                }
            } catch (_: Exception) {
                // Graceful fallback to local IoT telemetry stream
            }
        }
    }

    override fun getIotDevicesForLot(lotId: String): Flow<List<IotDevice>> {
        return devicesFlow.map { list -> list.filter { it.lotId == lotId } }
    }

    override fun getAllIotDevices(): Flow<List<IotDevice>> {
        return devicesFlow
    }

    override fun getSlotStatusesForLot(lotId: String): Flow<List<SlotStatus>> {
        return slotsFlow.map { list ->
            val lotSlots = list.filter { it.lotId == lotId }
            if (lotSlots.isEmpty()) {
                (1..20).map { i ->
                    val slotNum = String.format(Locale.US, "A-%02d", i)
                    SlotStatus(
                        id = "slot_${lotId}_$i",
                        lotId = lotId,
                        slotNumber = slotNum,
                        isOccupied = i % 3 == 0,
                        occupiedPlate = if (i % 3 == 0) "PLATE-$i" else null,
                        lastUpdated = "Live IoT Telemetry"
                    )
                }
            } else {
                lotSlots
            }
        }
    }

    override fun getRecentCameraScans(lotId: String): Flow<List<CameraScanEvent>> {
        return scansFlow.map { list -> list.filter { it.lotId == lotId } }
    }

    override fun simulatedScanPlate(lotId: String, plate: String): CameraScanEvent {
        val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val newEvent = CameraScanEvent(
            id = "scan_${System.currentTimeMillis()}",
            lotId = lotId,
            cameraName = "Gate Camera #1 (ANPR)",
            plateNumber = plate.uppercase(Locale.US),
            confidenceScore = 0.998,
            timestamp = timeStr
        )

        scansFlow.update { current ->
            listOf(newEvent) + current
        }

        devicesFlow.update { current ->
            current.map { dev ->
                if (dev.lotId == lotId && dev.type.contains("ANPR")) {
                    dev.copy(
                        lastPlateScanned = plate.uppercase(Locale.US),
                        lastScanTime = timeStr
                    )
                } else {
                    dev
                }
            }
        }

        return newEvent
    }
}
