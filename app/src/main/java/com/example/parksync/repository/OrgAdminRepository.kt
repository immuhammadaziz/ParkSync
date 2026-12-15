package com.example.parksync.repository

import com.example.parksync.model.Booking
import com.example.parksync.model.IncomeSummary
import com.example.parksync.model.Lot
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface OrgAdminRepository {
    fun getOrgLots(orgId: String): Flow<List<Lot>>
    suspend fun addLot(
        orgId: String,
        name: String,
        address: String,
        totalSpots: Int,
        pricePerHour: Double,
        lat: Double,
        lng: Double
    ): Result<Lot>
    suspend fun updateLot(lot: Lot): Result<Boolean>
    fun getOrgStaff(orgId: String): Flow<List<User>>
    suspend fun addStaff(orgId: String, name: String, email: String, lotId: String): Result<User>
    suspend fun updateStaff(staff: User): Result<Boolean>
    suspend fun removeStaff(staffId: String): Result<Boolean>
    fun getOrgBookings(orgId: String): Flow<List<Booking>>
    fun getOrgIncome(orgId: String): Flow<IncomeSummary>
}

class OrgAdminRepositoryImpl : OrgAdminRepository {

    private val localLots = MutableStateFlow<List<Lot>>(SampleData.sampleLots)
    private val localUsers = MutableStateFlow<List<User>>(SampleData.sampleUsers)
    private val localBookings = MutableStateFlow<List<Booking>>(SampleData.sampleBookings)
    private val localPayments = MutableStateFlow<List<Payment>>(SampleData.samplePayments)

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun getOrgLots(orgId: String): Flow<List<Lot>> {
        return localLots.asStateFlow().map { lots ->
            lots.filter { orgId.isBlank() || it.orgId == orgId }
        }
    }

    override suspend fun addLot(
        orgId: String,
        name: String,
        address: String,
        totalSpots: Int,
        pricePerHour: Double,
        lat: Double,
        lng: Double
    ): Result<Lot> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanAddress = address.trim()
        if (cleanName.isBlank() || cleanAddress.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Name and address cannot be empty"))
        }

        val cleanOrgId = orgId.ifBlank { "org_1" }
        val lotId = "lot_${System.currentTimeMillis()}"
        val newLot = Lot(
            id = lotId,
            orgId = cleanOrgId,
            name = cleanName,
            address = cleanAddress,
            totalSpots = totalSpots,
            freeSpots = totalSpots,
            pricePerHour = pricePerHour,
            latitude = lat,
            longitude = lng
        )

        localLots.value = localLots.value + newLot

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val lotMap = hashMapOf(
                    "id" to newLot.id,
                    "orgId" to newLot.orgId,
                    "name" to newLot.name,
                    "address" to newLot.address,
                    "totalSpots" to newLot.totalSpots,
                    "freeSpots" to newLot.freeSpots,
                    "pricePerHour" to newLot.pricePerHour,
                    "latitude" to newLot.latitude,
                    "longitude" to newLot.longitude
                )
                db.collection("lots").document(newLot.id).set(lotMap).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        Result.success(newLot)
    }

    override suspend fun updateLot(lot: Lot): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentLots = localLots.value
        val exists = currentLots.any { it.id == lot.id }
        if (!exists) {
            return@withContext Result.failure(IllegalArgumentException("Lot not found with ID: ${lot.id}"))
        }

        localLots.value = currentLots.map { if (it.id == lot.id) lot else it }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val lotMap = hashMapOf(
                    "id" to lot.id,
                    "orgId" to lot.orgId,
                    "name" to lot.name,
                    "address" to lot.address,
                    "totalSpots" to lot.totalSpots,
                    "freeSpots" to lot.freeSpots,
                    "pricePerHour" to lot.pricePerHour,
                    "latitude" to lot.latitude,
                    "longitude" to lot.longitude
                )
                db.collection("lots").document(lot.id).set(lotMap).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        Result.success(true)
    }

    override fun getOrgStaff(orgId: String): Flow<List<User>> {
        return localUsers.asStateFlow().map { users ->
            users.filter { it.role == UserRole.STAFF && (orgId.isBlank() || it.orgId == orgId) }
        }
    }

    override suspend fun addStaff(
        orgId: String,
        name: String,
        email: String,
        lotId: String
    ): Result<User> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank() || cleanEmail.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Name and email cannot be empty"))
        }

        val cleanOrgId = orgId.ifBlank { "org_1" }
        val staffId = "user_staff_${System.currentTimeMillis()}"
        val newStaff = User(
            id = staffId,
            email = cleanEmail,
            name = cleanName,
            role = UserRole.STAFF,
            orgId = cleanOrgId,
            lotId = lotId.ifBlank { null }
        )

        localUsers.value = localUsers.value + newStaff

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val staffMap = hashMapOf(
                    "id" to newStaff.id,
                    "email" to newStaff.email,
                    "name" to newStaff.name,
                    "role" to newStaff.role.name,
                    "orgId" to newStaff.orgId,
                    "lotId" to newStaff.lotId
                )
                db.collection("users").document(newStaff.id).set(staffMap).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        Result.success(newStaff)
    }

    override suspend fun updateStaff(staff: User): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentUsers = localUsers.value
        val exists = currentUsers.any { it.id == staff.id }
        if (!exists) {
            return@withContext Result.failure(IllegalArgumentException("Staff member not found with ID: ${staff.id}"))
        }

        localUsers.value = currentUsers.map { if (it.id == staff.id) staff else it }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val staffMap = hashMapOf(
                    "id" to staff.id,
                    "email" to staff.email,
                    "name" to staff.name,
                    "role" to staff.role.name,
                    "orgId" to staff.orgId,
                    "lotId" to staff.lotId
                )
                db.collection("users").document(staff.id).set(staffMap).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        Result.success(true)
    }

    override suspend fun removeStaff(staffId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentUsers = localUsers.value
        val target = currentUsers.find { it.id == staffId }
        if (target == null) {
            return@withContext Result.failure(IllegalArgumentException("Staff member not found with ID: $staffId"))
        }

        localUsers.value = currentUsers.filter { it.id != staffId }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("users").document(staffId).delete().awaitTask()
            } catch (_: Exception) {
                // Graceful fallback
            }
        }

        Result.success(true)
    }

    override fun getOrgBookings(orgId: String): Flow<List<Booking>> {
        return localBookings.asStateFlow().map { bookings ->
            bookings.filter { orgId.isBlank() || it.orgId == orgId }
        }
    }

    override fun getOrgIncome(orgId: String): Flow<IncomeSummary> {
        return localPayments.asStateFlow().map { payments ->
            val orgPayments = payments.filter { (orgId.isBlank() || it.orgId == orgId) && it.status == "Completed" }
            val todaysRevenue = orgPayments.sumOf { it.amount }
            val weeklyTotal = todaysRevenue * 6.5
            val monthlyTotal = todaysRevenue * 26.0

            IncomeSummary(
                todaysRevenue = todaysRevenue,
                weeklyTotal = weeklyTotal,
                monthlyTotal = monthlyTotal,
                recentPayments = orgPayments
            )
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
