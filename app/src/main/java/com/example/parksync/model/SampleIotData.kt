package com.example.parksync.model

object SampleIotData {
    val sampleIotDevices = listOf(
        IotDevice(
            id = "iot_dev_1",
            lotId = "lot_1",
            lotName = "Downtown Central Structure",
            name = "Gate Camera #1 (ANPR)",
            type = "ANPR Camera",
            status = "Online",
            lastPlateScanned = "7ABC123",
            lastScanTime = "08:32 AM",
            activeSensorsCount = 1,
            totalSensorsCount = 1
        ),
        IotDevice(
            id = "iot_dev_2",
            lotId = "lot_1",
            lotName = "Downtown Central Structure",
            name = "Lot A Ground Sensors",
            type = "Ground Sensor Matrix",
            status = "Online",
            lastPlateScanned = null,
            lastScanTime = "08:35 AM",
            activeSensorsCount = 148,
            totalSensorsCount = 150
        ),
        IotDevice(
            id = "iot_dev_3",
            lotId = "lot_2",
            lotName = "Financial District Garage",
            name = "Gate Camera #2 (ANPR)",
            type = "ANPR Camera",
            status = "Online",
            lastPlateScanned = "9XYZ888",
            lastScanTime = "08:28 AM",
            activeSensorsCount = 1,
            totalSensorsCount = 1
        ),
        IotDevice(
            id = "iot_dev_4",
            lotId = "lot_2",
            lotName = "Financial District Garage",
            name = "Lot B Ground Sensors",
            type = "Ground Sensor Matrix",
            status = "Warning",
            lastPlateScanned = null,
            lastScanTime = "08:30 AM",
            activeSensorsCount = 195,
            totalSensorsCount = 200
        ),
        IotDevice(
            id = "iot_dev_5",
            lotId = "lot_3",
            lotName = "Metro Station East Lot",
            name = "East Entrance ANPR",
            type = "ANPR Camera",
            status = "Online",
            lastPlateScanned = "5K9L221",
            lastScanTime = "08:15 AM",
            activeSensorsCount = 1,
            totalSensorsCount = 1
        )
    )

    val sampleSlotStatuses = listOf(
        SlotStatus("slot_a01", "lot_1", "A-01", isOccupied = true, occupiedPlate = "7ABC123", lastUpdated = "08:32 AM"),
        SlotStatus("slot_a02", "lot_1", "A-02", isOccupied = false, occupiedPlate = null, lastUpdated = "08:30 AM"),
        SlotStatus("slot_a03", "lot_1", "A-03", isOccupied = true, occupiedPlate = "3XYZ999", lastUpdated = "08:20 AM"),
        SlotStatus("slot_a04", "lot_1", "A-04", isOccupied = false, occupiedPlate = null, lastUpdated = "08:31 AM"),
        SlotStatus("slot_a05", "lot_1", "A-05", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a06", "lot_1", "A-06", isOccupied = true, occupiedPlate = "4MNO555", lastUpdated = "08:10 AM"),
        SlotStatus("slot_a07", "lot_1", "A-07", isOccupied = false, occupiedPlate = null, lastUpdated = "08:34 AM"),
        SlotStatus("slot_a08", "lot_1", "A-08", isOccupied = false, occupiedPlate = null, lastUpdated = "08:33 AM"),
        SlotStatus("slot_a09", "lot_1", "A-09", isOccupied = true, occupiedPlate = "8PQR111", lastUpdated = "08:05 AM"),
        SlotStatus("slot_a10", "lot_1", "A-10", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a11", "lot_1", "A-11", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a12", "lot_1", "A-12", isOccupied = true, occupiedPlate = "2EFG777", lastUpdated = "08:14 AM"),
        SlotStatus("slot_a13", "lot_1", "A-13", isOccupied = false, occupiedPlate = null, lastUpdated = "08:30 AM"),
        SlotStatus("slot_a14", "lot_1", "A-14", isOccupied = false, occupiedPlate = null, lastUpdated = "08:32 AM"),
        SlotStatus("slot_a15", "lot_1", "A-15", isOccupied = true, occupiedPlate = "6STU444", lastUpdated = "08:25 AM"),
        SlotStatus("slot_a16", "lot_1", "A-16", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a17", "lot_1", "A-17", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a18", "lot_1", "A-18", isOccupied = true, occupiedPlate = "1VWX888", lastUpdated = "08:19 AM"),
        SlotStatus("slot_a19", "lot_1", "A-19", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM"),
        SlotStatus("slot_a20", "lot_1", "A-20", isOccupied = false, occupiedPlate = null, lastUpdated = "08:35 AM")
    )

    val sampleCameraScanEvents = listOf(
        CameraScanEvent("scan_1", "lot_1", "Gate Camera #1", "7ABC123", 0.998, "08:32 AM"),
        CameraScanEvent("scan_2", "lot_1", "Gate Camera #1", "9XYZ888", 0.985, "08:28 AM"),
        CameraScanEvent("scan_3", "lot_1", "Gate Camera #1", "4MNO555", 0.994, "08:10 AM"),
        CameraScanEvent("scan_4", "lot_2", "Gate Camera #2", "2EFG777", 0.991, "08:02 AM"),
        CameraScanEvent("scan_5", "lot_2", "Gate Camera #2", "8PQR111", 0.979, "07:55 AM")
    )
}
