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
import com.example.parksync.model.Lot
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.ListRow

@Composable
fun AllLotsScreen(
    lots: List<Lot> = emptyList(),
    onSelectLot: ((Lot) -> Unit)? = null,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "All Parking Lots",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(lots) { lot ->
                ListRow(
                    title = lot.name,
                    subtitle = "${lot.address} • ${lot.freeSpots}/${lot.totalSpots} free",
                    rightDetail = "$${String.format("%.2f", lot.pricePerHour)}/hr",
                    badgeText = "Org: ${lot.orgId}",
                    onClick = { onSelectLot?.invoke(lot) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
