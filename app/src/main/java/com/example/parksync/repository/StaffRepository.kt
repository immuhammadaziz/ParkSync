package com.example.parksync.repository

import com.example.parksync.model.Booking
import com.example.parksync.model.CheckoutResult
import com.example.parksync.model.Lot
import com.example.parksync.model.Payment
import com.example.parksync.model.SampleData
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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

interface StaffRepository {
    suspend fun verifyAndCheckInCode(lotId: String, code: String): Result<Booking>
    suspend fun scanQrToken(lotId: String, qrToken: String): Result<Booking>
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

    override suspend fun scanQrToken(lotId: String, qrToken: String): Result<Booking> = withContext(Dispatchers.IO) {
        val cleanToken = qrToken.trim()
        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("QR Token cannot be empty"))
        }

        if (isFirebaseAvailable()) {
            try {
                val functions = FirebaseFunctions.getInstance()
                val data = hashMapOf(
                    "qrToken" to cleanToken,
                    "entryCode" to cleanToken,
                    "lotId" to lotId
                )
                val result = withTimeoutOrNull(3000L) {
                    functions.getHttpsCallable("verifyQrToken").call(data).awaitTask()
                }
                val resultMap = result?.data as? Map<*, *>
                val action = resultMap?.get("action") as? String
                val bookingMap = resultMap?.get("booking") as? Map<*, *>
                if (action != null && bookingMap != null) {
                    val bookingId = bookingMap["id"] as? String ?: "book_scanned"
                    val booking = localBookings.value.find { it.id == bookingId }
                        ?: Booking(
                            id = bookingId,
                            driverId = bookingMap["driverId"] as? String ?: "driver",
                            orgId = bookingMap["orgId"] as? String ?: "org_1",
                            lotId = bookingMap["lotId"] as? String ?: lotId,
                            lotName = bookingMap["lotName"] as? String ?: "Parking Lot",
                            plate = bookingMap["plate"] as? String ?: "7ABC123",
                            spot = bookingMap["spot"] as? String ?: "A-12",
                            hours = (bookingMap["hours"] as? Number)?.toInt() ?: 2,
                            amount = (bookingMap["amount"] as? Number)?.toDouble() ?: 9.0,
                            entryCode = bookingMap["entryCode"] as? String ?: cleanToken,
                            status = (bookingMap["status"] as? String) ?: "Parked",
                            createdAt = bookingMap["createdAt"] as? String ?: "Just now"
                        )
                    return@withContext Result.success(booking)
                }
            } catch (e: Exception) {
                if (e.message?.contains("another parking lot", ignoreCase = true) == true) {
                    return@withContext Result.failure(IllegalArgumentException("This code is for another parking lot."))
                }
            }
        }

        // Local Fallback Verification
        val currentBookings = localBookings.value
        val booking = currentBookings.find {
            (it.entryCode.equals(cleanToken, ignoreCase = true) || it.qrToken.equals(cleanToken, ignoreCase = true))
        }

        if (booking == null) {
            return@withContext Result.failure(IllegalArgumentException("Unrecognized QR code or entry token."))
        }

        if (lotId.isNotBlank() && booking.lotId != lotId) {
            return@withContext Result.failure(IllegalArgumentException("This code is for another parking lot."))
        }

        val updatedBooking = if (booking.status == "Waiting") booking.copy(status = "Parked") else booking
        localBookings.value = currentBookings.map { if (it.id == booking.id) updatedBooking else it }
        Result.success(updatedBooking)
    }

    override suspend fun verifyAndCheckInCode(lotId: String, code: String): Result<Booking> = withContext(Dispatchers.IO) {
        scanQrToken(lotId, code)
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
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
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
                db.collection("bookings").document(bookingId).set(bookingMap)
                db.collection("lots").document(lot.id)
                    .update("freeSpots", maxOf(0, lot.freeSpots - 1))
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

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        var overstayHours = 0
        var overstayFee = 0.0

        try {
            val createdDate = dateFormat.parse(booking.createdAt)
            if (createdDate != null) {
                val nowMs = System.currentTimeMillis()
                val elapsedMs = nowMs - createdDate.time
                if (elapsedMs > 0) {
                    val cappedElapsedMs = minOf(elapsedMs, 24 * 60 * 60 * 1000L)
                    val totalParkedHours = Math.ceil(cappedElapsedMs.toDouble() / (1000.0 * 60 * 60)).toInt()
                    if (totalParkedHours > booking.hours) {
                        overstayHours = minOf(2, totalParkedHours - booking.hours)
                        overstayFee = overstayHours * pricePerHour
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback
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

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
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
                    .update("status", "Left")
                db.collection("lots").document(targetBooking.lotId)
                    .update("freeSpots", com.google.firebase.firestore.FieldValue.increment(1))

                val paymentMap = hashMapOf(
                    "id" to newPayment.id,
                    "bookingId" to newPayment.bookingId,
                    "orgId" to newPayment.orgId,
                    "amount" to newPayment.amount,
                    "status" to newPayment.status,
                    "date" to newPayment.date
                )
                db.collection("payments").document(newPayment.id).set(paymentMap)
            } catch (_: Exception) {
                // Graceful fallback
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
