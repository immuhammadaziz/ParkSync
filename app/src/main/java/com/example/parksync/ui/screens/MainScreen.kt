package com.example.parksync.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parksync.model.Lot
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.ListRow
import com.example.parksync.ui.components.ParkSyncMapView
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun MainScreen(
    driverViewModel: DriverViewModel? = null,
    onSelectLot: (Lot) -> Unit,
    onOpenProfile: () -> Unit
) {
    var localSearchQuery by remember { mutableStateOf("") }
    val uiState = driverViewModel?.uiState?.collectAsState()?.value

    val searchQuery = uiState?.searchQuery ?: localSearchQuery
    val lots = uiState?.lots ?: remember(localSearchQuery) {
        if (localSearchQuery.isBlank()) {
            SampleData.sampleLots
        } else {
            SampleData.sampleLots.filter {
                it.name.contains(localSearchQuery, ignoreCase = true) ||
                        it.address.contains(localSearchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        // Top Search Bar & Profile Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    localSearchQuery = query
                    driverViewModel?.searchLots(query)
                },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Search address or parking",
                        color = Color(0xFF475467),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF475467)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0B57D0),
                    unfocusedBorderColor = Color(0xFFE4E7EC),
                    focusedContainerColor = Color(0xFFF8F9FA),
                    unfocusedContainerColor = Color(0xFFF8F9FA),
                    focusedTextColor = Color(0xFF101828),
                    unfocusedTextColor = Color(0xFF101828)
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEDEFF2))
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profile Account",
                    tint = Color(0xFF0B57D0),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Active Booking Arrival Hold Banner (if any)
        uiState?.activeBooking?.let { booking ->
            if (booking.status == "Waiting" && uiState.isTimerActive) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7E0)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Arrival Hold Timer",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Arrival Hold Active: ${uiState.formattedHoldTime}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                            Text(
                                text = "Spot reserved at ${booking.lotName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Map Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ParkSyncMapView(
                modifier = Modifier.fillMaxSize(),
                lots = lots,
                selectedLot = uiState?.selectedLot,
                onSelectLot = { lot ->
                    driverViewModel?.selectLot(lot)
                    onSelectLot(lot)
                },
                onUserLocationDetected = { lat, lng ->
                    driverViewModel?.updateUserLocation(lat, lng)
                }
            )
        }

        // List Section Header & Items
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Nearby parking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828),
                modifier = Modifier.padding(vertical = 6.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(lots) { lot ->
                    val subtitleText = if (lot.address.contains("away")) {
                        lot.address
                    } else {
                        val index = lots.indexOf(lot)
                        val distStr = when (index % 3) {
                            0 -> "200 m away"
                            1 -> "450 m away"
                            else -> "700 m away"
                        }
                        "$distStr, ${lot.freeSpots} free"
                    }

                    ListRow(
                        title = lot.name,
                        subtitle = subtitleText,
                        badgeText = "${lot.freeSpots} free",
                        rightDetail = "$${String.format("%.2f", lot.pricePerHour)}/hr",
                        onClick = {
                            driverViewModel?.selectLot(lot)
                            onSelectLot(lot)
                        }
                    )
                }
            }
        }
    }
}
