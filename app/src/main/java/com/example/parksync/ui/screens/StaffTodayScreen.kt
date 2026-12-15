package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ListRow
import com.example.parksync.ui.staff.StaffViewModel

@Composable
fun StaffTodayScreen(
    staffViewModel: StaffViewModel? = null,
    onSelectParkedCar: (Booking) -> Unit,
    onBack: () -> Unit
) {
    val uiState = staffViewModel?.uiState?.collectAsState()?.value
    val parkedBookings = uiState?.todaysParkedCars ?: remember {
        SampleData.sampleBookings.filter { it.status == "Parked" || it.status == "Waiting" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Today's Bookings",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(parkedBookings) { booking ->
                ListRow(
                    title = "Plate: ${booking.plate}",
                    subtitle = "Spot: ${booking.spot} • ${booking.lotName}",
                    rightDetail = "$${String.format("%.2f", booking.amount)}",
                    badgeText = "Check Out",
                    onClick = {
                        staffViewModel?.selectCarForCheckout(booking)
                        onSelectParkedCar(booking)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
