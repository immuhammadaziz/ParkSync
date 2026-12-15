package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.SampleData
import com.example.parksync.model.User
import com.example.parksync.ui.components.BackHeader

@Composable
fun ProfileScreen(
    currentUser: User? = null,
    onMyBookings: () -> Unit,
    onMyVehicles: () -> Unit,
    onHelp: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    val activeUser = currentUser ?: SampleData.sampleUsers.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Profile",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // User Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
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
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE3F2FD)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Avatar",
                            tint = Color(0xFF0B57D0),
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = activeUser.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101828)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeUser.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF475467)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val roleBadgeText = when (activeUser.role) {
                            com.example.parksync.model.UserRole.DRIVER -> "Driver"
                            com.example.parksync.model.UserRole.STAFF -> "Staff Member"
                            com.example.parksync.model.UserRole.ORG_ADMIN -> "Organization Admin"
                            com.example.parksync.model.UserRole.SUPER_ADMIN -> "Super Admin"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEFF8FF))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = roleBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0B57D0)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Options Group 1: Driver Specific Only (My Bookings & My Vehicles)
            if (activeUser.role == com.example.parksync.model.UserRole.DRIVER) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
                ) {
                    Column {
                        ProfileOptionRow(
                            icon = Icons.Default.Bookmark,
                            title = "My Bookings",
                            onClick = onMyBookings
                        )
                        HorizontalDivider(color = Color(0xFFF2F4F7))
                        ProfileOptionRow(
                            icon = Icons.Default.DirectionsCar,
                            title = "My Vehicles",
                            onClick = onMyVehicles
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Options Group 2: Settings & Help
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column {
                    ProfileOptionRow(
                        icon = Icons.Default.Language,
                        title = "System Language",
                        rightText = "English",
                        onClick = {}
                    )
                    HorizontalDivider(color = Color(0xFFF2F4F7))
                    ProfileOptionRow(
                        icon = Icons.AutoMirrored.Filled.Help,
                        title = "Help & Support",
                        onClick = onHelp
                    )
                    HorizontalDivider(color = Color(0xFFF2F4F7))
                    ProfileOptionRow(
                        icon = Icons.Default.PrivacyTip,
                        title = "Privacy Policy",
                        onClick = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Options Group 3: Account Actions
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
            ) {
                Column {
                    ProfileOptionRow(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        title = "Sign Out",
                        textColor = Color(0xFF101828),
                        onClick = onSignOut
                    )
                    HorizontalDivider(color = Color(0xFFF2F4F7))
                    ProfileOptionRow(
                        icon = Icons.Default.Delete,
                        title = "Delete Account",
                        textColor = Color(0xFFB3261E),
                        iconTint = Color(0xFFB3261E),
                        onClick = onDeleteAccount
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    rightText: String? = null,
    textColor: Color = Color(0xFF101828),
    iconTint: Color = Color(0xFF0B57D0),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )

        if (rightText != null) {
            Text(
                text = rightText,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF475467),
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = Color(0xFF98A2B3),
            modifier = Modifier.size(14.dp)
        )
    }
}
