package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.parksync.model.SampleData
import com.example.parksync.model.User
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ListRow
import com.example.parksync.ui.components.PrimaryButton

@Composable
fun OrgStaffScreen(
    staffMembers: List<User> = SampleData.sampleStaff,
    onSelectStaff: (User) -> Unit,
    onAddStaff: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Staff Management",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = "+ Add Staff",
                onClick = onAddStaff
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(staffMembers) { staff ->
                    ListRow(
                        title = staff.name,
                        subtitle = "${staff.email} • Assigned Lot: ${staff.lotId ?: "Unassigned"}",
                        badgeText = "Edit Staff",
                        onClick = { onSelectStaff(staff) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
