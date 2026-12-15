package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ListRow
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun MyBookingsScreen(
    driverViewModel: DriverViewModel? = null,
    onSelectBooking: (Booking) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Active, 1 = Past
    val uiState = driverViewModel?.uiState?.collectAsState()?.value

    val allBookings = uiState?.allBookings ?: SampleData.sampleBookings

    val activeBookings = remember(allBookings) {
        allBookings.filter { it.status == "Waiting" || it.status == "Parked" }
    }
    val pastBookings = remember(allBookings) {
        allBookings.filter { it.status != "Waiting" && it.status != "Parked" }
    }

    val currentList = if (selectedTab == 0) activeBookings else pastBookings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "My Bookings",
            onBackClick = onBack
        )

        // Tabs Header (Active / Past)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF2F4F7))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 0) Color.White else Color.Transparent)
                    .clickable { selectedTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Active (${activeBookings.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 0) Color(0xFF0B57D0) else Color(0xFF475467)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 1) Color.White else Color.Transparent)
                    .clickable { selectedTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Past (${pastBookings.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 1) Color(0xFF0B57D0) else Color(0xFF475467)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (currentList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedTab == 0) "No active bookings" else "No past bookings",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF475467)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(currentList) { booking ->
                    ListRow(
                        title = booking.lotName,
                        subtitle = "Spot: ${booking.spot} • ${booking.plate}",
                        rightDetail = "$${String.format("%.2f", booking.amount)}",
                        badgeText = booking.status,
                        onClick = { onSelectBooking(booking) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
