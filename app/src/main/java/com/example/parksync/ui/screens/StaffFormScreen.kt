package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.Lot
import com.example.parksync.model.SampleData
import com.example.parksync.model.User
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun StaffFormScreen(
    staffMember: User? = null,
    availableLots: List<Lot> = SampleData.sampleLots,
    onSave: (name: String, email: String, lotId: String) -> Unit,
    onRemove: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(staffMember?.name ?: "") }
    var email by remember { mutableStateOf(staffMember?.email ?: "") }
    var selectedLotId by remember { mutableStateOf(staffMember?.lotId ?: availableLots.firstOrNull()?.id ?: "lot_1") }

    val isEditing = staffMember != null
    val isValid = name.isNotBlank() && email.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = if (isEditing) "Edit Staff Member" else "Add Staff Member",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Staff Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = name,
                onValueChange = { name = it },
                label = "Full Name",
                placeholder = "e.g. Mike Ross"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                placeholder = "staff@parksync.com"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Assigned Parking Lot",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                availableLots.forEach { lot ->
                    val isSelected = selectedLotId == lot.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLotId = lot.id },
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
                                    text = lot.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF101828)
                                )
                                Text(
                                    text = lot.address,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF475467)
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "Assigned",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B57D0)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Save Staff",
                enabled = isValid,
                onClick = { onSave(name.trim(), email.trim(), selectedLotId) }
            )

            if (isEditing && onRemove != null) {
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryButton(
                    text = "Remove Staff",
                    containerColor = Color(0xFFB3261E),
                    onClick = onRemove
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
