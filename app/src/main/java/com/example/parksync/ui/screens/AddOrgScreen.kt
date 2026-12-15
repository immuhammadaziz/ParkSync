package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ParkSyncTextField
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun AddOrgScreen(
    onOrgCreated: (name: String, email: String) -> Unit,
    onBack: () -> Unit
) {
    var orgName by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "",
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
                text = "Add Organization",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF101828)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Register a new organization and assign an admin email.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF475467)
            )

            Spacer(modifier = Modifier.height(32.dp))

            ParkSyncTextField(
                value = orgName,
                onValueChange = { orgName = it },
                label = "Organization Name",
                placeholder = "e.g. Bay Area Garage Ltd"
            )

            Spacer(modifier = Modifier.height(16.dp))

            ParkSyncTextField(
                value = adminEmail,
                onValueChange = { adminEmail = it },
                label = "Admin Email",
                placeholder = "admin@org.com"
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Create Organization",
                enabled = orgName.isNotBlank() && adminEmail.isNotBlank(),
                onClick = { onOrgCreated(orgName.trim(), adminEmail.trim()) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
