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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Booking
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton
import com.example.parksync.ui.staff.StaffViewModel

@Composable
fun StaffCheckScreen(
    staffViewModel: StaffViewModel? = null,
    onCheckInCode: (code: String) -> Unit,
    onWalkInCar: () -> Unit,
    onTodaysBookings: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val uiState = staffViewModel?.uiState?.collectAsState()?.value

    var entryCode by remember { mutableStateOf("") }
    var scannedBooking by remember { mutableStateOf<Booking?>(null) }
    var isScanningQr by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        BackHeader(
            title = "Staff Check-In",
            endAction = {
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDEFF2))
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile Account",
                        tint = Color(0xFF0B57D0),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // MAIN QR SCANNER & RESERVATION DETAILS CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE3F2FD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "QR Scanner",
                                    tint = Color(0xFF0B57D0),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = "Scan Driver QR Code",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF101828)
                                )
                                Text(
                                    text = "1-Tap instant check-in via camera",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF475467)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (scannedBooking == null) {
                        // Scanner Viewfinder Preview Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8F9FA))
                                .border(1.dp, Color(0xFFE4E7EC), RoundedCornerShape(12.dp))
                                .clickable {
                                    isScanningQr = true
                                    val matched = SampleData.sampleBookings.find { it.entryCode == "PS-8392" }
                                        ?: SampleData.sampleBookings.first()
                                    scannedBooking = matched
                                    isScanningQr = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "QR Viewfinder",
                                    tint = Color(0xFF0B57D0),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap to open QR camera scanner",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF667085)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        PrimaryButton(
                            text = if (isScanningQr) "Opening Camera..." else "Scan QR Code",
                            enabled = !isScanningQr,
                            onClick = {
                                isScanningQr = true
                                val matched = SampleData.sampleBookings.find { it.entryCode == "PS-8392" }
                                    ?: SampleData.sampleBookings.first()
                                scannedBooking = matched
                                isScanningQr = false
                            }
                        )
                    } else {
                        // SCANNED RESERVATION DETAILS (Booking Number, Driver's Car Number, Booked Slot Info)
                        val b = scannedBooking!!

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Scanned Reservation",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF101828)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (b.status == "Parked") Color(0xFFE3F2FD) else Color(0xFFE6F4EA))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = b.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (b.status == "Parked") Color(0xFF0B57D0) else Color(0xFF146C2E),
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFFE4E7EC))
                        Spacer(modifier = Modifier.height(12.dp))

                        FactRow(label = "Booking Number", value = b.entryCode)
                        FactRow(label = "Driver's Car Number", value = b.plate)
                        FactRow(label = "Booked Slot Info", value = b.spot)
                        FactRow(label = "Parking Lot", value = b.lotName)
                        FactRow(label = "Reserved Duration", value = "${b.hours} hrs")

                        Spacer(modifier = Modifier.height(20.dp))

                        PrimaryButton(
                            text = if (b.status == "Parked") "Open Check-Out" else "Confirm Check-In",
                            onClick = {
                                val codeToVerify = b.entryCode
                                if (staffViewModel != null) {
                                    staffViewModel.verifyCode(codeToVerify) { _ ->
                                        onCheckInCode(codeToVerify)
                                    }
                                } else {
                                    onCheckInCode(codeToVerify)
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { scannedBooking = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Scan Another QR Code",
                                color = Color(0xFF0B57D0),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // MANUAL ENTRY BACKUP CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Or Enter Code Manually",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF101828)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ParkSyncTextField(
                        value = entryCode,
                        onValueChange = {
                            entryCode = it
                            staffViewModel?.updateEntryCodeInput(it)
                        },
                        label = "Driver Entry Code",
                        placeholder = "e.g. PS-8392"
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

                    Spacer(modifier = Modifier.height(14.dp))

                    PrimaryButton(
                        text = if (uiState?.isLoading == true) "Verifying..." else "Check In Code",
                        enabled = entryCode.isNotBlank() && uiState?.isLoading != true,
                        onClick = {
                            val codeToVerify = entryCode.trim()
                            if (staffViewModel != null) {
                                staffViewModel.verifyCode(codeToVerify) { _ ->
                                    onCheckInCode(codeToVerify)
                                    entryCode = ""
                                }
                            } else {
                                onCheckInCode(codeToVerify)
                                entryCode = ""
                            }
                        }
                    )
                }
            }

            // STAFF OPERATIONS SECTION
            Text(
                text = "Staff Operations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            StaffActionCard(
                icon = Icons.Default.DirectionsCar,
                title = "Walk-in Car",
                subtitle = "Register non-reserved driver on arrival",
                onClick = onWalkInCar
            )

            StaffActionCard(
                icon = Icons.AutoMirrored.Filled.EventNote,
                title = "Today's Bookings",
                subtitle = "View parked vehicles & confirm check-out",
                onClick = onTodaysBookings
            )
        }
    }
}

@Composable
private fun StaffActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3F2FD)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF0B57D0),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF475467)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFF98A2B3),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
