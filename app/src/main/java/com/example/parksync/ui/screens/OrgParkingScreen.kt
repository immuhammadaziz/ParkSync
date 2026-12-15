package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Lot
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun OrgParkingScreen(
    lot: Lot,
    selectedLat: Double? = null,
    selectedLng: Double? = null,
    onPickLocation: () -> Unit,
    onSave: (Lot) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(lot.name) }
    var address by remember { mutableStateOf(lot.address) }
    var totalSpots by remember { mutableStateOf(lot.totalSpots.toString()) }
    var pricePerHour by remember { mutableStateOf(lot.pricePerHour.toString()) }

    val currentLat = selectedLat ?: lot.latitude
    val currentLng = selectedLng ?: lot.longitude

    val spotsInt = totalSpots.toIntOrNull() ?: lot.totalSpots
    val priceDouble = pricePerHour.toDoubleOrNull() ?: lot.pricePerHour

    val isFormValid = name.isNotBlank() && address.isNotBlank() && spotsInt > 0 && priceDouble > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Edit Parking Lot",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Edit Structure Info",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = name,
                onValueChange = { name = it },
                label = "Lot Name",
                placeholder = "Lot Name"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = address,
                onValueChange = { address = it },
                label = "Address",
                placeholder = "Address"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = totalSpots,
                onValueChange = { totalSpots = it },
                label = "Total Capacity",
                placeholder = "100",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = pricePerHour,
                onValueChange = { pricePerHour = it },
                label = "Price per Hour ($)",
                placeholder = "4.50",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(20.dp))

            PrimaryButton(
                text = "Set location on map (${String.format("%.4f", currentLat)}, ${String.format("%.4f", currentLng)})",
                containerColor = Color(0xFFEDEFF2),
                onClick = onPickLocation
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Save Changes",
                enabled = isFormValid,
                onClick = {
                    val updatedLot = lot.copy(
                        name = name.trim(),
                        address = address.trim(),
                        totalSpots = spotsInt,
                        pricePerHour = priceDouble,
                        latitude = currentLat,
                        longitude = currentLng
                    )
                    onSave(updatedLot)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
