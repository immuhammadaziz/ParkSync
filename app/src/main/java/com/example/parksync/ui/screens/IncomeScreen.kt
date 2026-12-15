package com.example.parksync.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parksync.model.IncomeSummary
import com.example.parksync.model.SampleData
import com.example.parksync.ui.components.BackHeader
import com.example.parksync.ui.components.FactRow
import com.example.parksync.ui.components.ListRow

@Composable
fun IncomeScreen(
    incomeSummary: IncomeSummary? = null,
    onBack: () -> Unit
) {
    val completedPayments = incomeSummary?.recentPayments
        ?: SampleData.samplePayments.filter { it.status == "Completed" }

    val todayTotal = incomeSummary?.todaysRevenue
        ?: completedPayments.sumOf { it.amount }

    val weeklyTotal = incomeSummary?.weeklyTotal
        ?: (todayTotal * 6.5)

    val monthlyTotal = incomeSummary?.monthlyTotal
        ?: (todayTotal * 26.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackHeader(
            title = "Revenue Analytics",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E7EC))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Revenue Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF101828)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FactRow(label = "Today's Revenue", value = "$${String.format("%.2f", todayTotal)}")
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Weekly Total (Est.)", value = "$${String.format("%.2f", weeklyTotal)}")
                        HorizontalDivider(color = Color(0xFFE4E7EC), modifier = Modifier.padding(vertical = 4.dp))
                        FactRow(label = "Monthly Total (Est.)", value = "$${String.format("%.2f", monthlyTotal)}")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Recent Paid Bookings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101828)
                )
            }

            items(completedPayments) { payment ->
                ListRow(
                    title = "Payment ID: ${payment.id}",
                    subtitle = "Date: ${payment.date}",
                    rightDetail = "$${String.format("%.2f", payment.amount)}",
                    badgeText = "Completed",
                    onClick = {}
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
