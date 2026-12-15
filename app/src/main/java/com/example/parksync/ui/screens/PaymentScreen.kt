package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.model.Lot
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.driver.DriverViewModel

@Composable
fun PaymentScreen(
    lot: Lot,
    driverViewModel: DriverViewModel? = null,
    onPaymentSuccess: (Booking) -> Unit,
    onPaymentFailed: () -> Unit,
    onManageVehicles: () -> Unit,
    onBack: () -> Unit
) {
    val uiState = driverViewModel?.uiState?.collectAsState()?.value
    val vehicles = uiState?.vehicles ?: SampleData.sampleVehicles
    val isProcessing = uiState?.isPaymentProcessing == true

    var localSelectedHours by remember { mutableIntStateOf(uiState?.selectedDurationHours ?: 1) }
    val selectedHours = uiState?.selectedDurationHours ?: localSelectedHours

    var localSelectedVehicle by remember {
        mutableStateOf(
            uiState?.selectedVehiclePlate?.ifEmpty { null }
                ?: vehicles.firstOrNull()?.plateNumber
                ?: "7ABC123"
        )
    }
    val selectedVehiclePlate = if (uiState?.selectedVehiclePlate?.isNotEmpty() == true) {
        uiState.selectedVehiclePlate
    } else {
        localSelectedVehicle
    }

    val totalPrice = lot.pricePerHour * selectedHours

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Payment",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Booking Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101828)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FactRow(label = "Parking Lot", value = lot.name)
                    FactRow(label = "Hourly Rate", value = "$${String.format("%.2f", lot.pricePerHour)}/hr")
                    FactRow(label = "Total Amount", value = "$${String.format("%.2f", totalPrice)}")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Select Duration Chips (1, 2, 3 hours)
            Text(
                text = "Select Duration",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(1, 2, 3).forEach { hours ->
                    val isSelected = selectedHours == hours
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF0B57D0) else Color(0xFFF2F4F7))
                            .border(
                                1.dp,
                                if (isSelected) Color(0xFF0B57D0) else Color(0xFFE4E7EC),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = !isProcessing) {
                                localSelectedHours = hours
                                driverViewModel?.selectDuration(hours)
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$hours ${if (hours == 1) "Hour" else "Hours"}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF101828)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Select Vehicle Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Vehicle",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828)
                )
                TextButton(onClick = onManageVehicles, enabled = !isProcessing) {
                    Text(
                        text = "Add / Manage",
                        color = Color(0xFF0B57D0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                vehicles.forEach { vehicle ->
                    val isSelected = selectedVehiclePlate == vehicle.plateNumber
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isProcessing) {
                                localSelectedVehicle = vehicle.plateNumber
                                driverViewModel?.selectVehicle(vehicle.plateNumber)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFE3F2FD) else Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF0B57D0) else Color(0xFFE4E7EC)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = vehicle.model,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF101828)
                                )
                                Text(
                                    text = "Plate: ${vehicle.plateNumber}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF475467)
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "Selected",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B57D0)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Payment Method
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = "Card",
                        tint = Color(0xFF0B57D0)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Stripe Test Card (•••• 4242)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF101828)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = if (isProcessing) "Processing Payment..." else "Pay $${String.format("%.2f", totalPrice)}",
                enabled = !isProcessing,
                onClick = {
                    if (driverViewModel != null) {
                        driverViewModel.createBooking(
                            lotId = lot.id,
                            plate = selectedVehiclePlate,
                            hours = selectedHours
                        ) { booking ->
                            driverViewModel.processPayment(
                                bookingId = booking.id,
                                paymentMethod = "Stripe Test Card (•••• 4242)",
                                onSuccess = { onPaymentSuccess(booking) },
                                onError = onPaymentFailed
                            )
                        }
                    } else {
                        val fallbackBooking = SampleData.sampleBookings.first()
                        onPaymentSuccess(fallbackBooking)
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onPaymentFailed,
                enabled = !isProcessing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Simulate Failed Payment",
                    color = if (isProcessing) Color(0xFF98A2B3) else Color(0xFFB3261E),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
