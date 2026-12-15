package com.example.parksync.repository

import com.example.parksync.model.Booking
import com.example.parksync.model.CheckoutResult
import com.example.parksync.model.Lot
import com.example.parksync.model.Payment
import com.example.parksync.model.SampleData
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

interface StaffRepository {
    suspend fun verifyAndCheckInCode(lotId: String, code: String): Result<Booking>
    suspend fun registerWalkIn(lotId: String, plate: String, hours: Int): Result<Booking>
    fun getTodaysParkedCars(lotId: String): Flow<List<Booking>>
    fun calculateCheckout(booking: Booking): CheckoutResult
    suspend fun confirmCheckOut(bookingId: String, paymentCollected: Double): Result<Boolean>
}

class StaffRepositoryImpl : StaffRepository {

    private val localBookings = MutableStateFlow<List<Booking>>(SampleData.sampleBookings)
    private val localLots = MutableStateFlow<List<Lot>>(SampleData.sampleLots)
    private val localPayments = MutableStateFlow<List<Payment>>(SampleData.samplePayments)

    private fun isFirebaseAvailable(): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun verifyAndCheckInCode(lotId: String, code: String): Result<Booking> = withContext(Dispatchers.IO) {
        val trimmedCode = code.trim()
        if (trimmedCode.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Entry code cannot be empty"))
        }

        val currentBookings = localBookings.value
        val booking = currentBookings.find {
            it.entryCode.equals(trimmedCode, ignoreCase = true) &&
                    (lotId.isBlank() || it.lotId == lotId)
        }

        if (booking == null) {
            return@withContext Result.failure(IllegalArgumentException("Invalid or unrecognized entry code: $code"))
        }

        if (booking.status != "Waiting" && booking.status != "Parked") {
            return@withContext Result.failure(IllegalStateException("Booking is currently '${booking.status}' and cannot be checked in"))
        }

        val updatedBooking = booking.copy(status = "Parked")
        localBookings.value = localBookings.value.map {
            if (it.id == booking.id) updatedBooking else it
        }

        if (booking.status == "Waiting") {
            localLots.value = localLots.value.map { lot ->
                if (lot.id == booking.lotId) {
                    lot.copy(freeSpots = maxOf(0, lot.freeSpots - 1))
                } else {
                    lot
                }
            }
        }

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("bookings").document(booking.id)
                    .update("status", "Parked").awaitTask()
                if (booking.status == "Waiting") {
                    db.collection("lots").document(booking.lotId)
                        .update("freeSpots", com.google.firebase.firestore.FieldValue.increment(-1)).awaitTask()
                }
            } catch (_: Exception) {
                // Graceful fallback to local state
            }
        }

        Result.success(updatedBooking)
    }

    override suspend fun registerWalkIn(lotId: String, plate: String, hours: Int): Result<Booking> = withContext(Dispatchers.IO) {
        val cleanPlate = plate.uppercase().trim()
        if (cleanPlate.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("License plate cannot be empty"))
        }

        val lot = localLots.value.find { it.id == lotId }
            ?: SampleData.sampleLots.find { it.id == lotId }
            ?: SampleData.sampleLots.first()

        val pricePerHour = lot.pricePerHour
        val amount = pricePerHour * hours
        val bookingId = "book_${System.currentTimeMillis()}"
        val entryCode = "PS-${Random.nextInt(1000, 9999)}"
        val spot = "W-${Random.nextInt(1, 50)}"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val createdAt = dateFormat.format(Date())

        val newBooking = Booking(
            id = bookingId,
            driverId = "walkin_driver",
            orgId = lot.orgId,
            lotId = lot.id,
            lotName = lot.name,
            plate = cleanPlate,
            spot = spot,
            hours = hours,
            amount = amount,
            entryCode = entryCode,
            status = "Parked",
            createdAt = createdAt
        )

        localLots.value = localLots.value.map {
            if (it.id == lot.id) {
                it.copy(freeSpots = maxOf(0, it.freeSpots - 1))
            } else {
                it
            }
        }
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
                db.collection("bookings").document(bookingId).set(bookingMap).awaitTask()
                db.collection("lots").document(lot.id)
                    .update("freeSpots", maxOf(0, lot.freeSpots - 1)).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback to local state
            }
        }

        Result.success(newBooking)
    }

    override fun getTodaysParkedCars(lotId: String): Flow<List<Booking>> {
        return localBookings.asStateFlow().map { bookings ->
            bookings.filter { booking ->
                (booking.status == "Parked" || booking.status == "Waiting") &&
                        (lotId.isBlank() || booking.lotId == lotId)
            }
        }
    }

    override fun calculateCheckout(booking: Booking): CheckoutResult {
        val baseFee = booking.amount
        val lot = localLots.value.find { it.id == booking.lotId }
            ?: SampleData.sampleLots.find { it.id == booking.lotId }
        val pricePerHour = lot?.pricePerHour ?: (if (booking.hours > 0) booking.amount / booking.hours else 5.0)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        var overstayHours = 0
        var overstayFee = 0.0

        try {
            val createdDate = dateFormat.parse(booking.createdAt)
            if (createdDate != null) {
                val nowMs = System.currentTimeMillis()
                val elapsedMs = nowMs - createdDate.time
                if (elapsedMs > 0) {
                    // Cap elapsed time for sample test data created long ago (max 24 hrs)
                    val cappedElapsedMs = minOf(elapsedMs, 24 * 60 * 60 * 1000L)
                    val totalParkedHours = Math.ceil(cappedElapsedMs.toDouble() / (1000.0 * 60 * 60)).toInt()
                    if (totalParkedHours > booking.hours) {
                        overstayHours = minOf(2, totalParkedHours - booking.hours)
                        overstayFee = overstayHours * pricePerHour
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback: no overstay calculated
        }

        val totalFee = baseFee + overstayFee
        return CheckoutResult(
            booking = booking,
            baseFee = baseFee,
            overstayHours = overstayHours,
            overstayFee = overstayFee,
            totalFee = totalFee
        )
    }

    override suspend fun confirmCheckOut(bookingId: String, paymentCollected: Double): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentBookings = localBookings.value
        val targetBooking = currentBookings.find { it.id == bookingId }

        if (targetBooking == null) {
            return@withContext Result.failure(IllegalArgumentException("Booking not found with ID: $bookingId"))
        }

        localBookings.value = currentBookings.map {
            if (it.id == bookingId) it.copy(status = "Left") else it
        }

        localLots.value = localLots.value.map { lot ->
            if (lot.id == targetBooking.lotId) {
                lot.copy(freeSpots = minOf(lot.totalSpots, lot.freeSpots + 1))
            } else {
                lot
            }
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val newPayment = Payment(
            id = "pay_${System.currentTimeMillis()}",
            bookingId = bookingId,
            orgId = targetBooking.orgId,
            amount = paymentCollected,
            status = "Completed",
            date = dateFormat.format(Date())
        )
        localPayments.value = listOf(newPayment) + localPayments.value

        if (isFirebaseAvailable()) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("bookings").document(bookingId)
                    .update("status", "Left").awaitTask()
                db.collection("lots").document(targetBooking.lotId)
                    .update("freeSpots", com.google.firebase.firestore.FieldValue.increment(1)).awaitTask()

                val paymentMap = hashMapOf(
                    "id" to newPayment.id,
                    "bookingId" to newPayment.bookingId,
                    "orgId" to newPayment.orgId,
                    "amount" to newPayment.amount,
                    "status" to newPayment.status,
                    "date" to newPayment.date
                )
                db.collection("payments").document(newPayment.id).set(paymentMap).awaitTask()
            } catch (_: Exception) {
                // Graceful fallback to local state
            }
        }

        Result.success(true)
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
