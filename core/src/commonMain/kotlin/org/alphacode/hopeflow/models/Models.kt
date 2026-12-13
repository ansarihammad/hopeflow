package org.alphacode.hopeflow.models

import kotlinx.serialization.Serializable

@Serializable
enum class UserType {
    DONOR,
    NGO
}

@Serializable
enum class DonationCategory(val label: String) {
    CLOTHING("Clothing"),
    FOOD("Food"),
    BOOKS("Books"),
    MEDICAL("Medical"),
    OTHERS("Other")
}

@Serializable
enum class DonationMode(val label: String) {
    PICKUP("Request Pickup"),
    DROPOFF("Self Drop-off")
}

@Serializable
enum class DonationStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined"),
    COMPLETED("Completed")
}

@Serializable
enum class UrgencyLevel(val label: String) {
    HIGH("High Priority"),
    MEDIUM("Medium"),
    LOW("Low")
}

@Serializable
data class User(
    val id: String = "",
    val userType: String = "DONOR",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "Select Gender",
    val address: String = "",
    val dateOfBirth: String = "",
    // NGO specific
    val registrationNumber: String = "",
    val organizationType: String = "Education",
    val state: String = "Karnataka",
    val city: String = "Bangalore",
    val description: String = "",
    val profilePic: String = "",
    val coverImage: String = "",
    val website: String = "",
    val yearEstablished: String = "2020",
    val isEmailVerified: Boolean = true
)

@Serializable
data class NGOInfo(
    val id: String = "",
    val name: String = "",
    val category: String = "Education",
    val description: String = "",
    val location: String = "Bangalore, Karnataka",
    val address: String = "123, 4th Cross, MG Road, Bangalore",
    val phone: String = "+91 98765 43210",
    val email: String = "contact@helpinghands.org",
    val website: String = "https://www.helpinghands.org",
    val tags: List<String> = listOf("Clothing", "Books", "Food"),
    val itemsNeeded: List<String> = listOf("Clothing", "Books", "Food", "School Supplies", "Other"),
    val logoUrl: String = "",
    val coverUrl: String = "",
    val totalDonationsReceived: Int = 48,
    val totalItemsReceived: Int = 312,
    val uniqueDonors: Int = 27,
    val citiesReached: Int = 4
)

@Serializable
data class DonationRequest(
    val id: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val donorPhone: String = "",
    val donorEmail: String = "",
    val ngoId: String = "",
    val ngoName: String = "",
    val category: String = "Clothing",
    val itemName: String = "",
    val quantity: Int = 1,
    val description: String = "",
    val mode: String = "DROPOFF", // "PICKUP" or "DROPOFF"
    val pickupAddress: String = "",
    val preferredDate: String = "",
    val preferredTime: String = "",
    val status: String = "Pending", // Pending, Accepted, Declined, Completed
    val requestDate: String = "",
    val location: String = "Bangalore"
)

@Serializable
data class NGOPost(
    val id: String = "",
    val ngoId: String = "",
    val ngoName: String = "",
    val title: String = "",
    val category: String = "Clothing",
    val quantityNeeded: Int = 50,
    val urgency: String = "High",
    val description: String = "",
    val neededByDate: String = "12 Oct 2026",
    val pickupPreference: String = "Donor Drop-off at NGO",
    val imageUrl: String = "",
    val datePosted: String = "12 Oct 2026",
    val status: String = "Active"
)
