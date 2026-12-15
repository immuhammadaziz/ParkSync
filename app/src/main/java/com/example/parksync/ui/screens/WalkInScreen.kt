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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.iot.IotViewModel
import com.example.parksync.ui.staff.StaffViewModel
import java.util.Locale

@Composable
fun WalkInScreen(
    staffViewModel: StaffViewModel? = null,
    iotViewModel: IotViewModel? = null,
    initialPlate: String = "",
    onCheckInWalkIn: (plate: String, hours: Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState = staffViewModel?.uiState?.collectAsState()?.value
    val actualIotVM = iotViewModel ?: remember { IotViewModel() }

    var plateNumber by remember { mutableStateOf(initialPlate) }
    var selectedHours by remember { mutableIntStateOf(1) }
    var lastScannedConfidence by remember { mutableStateOf<Double?>(if (initialPlate.isNotBlank()) 0.998 else null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Walk-In Check-In",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ANPR/OCR Plate Scanner Card Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        val event = actualIotVM.simulatedScanPlate()
                        plateNumber = event.plateNumber
                        lastScannedConfidence = event.confidenceScore
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7DFFC))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0B57D0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Scan ANPR",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusWeak,
                                contentDescription = null,
                                tint = Color(0xFF0B57D0),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Scan Plate via ANPR Camera",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B57D0)
                            )
                        }
                        Text(
                            text = "Tap to trigger simulated ANPR/OCR camera recognition",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475467)
                        )
                    }
                }
            }

            lastScannedConfidence?.let { score ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE6F4EA))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ANPR Detected Plate: High Confidence ${String.format(Locale.getDefault(), "%.1f", score * 100)}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF146C2E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Vehicle Entry",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = plateNumber,
                onValueChange = { plateNumber = it },
                label = "License Plate Number",
                placeholder = "e.g. 9XYZ123"
            )

            uiState?.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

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
                            .clickable { selectedHours = hours }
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

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = if (uiState?.isLoading == true) "Registering..." else "Check In Walk-In",
                enabled = plateNumber.isNotBlank() && uiState?.isLoading != true,
                onClick = {
                    val plate = plateNumber.trim()
                    if (staffViewModel != null) {
                        staffViewModel.registerWalkIn(plate, selectedHours) {
                            onCheckInWalkIn(plate, selectedHours)
                        }
                    } else {
                        onCheckInWalkIn(plate, selectedHours)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
