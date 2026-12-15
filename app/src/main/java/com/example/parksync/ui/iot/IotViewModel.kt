package com.example.parksync.ui.iot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.CameraScanEvent
import com.example.parksync.model.IotDevice
import com.example.parksync.model.SlotStatus
import com.example.parksync.repository.IotRepository
import com.example.parksync.repository.IotRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IotUiState(
    val devices: List<IotDevice> = emptyList(),
    val allDevices: List<IotDevice> = emptyList(),
    val slotStatuses: List<SlotStatus> = emptyList(),
    val cameraScanEvents: List<CameraScanEvent> = emptyList(),
    val latestScannedPlate: CameraScanEvent? = null,
    val activeSensorsCount: Int = 0,
    val totalSensorsCount: Int = 0,
    val systemUptime: String = "99.8%",
    val liveTickerCount: Int = 0,
    val selectedLotId: String = "lot_1"
) {
    val freeSlotsCount: Int
        get() = slotStatuses.count { !it.isOccupied }

    val occupiedSlotsCount: Int
        get() = slotStatuses.count { it.isOccupied }
}

class IotViewModel(
    private val iotRepository: IotRepository = IotRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(IotUiState())
    val uiState: StateFlow<IotUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    init {
        loadDataForLot(_uiState.value.selectedLotId)
        loadAllDevices()
        startLiveTicker()
    }

    fun setSelectedLotId(lotId: String) {
        if (lotId.isNotBlank() && lotId != _uiState.value.selectedLotId) {
            _uiState.update { it.copy(selectedLotId = lotId) }
            loadDataForLot(lotId)
        }
    }

    private fun loadAllDevices() {
        viewModelScope.launch {
            iotRepository.getAllIotDevices().collect { devices ->
                val activeCount = devices.sumOf { it.activeSensorsCount }
                val totalCount = devices.sumOf { it.totalSensorsCount }
                _uiState.update {
                    it.copy(
                        allDevices = devices,
                        activeSensorsCount = activeCount,
                        totalSensorsCount = totalCount
                    )
                }
            }
        }
    }

    private fun loadDataForLot(lotId: String) {
        viewModelScope.launch {
            launch {
                iotRepository.getIotDevicesForLot(lotId).collect { devices ->
                    _uiState.update { it.copy(devices = devices) }
                }
            }
            launch {
                iotRepository.getSlotStatusesForLot(lotId).collect { slots ->
                    _uiState.update { it.copy(slotStatuses = slots) }
                }
            }
            launch {
                iotRepository.getRecentCameraScans(lotId).collect { scans ->
                    _uiState.update {
                        it.copy(
                            cameraScanEvents = scans,
                            latestScannedPlate = scans.firstOrNull()
                        )
                    }
                }
            }
        }
    }

    fun simulatedScanPlate(lotId: String = _uiState.value.selectedLotId, plate: String? = null): CameraScanEvent {
        val samplePlates = listOf("7ABC123", "9XYZ888", "4MNO555", "2EFG777", "8PQR111", "5K9L221")
        val plateToScan = plate ?: samplePlates.random()
        val event = iotRepository.simulatedScanPlate(lotId, plateToScan)
        _uiState.update { it.copy(latestScannedPlate = event) }
        return event
    }

    private fun startLiveTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(5000)
                _uiState.update { it.copy(liveTickerCount = it.liveTickerCount + 1) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
