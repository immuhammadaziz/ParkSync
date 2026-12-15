package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.repository.StaffRepositoryImpl
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.staff.StaffViewModel

@Composable
fun CheckOutScreen(
    booking: Booking,
    staffViewModel: StaffViewModel? = null,
    onConfirmCheckout: () -> Unit,
    onBack: () -> Unit
) {
    val uiState = staffViewModel?.uiState?.collectAsState()?.value
    val checkoutSummary = uiState?.checkoutSummary
        ?: remember(booking) { StaffRepositoryImpl().calculateCheckout(booking) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Check Out",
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Check-Out Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101828)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FactRow(label = "License Plate", value = booking.plate)
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Parking Lot", value = booking.lotName)
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Spot Assigned", value = booking.spot)
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Parked Duration", value = "${booking.hours} hours")
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Entry Code", value = booking.entryCode)
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Base Fee", value = "$${String.format("%.2f", checkoutSummary.baseFee)}")

                        if (checkoutSummary.overstayHours > 0) {
                            HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                            FactRow(
                                label = "Overstay Fee (${checkoutSummary.overstayHours} hrs)",
                                value = "+$${String.format("%.2f", checkoutSummary.overstayFee)}"
                            )
                        }

                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Total Fee Due", value = "$${String.format("%.2f", checkoutSummary.totalFee)}")
                    }
                }

                uiState?.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(modifier = Modifier.padding(top = 32.dp)) {
                PrimaryButton(
                    text = if (uiState?.isLoading == true) "Processing..." else "Confirm Check-Out",
                    enabled = uiState?.isLoading != true,
                    onClick = {
                        if (staffViewModel != null) {
                            staffViewModel.confirmCheckout(checkoutSummary.totalFee) {
                                onConfirmCheckout()
                            }
                        } else {
                            onConfirmCheckout()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
