package com.example.parksync.repository

import com.example.parksync.model.Lot
import com.example.parksync.model.Organization
import com.example.parksync.model.Payment
import com.example.parksync.model.SampleData
import com.example.parksync.model.User
import com.example.parksync.model.UserRole
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface SuperAdminRepository {
    fun getAllOrganizations(): Flow<List<Organization>>
    suspend fun addOrganization(name: String, adminEmail: String): Result<Organization>
    suspend fun updateOrganization(org: Organization): Result<Boolean>
    suspend fun suspendOrganization(orgId: String): Result<Boolean>
    fun getAllUsers(): Flow<List<User>>
    fun getAllLots(): Flow<List<Lot>>
    fun getAllPayments(): Flow<List<Payment>>
}

class SuperAdminRepositoryImpl : SuperAdminRepository {

    companion object {
        val localOrgs = MutableStateFlow<List<Organization>>(SampleData.sampleOrgs)
        val localUsers = MutableStateFlow<List<User>>(SampleData.sampleUsers)
        val localLots = MutableStateFlow<List<Lot>>(SampleData.sampleLots)
        val localPayments = MutableStateFlow<List<Payment>>(SampleData.samplePayments)
    }

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun getAllOrganizations(): Flow<List<Organization>> {
        syncOrganizationsFromFirestore()
        return localOrgs.asStateFlow()
    }

    override fun getAllUsers(): Flow<List<User>> {
        syncUsersFromFirestore()
        return localUsers.asStateFlow()
    }

    override fun getAllLots(): Flow<List<Lot>> {
        syncLotsFromFirestore()
        return localLots.asStateFlow()
    }

    override fun getAllPayments(): Flow<List<Payment>> {
        syncPaymentsFromFirestore()
        return localPayments.asStateFlow()
    }

    override suspend fun addOrganization(name: String, adminEmail: String): Result<Organization> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanEmail = adminEmail.trim()
        if (cleanName.isBlank() || cleanEmail.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Organization name and admin email cannot be blank"))
        }

        val orgId = "org_${System.currentTimeMillis()}"
        val newOrg = Organization(
            id = orgId,
            name = cleanName,
            adminEmail = cleanEmail,
            status = "Active"
        )

        localOrgs.value = localOrgs.value + newOrg

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val orgMap = hashMapOf(
                    "id" to newOrg.id,
                    "name" to newOrg.name,
                    "adminEmail" to newOrg.adminEmail,
                    "status" to newOrg.status
                )
                db.collection("organizations").document(newOrg.id).set(orgMap).awaitTask()
            } catch (_: Exception) {
                // Fallback to local state
            }
        }

        Result.success(newOrg)
    }

    override suspend fun updateOrganization(org: Organization): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanName = org.name.trim()
        val cleanEmail = org.adminEmail.trim()
        if (cleanName.isBlank() || cleanEmail.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Organization name and admin email cannot be blank"))
        }

        val updatedOrg = org.copy(name = cleanName, adminEmail = cleanEmail)
        localOrgs.value = localOrgs.value.map { if (it.id == org.id) updatedOrg else it }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val updates = hashMapOf<String, Any>(
                    "name" to updatedOrg.name,
                    "adminEmail" to updatedOrg.adminEmail
                )
                db.collection("organizations").document(org.id).update(updates).awaitTask()
            } catch (_: Exception) {
                // Fallback to local state
            }
        }

        Result.success(true)
    }

    override suspend fun suspendOrganization(orgId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentOrgs = localOrgs.value
        val targetOrg = currentOrgs.find { it.id == orgId }
            ?: return@withContext Result.failure(IllegalArgumentException("Organization with ID '$orgId' not found"))

        val updatedOrg = targetOrg.copy(status = if (targetOrg.status.equals("Suspended", ignoreCase = true)) "Active" else "Suspended")
        localOrgs.value = currentOrgs.map { if (it.id == orgId) updatedOrg else it }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("organizations").document(orgId)
                    .update("status", updatedOrg.status).awaitTask()
            } catch (_: Exception) {
                // Fallback to local state
            }
        }

        Result.success(true)
    }

    private fun syncOrganizationsFromFirestore() {
        if (!isFirebaseAvailable()) return
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("organizations").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val orgs = snapshot.documents.mapNotNull { doc ->
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val adminEmail = doc.getString("adminEmail") ?: ""
                            val status = doc.getString("status") ?: "Active"
                            Organization(
                                id = doc.id,
                                name = name,
                                adminEmail = adminEmail,
                                status = status
                            )
                        }
                        if (orgs.isNotEmpty()) {
                            localOrgs.value = orgs
                        }
                    }
                }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    private fun syncUsersFromFirestore() {
        if (!isFirebaseAvailable()) return
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val users = snapshot.documents.mapNotNull { doc ->
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val email = doc.getString("email") ?: ""
                            val roleStr = doc.getString("role") ?: "DRIVER"
                            val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.DRIVER }
                            val orgId = doc.getString("orgId")
                            val lotId = doc.getString("lotId")
                            User(
                                id = doc.id,
                                email = email,
                                name = name,
                                role = role,
                                orgId = orgId,
                                lotId = lotId
                            )
                        }
                        if (users.isNotEmpty()) {
                            localUsers.value = users
                        }
                    }
                }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    private fun syncLotsFromFirestore() {
        if (!isFirebaseAvailable()) return
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("lots").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val lots = snapshot.documents.mapNotNull { doc ->
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val orgId = doc.getString("orgId") ?: ""
                            val address = doc.getString("address") ?: ""
                            val totalSpots = (doc.getLong("totalSpots") ?: 0L).toInt()
                            val freeSpots = (doc.getLong("freeSpots") ?: 0L).toInt()
                            val price = doc.getDouble("pricePerHour") ?: 0.0
                            val lat = doc.getDouble("latitude") ?: 0.0
                            val lng = doc.getDouble("longitude") ?: 0.0
                            Lot(
                                id = doc.id,
                                orgId = orgId,
                                name = name,
                                address = address,
                                totalSpots = totalSpots,
                                freeSpots = freeSpots,
                                pricePerHour = price,
                                latitude = lat,
                                longitude = lng
                            )
                        }
                        if (lots.isNotEmpty()) {
                            localLots.value = lots
                        }
                    }
                }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    private fun syncPaymentsFromFirestore() {
        if (!isFirebaseAvailable()) return
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("payments").get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val payments = snapshot.documents.mapNotNull { doc ->
                            val bookingId = doc.getString("bookingId") ?: ""
                            val orgId = doc.getString("orgId") ?: ""
                            val amount = doc.getDouble("amount") ?: 0.0
                            val status = doc.getString("status") ?: ""
                            val date = doc.getString("date") ?: ""
                            Payment(
                                id = doc.id,
                                bookingId = bookingId,
                                orgId = orgId,
                                amount = amount,
                                status = status,
                                date = date
                            )
                        }
                        if (payments.isNotEmpty()) {
                            localPayments.value = payments
                        }
                    }
                }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
    }
}
