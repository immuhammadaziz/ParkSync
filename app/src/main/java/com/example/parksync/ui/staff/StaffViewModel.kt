package com.example.parksync.ui.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.Booking
import com.example.parksync.model.CheckoutResult
import com.example.parksync.repository.StaffRepository
import com.example.parksync.repository.StaffRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StaffUiState(
    val entryCodeInput: String = "",
    val checkInResult: Result<Booking>? = null,
    val todaysParkedCars: List<Booking> = emptyList(),
    val selectedBookingForCheckout: Booking? = null,
    val checkoutSummary: CheckoutResult? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val assignedLotId: String = "lot_1",
    val isWalkInSuccess: Boolean = false,
    val isCheckoutSuccess: Boolean = false
)

class StaffViewModel(
    private val staffRepository: StaffRepository = StaffRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffUiState())
    val uiState: StateFlow<StaffUiState> = _uiState.asStateFlow()

    init {
        loadTodaysParkedCars(_uiState.value.assignedLotId)
    }

    fun setAssignedLotId(lotId: String) {
        if (lotId.isNotBlank() && lotId != _uiState.value.assignedLotId) {
            _uiState.update { it.copy(assignedLotId = lotId) }
            loadTodaysParkedCars(lotId)
        }
    }

    private fun loadTodaysParkedCars(lotId: String) {
        viewModelScope.launch {
            staffRepository.getTodaysParkedCars(lotId).collect { bookings ->
                _uiState.update { it.copy(todaysParkedCars = bookings) }
            }
        }
    }

    fun updateEntryCodeInput(code: String) {
        _uiState.update { it.copy(entryCodeInput = code, errorMessage = null) }
    }

    fun scanQrToken(qrToken: String, onSuccess: ((Booking) -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = staffRepository.scanQrToken(_uiState.value.assignedLotId, qrToken)
            result.onSuccess { booking ->
                val checkoutResult = staffRepository.calculateCheckout(booking)
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        checkInResult = result,
                        selectedBookingForCheckout = booking,
                        checkoutSummary = checkoutResult,
                        entryCodeInput = ""
                    )
                }
                onSuccess?.invoke(booking)
            }.onFailure { exception ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        checkInResult = result,
                        errorMessage = exception.message ?: "This code is for another parking lot."
                    )
                }
            }
        }
    }

    fun verifyCode(code: String = _uiState.value.entryCodeInput, onSuccess: ((Booking) -> Unit)? = null) {
        val inputCode = code.ifBlank { _uiState.value.entryCodeInput }
        scanQrToken(inputCode, onSuccess)
    }

    fun registerWalkIn(plate: String, hours: Int, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = staffRepository.registerWalkIn(_uiState.value.assignedLotId, plate, hours)
            result.onSuccess { booking ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isWalkInSuccess = true
                    )
                }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Walk-in registration failed"
                    )
                }
            }
        }
    }

    fun selectCarForCheckout(booking: Booking) {
        val checkoutResult = staffRepository.calculateCheckout(booking)
        _uiState.update {
            it.copy(
                selectedBookingForCheckout = booking,
                checkoutSummary = checkoutResult
            )
        }
    }

    fun confirmCheckout(paymentCollected: Double? = null, onSuccess: (() -> Unit)? = null) {
        val targetBooking = _uiState.value.selectedBookingForCheckout ?: _uiState.value.checkoutSummary?.booking
        if (targetBooking == null) {
            _uiState.update { it.copy(errorMessage = "No booking selected for checkout") }
            return
        }

        val amountToCollect = paymentCollected ?: _uiState.value.checkoutSummary?.totalFee ?: targetBooking.amount

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = staffRepository.confirmCheckOut(targetBooking.id, amountToCollect)
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isCheckoutSuccess = true,
                        selectedBookingForCheckout = null,
                        checkoutSummary = null
                    )
                }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Check-out confirmation failed"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearCheckInResult() {
        _uiState.update { it.copy(checkInResult = null) }
    }
}
