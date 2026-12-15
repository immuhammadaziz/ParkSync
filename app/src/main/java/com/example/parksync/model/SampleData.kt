package com.example.parksync.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SampleData {
    private fun getTodayDateStr(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return dateFormat.format(Date())
    }

    val sampleUsers = listOf(
        User(
            id = "user_driver_1",
            email = "john.driver@example.com",
            name = "John Doe",
            role = UserRole.DRIVER
        ),
        User(
            id = "user_driver_2",
            email = "sarah.smith@example.com",
            name = "Sarah Smith",
            role = UserRole.DRIVER
        ),
        User(
            id = "user_staff_1",
            email = "mike.staff@parksync.com",
            name = "Mike Ross",
            role = UserRole.STAFF,
            orgId = "org_1",
            lotId = "lot_1"
        ),
        User(
            id = "user_admin_1",
            email = "admin@cityparking.com",
            name = "Alex Corp Admin",
            role = UserRole.ORG_ADMIN,
            orgId = "org_1"
        ),
        User(
            id = "user_super_1",
            email = "superadmin@parksync.com",
            name = "Super Admin User",
            role = UserRole.SUPER_ADMIN
        )
    )

    val sampleStaff = sampleUsers.filter { it.role == UserRole.STAFF }

    val sampleOrgs = listOf(
        Organization(
            id = "org_1",
            name = "City Central Parking",
            adminEmail = "admin@cityparking.com",
            status = "Active"
        ),
        Organization(
            id = "org_2",
            name = "Metro Transit Garage",
            adminEmail = "admin@metrotransit.org",
            status = "Active"
        ),
        Organization(
            id = "org_3",
            name = "Bay Area Parking Co",
            adminEmail = "contact@bayareaparking.com",
            status = "Suspended"
        )
    )

    val sampleLots = listOf(
        Lot(
            id = "lot_1",
            orgId = "org_1",
            name = "Downtown Central Structure",
            address = "200 m away, 42 free",
            totalSpots = 150,
            freeSpots = 42,
            pricePerHour = 4.50,
            latitude = 37.7749,
            longitude = -122.4194
        ),
        Lot(
            id = "lot_2",
            orgId = "org_1",
            name = "Financial District Garage",
            address = "450 m away, 15 free",
            totalSpots = 200,
            freeSpots = 15,
            pricePerHour = 6.00,
            latitude = 37.7895,
            longitude = -122.4012
        ),
        Lot(
            id = "lot_3",
            orgId = "org_2",
            name = "Metro Station East Lot",
            address = "700 m away, 0 free",
            totalSpots = 80,
            freeSpots = 0,
            pricePerHour = 3.00,
            latitude = 37.7651,
            longitude = -122.4250
        )
    )

    val sampleVehicles = listOf(
        Vehicle(
            id = "veh_1",
            plateNumber = "7ABC123",
            model = "Tesla Model 3"
        ),
        Vehicle(
            id = "veh_2",
            plateNumber = "8XYZ456",
            model = "Toyota Camry"
        ),
        Vehicle(
            id = "veh_3",
            plateNumber = "5LMN789",
            model = "Ford Mustang"
        )
    )

    val sampleBookings = listOf(
        Booking(
            id = "book_1",
            driverId = "user_driver_1",
            orgId = "org_1",
            lotId = "lot_1",
            lotName = "Downtown Central Structure",
            plate = "7ABC123",
            spot = "A-12",
            hours = 2,
            amount = 9.00,
            entryCode = "PS-8392",
            status = "Parked",
            createdAt = getTodayDateStr()
        ),
        Booking(
            id = "book_2",
            driverId = "user_driver_1",
            orgId = "org_1",
            lotId = "lot_2",
            lotName = "Financial District Garage",
            plate = "7ABC123",
            spot = "B-05",
            hours = 3,
            amount = 18.00,
            entryCode = "PS-1104",
            status = "Waiting",
            createdAt = getTodayDateStr()
        ),
        Booking(
            id = "book_3",
            driverId = "user_driver_2",
            orgId = "org_1",
            lotId = "lot_1",
            lotName = "Downtown Central Structure",
            plate = "8XYZ456",
            spot = "A-15",
            hours = 1,
            amount = 4.50,
            entryCode = "PS-9921",
            status = "Left",
            createdAt = getTodayDateStr()
        ),
        Booking(
            id = "book_4",
            driverId = "user_driver_1",
            orgId = "org_2",
            lotId = "lot_3",
            lotName = "Metro Station East Lot",
            plate = "7ABC123",
            spot = "C-01",
            hours = 4,
            amount = 12.00,
            entryCode = "PS-3342",
            status = "Cancelled",
            createdAt = getTodayDateStr()
        ),
        Booking(
            id = "book_5",
            driverId = "user_driver_2",
            orgId = "org_1",
            lotId = "lot_2",
            lotName = "Financial District Garage",
            plate = "8XYZ456",
            spot = "B-22",
            hours = 2,
            amount = 12.00,
            entryCode = "PS-7718",
            status = "Expired",
            createdAt = getTodayDateStr()
        )
    )

    val samplePayments = listOf(
        Payment(
            id = "pay_1",
            bookingId = "book_1",
            orgId = "org_1",
            amount = 9.00,
            status = "Completed",
            date = getTodayDateStr()
        ),
        Payment(
            id = "pay_2",
            bookingId = "book_2",
            orgId = "org_1",
            amount = 18.00,
            status = "Completed",
            date = getTodayDateStr()
        ),
        Payment(
            id = "pay_3",
            bookingId = "book_3",
            orgId = "org_1",
            amount = 4.50,
            status = "Completed",
            date = getTodayDateStr()
        ),
        Payment(
            id = "pay_4",
            bookingId = "book_4",
            orgId = "org_2",
            amount = 12.00,
            status = "Refunded",
            date = getTodayDateStr()
        )
    )
}
