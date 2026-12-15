package com.example.parksync.ui.superadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parksync.model.Lot
import com.example.parksync.model.Organization
import com.example.parksync.model.Payment
import com.example.parksync.model.User
import com.example.parksync.repository.SuperAdminRepository
import com.example.parksync.repository.SuperAdminRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SuperAdminUiState(
    val organizations: List<Organization> = emptyList(),
    val selectedOrg: Organization? = null,
    val users: List<User> = emptyList(),
    val lots: List<Lot> = emptyList(),
    val payments: List<Payment> = emptyList(),
    val isLoading: Boolean = false,
    val statusMessage: String? = null
)

class SuperAdminViewModel(
    private val repository: SuperAdminRepository = SuperAdminRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SuperAdminUiState())
    val uiState: StateFlow<SuperAdminUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            launch {
                repository.getAllOrganizations().collect { orgs ->
                    _uiState.update { state ->
                        val updatedSelected = state.selectedOrg?.let { selected ->
                            orgs.find { it.id == selected.id } ?: selected
                        }
                        state.copy(organizations = orgs, selectedOrg = updatedSelected)
                    }
                }
            }
            launch {
                repository.getAllUsers().collect { users ->
                    _uiState.update { it.copy(users = users) }
                }
            }
            launch {
                repository.getAllLots().collect { lots ->
                    _uiState.update { it.copy(lots = lots) }
                }
            }
            launch {
                repository.getAllPayments().collect { payments ->
                    _uiState.update { it.copy(payments = payments) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun selectOrg(org: Organization?) {
        _uiState.update { it.copy(selectedOrg = org) }
    }

    fun selectOrgById(orgId: String) {
        val org = _uiState.value.organizations.find { it.id == orgId }
        _uiState.update { it.copy(selectedOrg = org) }
    }

    fun addOrganization(name: String, adminEmail: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val result = repository.addOrganization(name, adminEmail)
            result.fold(
                onSuccess = { newOrg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = "Organization '${newOrg.name}' created successfully"
                        )
                    }
                    onComplete(true)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = error.message ?: "Failed to add organization"
                        )
                    }
                    onComplete(false)
                }
            )
        }
    }

    fun updateOrganization(org: Organization, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val result = repository.updateOrganization(org)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        val updatedSelected = state.selectedOrg?.let { selected ->
                            if (selected.id == org.id) org else selected
                        }
                        state.copy(
                            isLoading = false,
                            selectedOrg = updatedSelected,
                            statusMessage = "Organization updated successfully"
                        )
                    }
                    onComplete(true)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = error.message ?: "Failed to update organization"
                        )
                    }
                    onComplete(false)
                }
            )
        }
    }

    fun suspendOrganization(orgId: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val result = repository.suspendOrganization(orgId)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        val updatedSelected = state.selectedOrg?.let { selected ->
                            if (selected.id == orgId) selected.copy(status = "Suspended") else selected
                        }
                        state.copy(
                            isLoading = false,
                            selectedOrg = updatedSelected,
                            statusMessage = "Organization suspended successfully"
                        )
                    }
                    onComplete(true)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = error.message ?: "Failed to suspend organization"
                        )
                    }
                    onComplete(false)
                }
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
