package com.example.parksync.model

data class Organization(
    val id: String,
    val name: String,
    val adminEmail: String,
    val status: String = "Active"
)
