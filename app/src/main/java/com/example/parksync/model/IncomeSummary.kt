package com.example.parksync.model

data class IncomeSummary(
    val todaysRevenue: Double = 0.0,
    val weeklyTotal: Double = 0.0,
    val monthlyTotal: Double = 0.0,
    val recentPayments: List<Payment> = emptyList()
)
