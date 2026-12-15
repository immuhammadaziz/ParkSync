package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun ReceiptScreen(
    booking: Booking,
    driverViewModel: DriverViewModel? = null,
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
            title = "Receipt",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6F4EA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = Color(0xFF146C2E),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Payment Complete",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Text(
                text = "Transaction ID: TXN-${currentBooking.id.uppercase()}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF475467)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Receipt Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101828)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FactRow(label = "Parking Lot", value = currentBooking.lotName)
                    HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Date & Time", value = currentBooking.createdAt)
                    HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Duration", value = "${currentBooking.hours} hours")
                    HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "License Plate", value = currentBooking.plate)
                    HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Entry Code", value = currentBooking.entryCode)
                    HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                    FactRow(label = "Total Paid", value = "$${String.format("%.2f", currentBooking.amount)}")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
