package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Lot
import com.example.parksync.model.SlotStatus
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.driver.DriverViewModel
import com.example.parksync.ui.iot.IotViewModel

@Composable
fun DetailsScreen(
    lot: Lot,
    driverViewModel: DriverViewModel? = null,
    iotViewModel: IotViewModel? = null,
    onReserveSpot: () -> Unit,
    onBack: () -> Unit
) {
    val actualIotVM = iotViewModel ?: remember { IotViewModel() }
    val iotUiState by actualIotVM.uiState.collectAsState()

    LaunchedEffect(lot.id) {
        actualIotVM.setSelectedLotId(lot.id)
    }

    val freeSlots = if (iotUiState.slotStatuses.isNotEmpty()) iotUiState.freeSlotsCount else lot.freeSpots
    val totalSlots = if (iotUiState.slotStatuses.isNotEmpty()) iotUiState.slotStatuses.size else lot.totalSpots

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Parking Details",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Main Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lot.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF101828)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lot.address,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF475467)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (freeSlots > 0) Color(0xFFE6F4EA) else Color(0xFFFCE8E6)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (freeSlots > 0) "$freeSlots / $totalSlots free" else "Full",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (freeSlots > 0) Color(0xFF146C2E) else Color(0xFFB3261E)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Live Spot Status Badge (Read-Only Real-time IoT Data)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF3FE)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7DFFC))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B57D0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sensors,
                                        contentDescription = "Real-time Sensors",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "$freeSlots of $totalSlots spots available",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B57D0)
                                    )
                                    Text(
                                        text = "Live telemetry from IoT slot sensors",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF475467)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = Color(0xFFE4E7EC))
                        Spacer(modifier = Modifier.height(16.dp))

                        FactRow(
                            label = "Price per hour",
                            value = "$${String.format("%.2f", lot.pricePerHour)}"
                        )
                        FactRow(
                            label = "Available Spots",
                            value = "$freeSlots"
                        )
                        FactRow(
                            label = "Total Capacity",
                            value = "$totalSlots"
                        )
                        FactRow(
                            label = "Organization ID",
                            value = lot.orgId
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Live Spot Availability Grid (Read-Only)
                Text(
                    text = "Spot Availability",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828)
                )

                Spacer(modifier = Modifier.height(12.dp))

                SlotGridSection(
                    slots = iotUiState.slotStatuses
                )
            }

            Column(modifier = Modifier.padding(top = 24.dp)) {
                PrimaryButton(
                    text = "Reserve spot",
                    enabled = freeSlots > 0,
                    onClick = {
                        driverViewModel?.selectLot(lot)
                        onReserveSpot()
                    }
                )
            }
        }
    }
}

@Composable
private fun SlotGridSection(
    slots: List<SlotStatus>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFE6F4EA))
                        .border(1.5.dp, Color(0xFF146C2E), RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF344054)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFCE8E6))
                        .border(1.5.dp, Color(0xFFB3261E), RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Occupied",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF344054)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Read-only visual grid driven by real-time Firebase / IoT sensor data
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            userScrollEnabled = false
        ) {
            items(slots.take(20)) { slot ->
                val isOccupied = slot.isOccupied
                val bgColor = if (isOccupied) Color(0xFFFCE8E6) else Color(0xFFE6F4EA)
                val borderColor = if (isOccupied) Color(0xFFF5C6CB) else Color(0xFFA3E0B4)
                val textColor = if (isOccupied) Color(0xFFB3261E) else Color(0xFF146C2E)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = slot.slotNumber,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}
