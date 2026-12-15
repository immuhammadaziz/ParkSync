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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.parksync.model.Organization
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun OrgDetailScreen(
    org: Organization,
    onSaveOrg: ((Organization) -> Unit)? = null,
    onSuspendOrg: () -> Unit,
    onBack: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var name by remember(org) { mutableStateOf(org.name) }
    var adminEmail by remember(org) { mutableStateOf(org.adminEmail) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Organization Details",
            onBackClick = onBack,
            endAction = {
                TextButton(onClick = { isEditing = !isEditing }) {
                    Text(
                        text = if (isEditing) "Cancel" else "Edit",
                        color = Color(0xFF0B57D0),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEditing) "Edit Organization" else org.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF101828),
                                modifier = Modifier.weight(1f)
                            )

                            val (bgColor, textColor) = if (org.status.lowercase() == "active") {
                                Color(0xFFE6F4EA) to Color(0xFF146C2E)
                            } else {
                                Color(0xFFFCE8E6) to Color(0xFFB3261E)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = org.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = Color(0xFFE4E7EC))
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isEditing) {
                            ParkSyncTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Organization Name",
                                placeholder = "e.g. City Parking Ltd"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ParkSyncTextField(
                                value = adminEmail,
                                onValueChange = { adminEmail = it },
                                label = "Admin Email",
                                placeholder = "admin@example.com"
                            )
                        } else {
                            FactRow(label = "Organization ID", value = org.id)
                            HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                            FactRow(label = "Admin Email", value = org.adminEmail)
                            HorizontalDivider(color = Color(0xFFF2F4F7), modifier = Modifier.padding(vertical = 4.dp))
                            FactRow(label = "Current Status", value = org.status)
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(top = 32.dp)) {
                if (isEditing) {
                    PrimaryButton(
                        text = "Save Organization",
                        enabled = name.isNotBlank() && adminEmail.isNotBlank(),
                        onClick = {
                            val updated = org.copy(name = name, adminEmail = adminEmail)
                            onSaveOrg?.invoke(updated)
                            isEditing = false
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                val isSuspended = org.status.equals("Suspended", ignoreCase = true)
                PrimaryButton(
                    text = if (isSuspended) "Resume Organization" else "Suspend Organization",
                    containerColor = if (isSuspended) Color(0xFF146C2E) else Color(0xFFB3261E),
                    onClick = onSuspendOrg
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
