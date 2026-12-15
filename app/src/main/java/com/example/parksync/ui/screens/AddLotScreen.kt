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
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun AddLotScreen(
    onLotCreated: (name: String, address: String, totalSpots: Int, pricePerHour: Double) -> Unit,
    onPickLocation: () -> Unit,
    selectedLat: Double?,
    selectedLng: Double?,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var totalSpots by remember { mutableStateOf("100") }
    var pricePerHour by remember { mutableStateOf("4.00") }

    val spotsInt = totalSpots.toIntOrNull() ?: 0
    val priceDouble = pricePerHour.toDoubleOrNull() ?: 0.0

    val isFormValid = name.isNotBlank() && address.isNotBlank() && spotsInt > 0 && priceDouble > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Add Parking Lot",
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
                text = "Parking Lot Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = name,
                onValueChange = { name = it },
                label = "Lot Name",
                placeholder = "e.g. Grand Central Lot"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = address,
                onValueChange = { address = it },
                label = "Address",
                placeholder = "e.g. 100 Main St"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = totalSpots,
                onValueChange = { totalSpots = it },
                label = "Total Capacity (Spots)",
                placeholder = "100",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = pricePerHour,
                onValueChange = { pricePerHour = it },
                label = "Price per Hour ($)",
                placeholder = "4.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(20.dp))

            PrimaryButton(
                text = if (selectedLat != null && selectedLng != null) {
                    "Location set (${String.format("%.4f", selectedLat)}, ${String.format("%.4f", selectedLng)})"
                } else {
                    "Set location on map"
                },
                containerColor = Color(0xFFEDEFF2),
                onClick = onPickLocation
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Save Parking Lot",
                enabled = isFormValid,
                onClick = {
                    onLotCreated(name.trim(), address.trim(), spotsInt, priceDouble)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
