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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parksync.model.Booking
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun BookingScreen(
    booking: Booking,
    driverViewModel: DriverViewModel? = null,
    onNavigate: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit
) {
    val uiState = driverViewModel?.uiState?.collectAsState()?.value
    val currentBooking = uiState?.allBookings?.find { it.id == booking.id } ?: booking

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Booking Details",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Arrival Hold Timer Banner (If Waiting status & timer active)
            if (currentBooking.status == "Waiting" && uiState?.isTimerActive == true) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7E0)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.padding(start = 8.dp))
                        Column {
                            Text(
                                text = "Arrival Hold: ${uiState.formattedHoldTime}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                            Text(
                                text = "Spot held for 30 mins after booking",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }
            }

            // QR / Entry Code Display Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Entry Code",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101828)
                        )

                        // Status Badge
                        val (bgColor, textColor) = when (currentBooking.status) {
                            "Parked" -> Color(0xFFE6F4EA) to Color(0xFF146C2E)
                            "Waiting" -> Color(0xFFFEF7E0) to Color(0xFFB45309)
                            "Cancelled" -> Color(0xFFFCE8E6) to Color(0xFFB3261E)
                            else -> Color(0xFFEDEFF2) to Color(0xFF475467)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentBooking.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Real, 100% Scannable ZXing QR Code
                    com.example.parksync.ui.components.ParkSyncQrCode(
                        content = currentBooking.entryCode,
                        size = 150.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentBooking.entryCode,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = Color(0xFF0B57D0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Booking Details FactRows
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    FactRow(label = "Parking Lot", value = currentBooking.lotName)
                    HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Spot Assigned", value = currentBooking.spot)
                    HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Duration", value = "${currentBooking.hours} hrs")
                    HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "License Plate", value = currentBooking.plate)
                    HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Total Amount", value = "$${String.format("%.2f", currentBooking.amount)}")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Actions
            PrimaryButton(
                text = "Navigate",
                onClick = onNavigate
            )

            if (currentBooking.status == "Waiting" || currentBooking.status == "Parked") {
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryButton(
                    text = "Cancel Booking",
                    containerColor = Color(0xFFB3261E),
                    onClick = {
                        if (driverViewModel != null) {
                            driverViewModel.cancelBooking(currentBooking.id, onCancel)
                        } else {
                            onCancel()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
