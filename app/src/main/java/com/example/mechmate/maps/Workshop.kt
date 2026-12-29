package com.example.mechmate.maps

/** One workshop shown on the map. */
data class Workshop(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val services: List<String>,
    val openingHours: String = "Mon to Sat, 9:00 am to 6:00 pm",
)

/**
 * Made-up workshops around Shah Alam.
 * TODO: load these from the Firestore "workshops" collection once Firebase is connected.
 */
object WorkshopData {
    val workshops = listOf(
        Workshop("ws01", "Apex Auto Workshop", "Seksyen 7, Shah Alam", 3.0730, 101.4900, "03-0000 0001", listOf("General service", "Oil change", "Brakes")),
        Workshop("ws02", "Sample Motor Works", "Seksyen 13, Shah Alam", 3.0842, 101.5445, "03-0000 0002", listOf("Engine", "General service", "Battery")),
        Workshop("ws03", "Example Tyre Centre", "Seksyen 9, Shah Alam", 3.0850, 101.5230, "03-0000 0003", listOf("Tyres", "Brakes")),
        Workshop("ws04", "Demo Cool Air-Con", "Seksyen 15, Shah Alam", 3.0560, 101.5410, "03-0000 0004", listOf("Air-con", "Battery")),
        Workshop("ws05", "Sample Garage Seksyen 18", "Seksyen 18, Shah Alam", 3.0510, 101.5270, "03-0000 0005", listOf("General service", "Engine", "Oil change")),
        Workshop("ws06", "Example Brake Specialist", "Seksyen 19, Shah Alam", 3.0470, 101.5300, "03-0000 0006", listOf("Brakes", "Tyres")),
        Workshop("ws07", "Demo Battery Express", "Seksyen 24, Shah Alam", 3.0400, 101.5180, "03-0000 0007", listOf("Battery")),
        Workshop("ws08", "Sample Service Hub", "Kota Kemuning, Shah Alam", 2.9990, 101.5400, "03-0000 0008", listOf("General service", "Oil change", "Air-con")),
        Workshop("ws09", "Example Engine Clinic", "Glenmarie, Shah Alam", 3.0900, 101.5700, "03-0000 0009", listOf("Engine", "General service")),
        Workshop("ws10", "Demo Auto Setia Alam", "Setia Alam, Shah Alam", 3.1050, 101.4480, "03-0000 0010", listOf("General service", "Tyres", "Brakes", "Battery")),
    )

    fun find(id: String?): Workshop? = workshops.firstOrNull { it.id == id }
}
