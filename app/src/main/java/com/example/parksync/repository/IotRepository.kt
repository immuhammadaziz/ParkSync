package com.example.parksync.repository

import com.example.parksync.model.CameraScanEvent
import com.example.parksync.model.IotDevice
import com.example.parksync.model.SlotStatus
import kotlinx.coroutines.flow.Flow

interface IotRepository {
    fun getIotDevicesForLot(lotId: String): Flow<List<IotDevice>>
    fun getAllIotDevices(): Flow<List<IotDevice>>
    fun getSlotStatusesForLot(lotId: String): Flow<List<SlotStatus>>
    fun getRecentCameraScans(lotId: String): Flow<List<CameraScanEvent>>
    fun simulatedScanPlate(lotId: String, plate: String): CameraScanEvent
}
