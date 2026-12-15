package com.example.parksync.repository

import com.example.parksync.model.Booking
import com.example.parksync.model.Lot
import com.example.parksync.model.Payment
import com.example.parksync.model.SampleData
import com.example.parksync.model.Vehicle
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

interface DriverRepository {
    fun searchLots(query: String): Flow<List<Lot>>
    fun getLotDetails(lotId: String): Flow<Lot?>
    fun getSavedVehicles(driverId: String): Flow<List<Vehicle>>
    fun updateUserLocation(lat: Double, lng: Double)
    suspend fun addVehicle(driverId: String, plate: String, model: String): Boolean
    suspend fun createBooking(driverId: String, lotId: String, plate: String, hours: Int): Booking
    suspend fun createPaymentIntent(bookingId: String, amount: Double): String
    suspend fun verifyPaymentServerSide(paymentIntentId: String, bookingId: String): Boolean
    suspend fun processPayment(bookingId: String, paymentMethod: String): Boolean
    suspend fun cancelBooking(bookingId: String): Boolean
    suspend fun expireBooking(bookingId: String): Boolean
    fun getDriverBookings(driverId: String): Flow<List<Booking>>
}

class DriverRepositoryImpl : DriverRepository {

    private val localLots = MutableStateFlow<List<Lot>>(SampleData.sampleLots)
    private val localVehicles = MutableStateFlow<List<Vehicle>>(SampleData.sampleVehicles)
    private val localBookings = MutableStateFlow<List<Booking>>(SampleData.sampleBookings)

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun searchLots(query: String): Flow<List<Lot>> {
        return localLots.asStateFlow().combine(SuperAdminRepositoryImpl.localOrgs) { lots, orgs ->
            val suspendedOrgIds = orgs.filter { it.status.equals("Suspended", ignoreCase = true) }
                .map { it.id }.toSet()
            val activeLots = lots.filter { it.orgId !in suspendedOrgIds }
            if (query.isBlank()) {
                activeLots
            } else {
                activeLots.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            it.address.contains(query, ignoreCase = true)
                }
            }
        }
    }

    override fun updateUserLocation(lat: Double, lng: Double) {
        val currentLots = localLots.value
        val updatedLots = currentLots.mapIndexed { index, lot ->
            val (dLat, dLng, distStr) = when (index % 3) {
                0 -> Triple(0.002, 0.002, "200 m away")
                1 -> Triple(-0.003, 0.004, "450 m away")
                else -> Triple(0.005, -0.004, "700 m away")
            }
            lot.copy(
                address = "$distStr, ${lot.freeSpots} free",
                latitude = lat + dLat,
                longitude = lng + dLng
            )
        }
        localLots.value = updatedLots
    }

    override fun getLotDetails(lotId: String): Flow<Lot?> {
        return localLots.asStateFlow().combine(SuperAdminRepositoryImpl.localOrgs) { lots, orgs ->
            val suspendedOrgIds = orgs.filter { it.status.equals("Suspended", ignoreCase = true) }
                .map { it.id }.toSet()
            val lot = lots.find { it.id == lotId }
            if (lot != null && lot.orgId !in suspendedOrgIds) lot else null
        }
    }

    override fun getSavedVehicles(driverId: String): Flow<List<Vehicle>> {
        return localVehicles.asStateFlow()
    }

    override suspend fun addVehicle(driverId: String, plate: String, model: String): Boolean = withContext(Dispatchers.IO) {
        val newVehicle = Vehicle(
            id = "veh_${System.currentTimeMillis()}",
            plateNumber = plate.trim(),
            model = model.trim()
        )

        localVehicles.value = localVehicles.value + newVehicle

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val vehicleMap = hashMapOf(
                    "id" to newVehicle.id,
                    "driverId" to driverId,
                    "plateNumber" to newVehicle.plateNumber,
                    "model" to newVehicle.model
                )
                db.collection("users").document(driverId)
                    .collection("vehicles").document(newVehicle.id)
                    .set(vehicleMap)
            } catch (_: Exception) {
                // Graceful fallback to local state
            }
        }
        true
    }

    override suspend fun createBooking(
        driverId: String,
        lotId: String,
        plate: String,
        hours: Int
    ): Booking = withContext(Dispatchers.IO) {
        val currentLots = localLots.value
        val lot = currentLots.find { it.id == lotId }
            ?: Lot(
                id = lotId,
                orgId = "org_1",
                name = "Parking Lot",
                address = "123 Main St",
                totalSpots = 100,
                freeSpots = 10,
                pricePerHour = 5.0
            )

        val amount = lot.pricePerHour * hours
        val bookingId = "book_${System.currentTimeMillis()}"
        val entryCode = "PS-${Random.nextInt(1000, 9999)}"
        val spot = "A-${Random.nextInt(1, 30)}"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val createdAt = dateFormat.format(Date())

        val newBooking = Booking(
            id = bookingId,
            driverId = driverId,
            orgId = lot.orgId,
            lotId = lot.id,
            lotName = lot.name,
            plate = plate,
            spot = spot,
            hours = hours,
            amount = amount,
            entryCode = entryCode,
            status = "Waiting",
            createdAt = createdAt
        )

        val updatedLots = localLots.value.map {
            if (it.id == lotId) {
                it.copy(freeSpots = maxOf(0, it.freeSpots - 1))
            } else {
                it
            }
        }
        localLots.value = updatedLots
        localBookings.value = listOf(newBooking) + localBookings.value

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                val bookingMap = hashMapOf(
                    "id" to newBooking.id,
                    "driverId" to newBooking.driverId,
                    "orgId" to newBooking.orgId,
                    "lotId" to newBooking.lotId,
                    "lotName" to newBooking.lotName,
                    "plate" to newBooking.plate,
                    "spot" to newBooking.spot,
                    "hours" to newBooking.hours,
                    "amount" to newBooking.amount,
                    "entryCode" to newBooking.entryCode,
                    "status" to newBooking.status,
                    "createdAt" to newBooking.createdAt
                )
                db.collection("bookings").document(bookingId).set(bookingMap)
                db.collection("lots").document(lotId)
                    .update("freeSpots", maxOf(0, lot.freeSpots - 1))
            } catch (_: Exception) {
                // Fallback to local state
            }
        }

        newBooking
    }

    override suspend fun createPaymentIntent(bookingId: String, amount: Double): String = withContext(Dispatchers.IO) {
        if (isFirebaseAvailable()) {
            try {
                val result = withTimeoutOrNull(2000L) {
                    val functions = FirebaseFunctions.getInstance()
                    val data = hashMapOf(
                        "bookingId" to bookingId,
                        "amount" to (amount * 100).toLong(),
                        "currency" to "usd"
                    )
                    functions.getHttpsCallable("createPaymentIntent").call(data).awaitTask()
                }
                val resultMap = result?.data as? Map<*, *>
                val secret = resultMap?.get("clientSecret") as? String
                if (secret != null) return@withContext secret
            } catch (_: Exception) {}
        }
        "pi_mock_secret_${System.currentTimeMillis()}"
    }

    override suspend fun verifyPaymentServerSide(paymentIntentId: String, bookingId: String): Boolean = withContext(Dispatchers.IO) {
        if (isFirebaseAvailable()) {
            try {
                val result = withTimeoutOrNull(2000L) {
                    val functions = FirebaseFunctions.getInstance()
                    val data = hashMapOf(
                        "paymentIntentId" to paymentIntentId,
                        "bookingId" to bookingId
                    )
                    functions.getHttpsCallable("verifyPayment").call(data).awaitTask()
                }
                val resultMap = result?.data as? Map<*, *>
                val success = (resultMap?.get("success") as? Boolean) ?: false
                if (success) {
                    processPayment(bookingId, "Stripe Test Card")
                    return@withContext true
                }
            } catch (_: Exception) {}
        }
        processPayment(bookingId, "Stripe Test Card")
    }

    override suspend fun processPayment(bookingId: String, paymentMethod: String): Boolean = withContext(Dispatchers.IO) {
        val currentBookings = localBookings.value
        val targetBooking = currentBookings.find { it.id == bookingId }

        val updatedBookings = currentBookings.map {
            if (it.id == bookingId) {
                it.copy(status = "Parked")
            } else {
                it
            }
        }
        localBookings.value = updatedBookings

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val newPayment = Payment(
            id = "pay_${System.currentTimeMillis()}",
            bookingId = bookingId,
            orgId = targetBooking?.orgId ?: "org_1",
            amount = targetBooking?.amount ?: 0.0,
            status = "Completed",
            date = dateFormat.format(Date()),
            paymentIntentId = "pi_${System.currentTimeMillis()}",
            provider = "Stripe"
        )

        if (isFirebaseAvailable() && targetBooking != null) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("bookings").document(bookingId)
                    .update("status", "Parked")

                val paymentMap = hashMapOf(
                    "id" to newPayment.id,
                    "bookingId" to newPayment.bookingId,
                    "orgId" to newPayment.orgId,
                    "amount" to newPayment.amount,
                    "status" to newPayment.status,
                    "paymentMethod" to paymentMethod,
                    "provider" to "Stripe",
                    "paymentIntentId" to newPayment.paymentIntentId,
                    "date" to newPayment.date
                )
                db.collection("payments").document(newPayment.id).set(paymentMap)
            } catch (_: Exception) {
                // Fallback
            }
        }
        true
    }

    override suspend fun cancelBooking(bookingId: String): Boolean = withContext(Dispatchers.IO) {
        val currentBookings = localBookings.value
        val targetBooking = currentBookings.find { it.id == bookingId }

        val updatedBookings = currentBookings.map {
            if (it.id == bookingId) {
                it.copy(status = "Cancelled")
            } else {
                it
            }
        }
        localBookings.value = updatedBookings

        if (targetBooking != null && (targetBooking.status == "Waiting" || targetBooking.status == "Parked")) {
            val updatedLots = localLots.value.map {
                if (it.id == targetBooking.lotId) {
                    it.copy(freeSpots = minOf(it.totalSpots, it.freeSpots + 1))
                } else {
                    it
                }
            }
            localLots.value = updatedLots
        }

        if (isFirebaseAvailable() && targetBooking != null) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("bookings").document(bookingId)
                    .update("status", "Cancelled")
                db.collection("lots").document(targetBooking.lotId)
                    .update("freeSpots", com.google.firebase.firestore.FieldValue.increment(1))
            } catch (_: Exception) {
                // Fallback
            }
        }
        true
    }

    override suspend fun expireBooking(bookingId: String): Boolean = withContext(Dispatchers.IO) {
        val currentBookings = localBookings.value
        val targetBooking = currentBookings.find { it.id == bookingId }

        val updatedBookings = currentBookings.map {
            if (it.id == bookingId) {
                it.copy(status = "Expired")
            } else {
                it
            }
        }
        localBookings.value = updatedBookings

        if (targetBooking != null && targetBooking.status == "Waiting") {
            val updatedLots = localLots.value.map {
                if (it.id == targetBooking.lotId) {
                    it.copy(freeSpots = minOf(it.totalSpots, it.freeSpots + 1))
                } else {
                    it
                }
            }
            localLots.value = updatedLots
        }

        if (isFirebaseAvailable() && targetBooking != null) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("bookings").document(bookingId)
                    .update("status", "Expired")
                db.collection("lots").document(targetBooking.lotId)
                    .update("freeSpots", com.google.firebase.firestore.FieldValue.increment(1))
            } catch (_: Exception) {
                // Fallback
            }
        }
        true
    }

    override fun getDriverBookings(driverId: String): Flow<List<Booking>> {
        return localBookings.asStateFlow().map { bookings ->
            bookings.filter { it.driverId == driverId || driverId.isBlank() }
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
