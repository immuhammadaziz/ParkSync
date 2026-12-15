package com.example.parksync.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: UserRole,
    val orgId: String? = null,
    val lotId: String? = null
)
