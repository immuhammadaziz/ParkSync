package com.example.parksync.ui.orgadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.Booking
import com.example.parksync.model.IncomeSummary
import com.example.parksync.model.Lot
import com.example.parksync.model.User
import com.example.parksync.repository.OrgAdminRepository
import com.example.parksync.repository.OrgAdminRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrgAdminUiState(
    val todaysRevenue: Double = 0.0,
    val lots: List<Lot> = emptyList(),
    val selectedLot: Lot? = null,
    val staffList: List<User> = emptyList(),
    val selectedStaff: User? = null,
    val bookings: List<Booking> = emptyList(),
    val incomeSummary: IncomeSummary = IncomeSummary(),
    val pickedLat: Double? = null,
    val pickedLng: Double? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class OrgAdminViewModel(
    private val orgAdminRepository: OrgAdminRepository = OrgAdminRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrgAdminUiState())
    val uiState: StateFlow<OrgAdminUiState> = _uiState.asStateFlow()

    private var currentOrgId: String = "org_1"

    init {
        loadOrgData(currentOrgId)
    }

    fun setOrgId(orgId: String) {
        if (orgId.isNotBlank() && orgId != currentOrgId) {
            currentOrgId = orgId
            loadOrgData(orgId)
        }
    }

    private fun loadOrgData(orgId: String) {
        viewModelScope.launch {
            orgAdminRepository.getOrgLots(orgId).collect { lots ->
                _uiState.update { state ->
                    val updatedSelected = state.selectedLot?.let { sel ->
                        lots.find { it.id == sel.id } ?: sel
                    }
                    state.copy(lots = lots, selectedLot = updatedSelected ?: state.selectedLot)
                }
            }
        }

        viewModelScope.launch {
            orgAdminRepository.getOrgStaff(orgId).collect { staff ->
                _uiState.update { state ->
                    val updatedSelected = state.selectedStaff?.let { sel ->
                        staff.find { it.id == sel.id } ?: sel
                    }
                    state.copy(staffList = staff, selectedStaff = updatedSelected ?: state.selectedStaff)
                }
            }
        }

        viewModelScope.launch {
            orgAdminRepository.getOrgBookings(orgId).collect { bookings ->
                _uiState.update { it.copy(bookings = bookings) }
            }
        }

        viewModelScope.launch {
            orgAdminRepository.getOrgIncome(orgId).collect { summary ->
                _uiState.update { it.copy(incomeSummary = summary, todaysRevenue = summary.todaysRevenue) }
            }
        }
    }

    fun selectLot(lot: Lot?) {
        _uiState.update { it.copy(selectedLot = lot) }
    }

    fun selectStaff(staff: User?) {
        _uiState.update { it.copy(selectedStaff = staff) }
    }

    fun setLocationCoordinates(lat: Double, lng: Double) {
        _uiState.update { it.copy(pickedLat = lat, pickedLng = lng) }
    }

    fun addLot(
        name: String,
        address: String,
        totalSpots: Int,
        pricePerHour: Double,
        lat: Double? = null,
        lng: Double? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        val targetLat = lat ?: _uiState.value.pickedLat ?: 37.7749
        val targetLng = lng ?: _uiState.value.pickedLng ?: -122.4194

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = orgAdminRepository.addLot(
                orgId = currentOrgId,
                name = name,
                address = address,
                totalSpots = totalSpots,
                pricePerHour = pricePerHour,
                lat = targetLat,
                lng = targetLng
            )
            result.onSuccess {
                _uiState.update { state -> state.copy(isLoading = false, pickedLat = null, pickedLng = null) }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = exception.localizedMessage ?: "Failed to add lot") }
            }
        }
    }

    fun updateLot(
        lot: Lot,
        onSuccess: (() -> Unit)? = null
    ) {
        val updatedLot = if (_uiState.value.pickedLat != null && _uiState.value.pickedLng != null) {
            lot.copy(
                latitude = _uiState.value.pickedLat ?: lot.latitude,
                longitude = _uiState.value.pickedLng ?: lot.longitude
            )
        } else {
            lot
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = orgAdminRepository.updateLot(updatedLot)
            result.onSuccess {
                _uiState.update { state -> state.copy(isLoading = false, pickedLat = null, pickedLng = null) }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = exception.localizedMessage ?: "Failed to update lot") }
            }
        }
    }

    fun addStaff(
        name: String,
        email: String,
        lotId: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = orgAdminRepository.addStaff(currentOrgId, name, email, lotId)
            result.onSuccess {
                _uiState.update { state -> state.copy(isLoading = false) }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = exception.localizedMessage ?: "Failed to add staff") }
            }
        }
    }

    fun updateStaff(
        staff: User,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = orgAdminRepository.updateStaff(staff)
            result.onSuccess {
                _uiState.update { state -> state.copy(isLoading = false) }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = exception.localizedMessage ?: "Failed to update staff") }
            }
        }
    }

    fun removeStaff(
        staffId: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = orgAdminRepository.removeStaff(staffId)
            result.onSuccess {
                _uiState.update { state -> state.copy(isLoading = false, selectedStaff = null) }
                onSuccess?.invoke()
            }.onFailure { exception ->
                _uiState.update { state -> state.copy(isLoading = false, errorMessage = exception.localizedMessage ?: "Failed to remove staff") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
