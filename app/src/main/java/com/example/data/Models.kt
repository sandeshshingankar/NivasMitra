package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val key: String, val label: String) {
    RESIDENT("resident", "Resident"),
    GUARD("guard", "Security"),
    ADMIN("admin", "Admin");

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: RESIDENT
    }
}

data class SocietyInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val area: String,
    val totalFlats: Int,
    val demo: Boolean
)

val AvailableSocieties = listOf(
    SocietyInfo(
        id = "demo-heights",
        name = "Demo Heights Society",
        shortName = "Demo Heights Society",
        area = "Sample District, Demo City",
        totalFlats = 392,
        demo = false
    ),
    SocietyInfo(
        id = "demo-green-valley",
        name = "Green Valley Residency",
        shortName = "Green Valley Residency",
        area = "North Demo Zone, Demo City",
        totalFlats = 180,
        demo = true
    ),
    SocietyInfo(
        id = "demo-skylark",
        name = "Skylark Towers",
        shortName = "Skylark Towers",
        area = "West Demo Zone, Demo City",
        totalFlats = 240,
        demo = true
    )
)

fun findSociety(societyId: String?): SocietyInfo =
    AvailableSocieties.firstOrNull { it.id == societyId } ?: AvailableSocieties.first()

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Alex Sample",
    val societyId: String = "demo-heights",
    val activeRole: String = "resident",
    val flatNo: String = "Unit-101",
    val phone: String = "000-000-0101",
    val seeded: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisitorEntry(
    @DocumentId val id: String = "",
    val name: String = "",
    val flatNo: String = "",
    val vehicleNo: String = "",
    val purpose: String = "",
    val category: String = "Guest",
    val phone: String = "",
    val notes: String = "",
    val status: String = "PENDING",
    val timeIn: String = "",
    val timeOut: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MaintenanceBill(
    @DocumentId val id: String = "",
    val flatNo: String = "Unit-101",
    val monthLabel: String = "",
    val dueDate: String = "",
    val amount: Long = 0L,
    val fine: Long = 0L,
    val status: String = "PENDING",
    val receiptNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResidentFlat(
    @DocumentId val id: String = "",
    val flatNo: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val floor: String = "",
    val vehiclesSummary: String = "",
    val vehicleNumbers: String = "",
    val pets: String = "",
    val familyMembers: Long = 0L,
    val occupancy: String = "Owner Occupied",
    val maintenanceStatus: String = "Paid (March 2026)",
    val emergencyContact: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SecurityGuard(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val agency: String = "",
    val altPhone: String = "",
    val shift: String = "Day Shift",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocietyNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "General",
    val dateLabel: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ComplaintItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val flatNo: String = "Unit-101",
    val category: String = "Maintenance",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AmenityBooking(
    @DocumentId val id: String = "",
    val amenity: String = "",
    val dateLabel: String = "",
    val timeSlot: String = "",
    val flatNo: String = "Unit-101",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FineRecord(
    @DocumentId val id: String = "",
    val flatNo: String = "",
    val reason: String = "",
    val amount: Long = 0L,
    val dateLabel: String = "",
    val status: String = "UNPAID",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val sender: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class EmergencyContactItem(
    val id: String,
    val name: String,
    val role: String,
    val phone: String,
    val available: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AppScreen {
    data object Welcome : AppScreen
    data object FindSociety : AppScreen
    data object SignIn : AppScreen
    data object SignUp : AppScreen
    data object ForgotPassword : AppScreen
    data object OwnerDashboard : AppScreen
    data object GuardDashboard : AppScreen
    data object AdminDashboard : AppScreen
    data object MyVisitors : AppScreen
    data object NewVisitorEntry : AppScreen
    data object EntryLogs : AppScreen
    data object MyMaintenance : AppScreen
    data object UserManagement : AppScreen
    data class ResidentProfile(val flatId: String) : AppScreen
    data object GuardRoster : AppScreen
    data object AiAssistant : AppScreen
    data object Notices : AppScreen
    data object Complaints : AppScreen
    data object AmenityBooking : AppScreen
    data object FineManagement : AppScreen
    data object EmergencyContacts : AppScreen
}
