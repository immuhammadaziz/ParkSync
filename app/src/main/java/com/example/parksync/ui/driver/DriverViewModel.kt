package com.example.parksync.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.Booking
import com.example.parksync.model.Lot
import com.example.parksync.model.Vehicle
import com.example.parksync.repository.DriverRepository
import com.example.parksync.repository.DriverRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DriverUiState(
    val searchQuery: String = "",
    val lots: List<Lot> = emptyList(),
    val selectedLot: Lot? = null,
    val vehicles: List<Vehicle> = emptyList(),
    val selectedVehiclePlate: String = "",
    val selectedDurationHours: Int = 1,
    val activeBooking: Booking? = null,
    val bookingHistory: List<Booking> = emptyList(),
    val allBookings: List<Booking> = emptyList(),
    val holdTimeRemainingSeconds: Long = 1800L, // 30-minute arrival timer
    val isTimerActive: Boolean = false,
    val isLoading: Boolean = false,
    val isPaymentProcessing: Boolean = false,
    val errorMessage: String? = null,
    val lastCreatedBooking: Booking? = null
) {
    val formattedHoldTime: String
        get() {
            val minutes = holdTimeRemainingSeconds / 60
            val seconds = holdTimeRemainingSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }
}

class DriverViewModel(
    private val driverRepository: DriverRepository = DriverRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverUiState())
    val uiState: StateFlow<DriverUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var currentDriverId: String = "user_driver_1"

    init {
        loadLots("")
        loadVehicles(currentDriverId)
        loadBookings(currentDriverId)
    }

    fun setDriverId(driverId: String) {
        if (currentDriverId != driverId) {
            currentDriverId = driverId
            loadVehicles(driverId)
            loadBookings(driverId)
        }
    }

    fun updateUserLocation(lat: Double, lng: Double) {
        driverRepository.updateUserLocation(lat, lng)
    }

    fun searchLots(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadLots(query)
    }

    private fun loadLots(query: String) {
        viewModelScope.launch {
            driverRepository.searchLots(query).collect { lotList ->
                _uiState.update { state ->
                    val updatedSelected = state.selectedLot?.let { sel ->
                        lotList.find { it.id == sel.id } ?: sel
                    }
                    state.copy(lots = lotList, selectedLot = updatedSelected ?: state.selectedLot)
                }
            }
        }
    }

    fun selectLot(lot: Lot?) {
        _uiState.update { it.copy(selectedLot = lot) }
    }

    fun selectLotById(lotId: String) {
        viewModelScope.launch {
            driverRepository.getLotDetails(lotId).collectLatest { lot ->
                _uiState.update { it.copy(selectedLot = lot) }
            }
        }
    }

    fun selectDuration(hours: Int) {
        _uiState.update { it.copy(selectedDurationHours = hours) }
    }

    fun selectVehicle(plate: String) {
        _uiState.update { it.copy(selectedVehiclePlate = plate) }
    }

    fun addVehicle(plate: String, model: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val success = driverRepository.addVehicle(currentDriverId, plate, model)
            if (success) {
                _uiState.update { it.copy(selectedVehiclePlate = plate, isLoading = false) }
                onComplete?.invoke()
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to add vehicle") }
            }
        }
    }

    private fun loadVehicles(driverId: String) {
        viewModelScope.launch {
            driverRepository.getSavedVehicles(driverId).collect { vehicleList ->
                _uiState.update { state ->
                    val currentPlate = state.selectedVehiclePlate.ifEmpty {
                        vehicleList.firstOrNull()?.plateNumber ?: ""
                    }
                    state.copy(vehicles = vehicleList, selectedVehiclePlate = currentPlate)
                }
            }
        }
    }

    private fun loadBookings(driverId: String) {
        viewModelScope.launch {
            driverRepository.getDriverBookings(driverId).collect { bookings ->
                val active = bookings.firstOrNull { it.status == "Waiting" || it.status == "Parked" }
                val history = bookings.filter { it.status != "Waiting" && it.status != "Parked" }

                _uiState.update { state ->
                    state.copy(
                        activeBooking = active,
                        bookingHistory = history,
                        allBookings = bookings
                    )
                }

                if (active != null && active.status == "Waiting") {
                    startHoldTimer(active)
                } else if (active?.status == "Parked") {
                    stopHoldTimer()
                }
            }
        }
    }

    fun createBooking(
        lotId: String,
        plate: String,
        hours: Int,
        onSuccess: ((Booking) -> Unit)? = null
    ) {
        if (_uiState.value.isPaymentProcessing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isPaymentProcessing = true) }
            try {
                val booking = driverRepository.createBooking(currentDriverId, lotId, plate, hours)
                _uiState.update {
                    it.copy(
                        lastCreatedBooking = booking,
                        isLoading = false
                    )
                }
                startHoldTimer(booking)
                onSuccess?.invoke(booking)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isPaymentProcessing = false,
                        errorMessage = e.localizedMessage ?: "Failed to create booking"
                    )
                }
            }
        }
    }

    fun processPayment(
        bookingId: String,
        paymentMethod: String = "Card (•••• 4242)",
        onSuccess: (() -> Unit)? = null,
        onError: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val intentId = driverRepository.createPaymentIntent(bookingId, _uiState.value.selectedLot?.pricePerHour ?: 5.0)
            val success = driverRepository.verifyPaymentServerSide(intentId, bookingId)
            if (success) {
                stopHoldTimer()
                _uiState.update { it.copy(isLoading = false, isPaymentProcessing = false) }
                onSuccess?.invoke()
            } else {
                _uiState.update { it.copy(isLoading = false, isPaymentProcessing = false, errorMessage = "Payment failed") }
                onError?.invoke()
            }
        }
    }

    fun cancelBooking(bookingId: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val success = driverRepository.cancelBooking(bookingId)
            if (success) {
                stopHoldTimer()
                _uiState.update { it.copy(isLoading = false) }
                onComplete?.invoke()
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to cancel booking") }
            }
        }
    }

    private fun startHoldTimer(booking: Booking) {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerActive = true, holdTimeRemainingSeconds = 1800L) }
        timerJob = viewModelScope.launch {
            var remaining = 1800L
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.update { it.copy(holdTimeRemainingSeconds = remaining) }
            }
            driverRepository.expireBooking(booking.id)
            _uiState.update {
                it.copy(
                    isTimerActive = false,
                    holdTimeRemainingSeconds = 0L,
                    errorMessage = "30-minute arrival hold expired. Spot released."
                )
            }
        }
    }

    private fun stopHoldTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isTimerActive = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
