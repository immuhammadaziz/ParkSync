package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.SampleData
import com.example.parksync.model.Vehicle
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ListRow
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun VehiclesScreen(
    driverViewModel: DriverViewModel? = null,
    onBack: () -> Unit
) {
    val uiState = driverViewModel?.uiState?.collectAsState()?.value
    val localVehicles = remember { mutableStateListOf(*SampleData.sampleVehicles.toTypedArray()) }
    val vehiclesList = uiState?.vehicles ?: localVehicles

    var plateNumber by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "My Vehicles",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Add New Vehicle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101828)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        ParkSyncTextField(
                            value = plateNumber,
                            onValueChange = { plateNumber = it },
                            label = "Plate Number",
                            placeholder = "e.g. 7ABC123"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ParkSyncTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = "Vehicle Model",
                            placeholder = "e.g. Tesla Model 3"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PrimaryButton(
                            text = "Add Vehicle",
                            enabled = plateNumber.isNotBlank() && model.isNotBlank(),
                            onClick = {
                                val trimmedPlate = plateNumber.trim()
                                val trimmedModel = model.trim()

                                if (driverViewModel != null) {
                                    driverViewModel.addVehicle(trimmedPlate, trimmedModel)
                                } else {
                                    localVehicles.add(
                                        Vehicle(
                                            id = "veh_${System.currentTimeMillis()}",
                                            plateNumber = trimmedPlate,
                                            model = trimmedModel
                                        )
                                    )
                                }
                                plateNumber = ""
                                model = ""
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Saved Vehicles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(vehiclesList) { vehicle ->
                ListRow(
                    title = vehicle.model,
                    subtitle = "Plate: ${vehicle.plateNumber}",
                    badgeText = "Saved",
                    onClick = {}
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
