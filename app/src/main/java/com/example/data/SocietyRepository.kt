package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SocietyRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to access society records.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun nowTimeLabel(): String =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    private fun todayDateLabel(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

    private inline fun <reified T> observeCollection(
        collectionName: String,
        orderField: String = "createdAt",
        direction: Query.Direction = Query.Direction.DESCENDING
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            userDoc(uid).collection(collectionName)
                .orderBy(orderField, direction)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeVisitors(): Flow<List<VisitorEntry>> = observeCollection("visitors")
    fun observeBills(): Flow<List<MaintenanceBill>> = observeCollection("bills", "createdAt", Query.Direction.ASCENDING)
    fun observeResidents(): Flow<List<ResidentFlat>> = observeCollection("residents", "flatNo", Query.Direction.ASCENDING)
    fun observeGuards(): Flow<List<SecurityGuard>> = observeCollection("guards", "name", Query.Direction.ASCENDING)
    fun observeNotices(): Flow<List<SocietyNotice>> = observeCollection("notices")
    fun observeComplaints(): Flow<List<ComplaintItem>> = observeCollection("complaints")
    fun observeBookings(): Flow<List<AmenityBooking>> = observeCollection("bookings")
    fun observeFines(): Flow<List<FineRecord>> = observeCollection("fines")
    fun observeChatMessages(): Flow<List<ChatMessage>> =
        observeCollection("chatMessages", "createdAt", Query.Direction.ASCENDING)

    suspend fun ensureUserInitialized(
        defaultSocietyId: String,
        defaultRole: String,
        defaultDisplayName: String,
        defaultFlatNo: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            val alreadySeeded = snap.exists() && (snap.getBoolean("seeded") == true)
            if (!snap.exists()) {
                val safeName = defaultDisplayName.trim().take(120).ifEmpty { "Alex Sample" }
                val safeRole = UserRole.fromKey(defaultRole).key
                val safeFlat = defaultFlatNo.trim().take(40).ifEmpty { "Unit-101" }
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "societyId" to defaultSocietyId.ifBlank { "demo-heights" },
                        "activeRole" to safeRole,
                        "flatNo" to safeFlat,
                        "phone" to "000-000-0101",
                        "seeded" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (!alreadySeeded) {
                seedInitialSocietyData(uid)
                ref.update(
                    mapOf(
                        "seeded" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedInitialSocietyData(uid: String) {
        val batch = db.batch()
        val root = userDoc(uid)

        fun putAll(collection: String, items: List<Map<String, Any>>) {
            for (raw in items) {
                val docId = raw["docId"] as String
                val data = raw.filterKeys { it != "docId" }.toMutableMap()
                data["createdAt"] = FieldValue.serverTimestamp()
                data["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(root.collection(collection).document(docId), data)
            }
        }

        putAll("residents", SeedData.residents)
        putAll("visitors", SeedData.visitors)
        putAll("bills", SeedData.bills)
        putAll("guards", SeedData.guards)
        putAll("notices", SeedData.notices)
        putAll("complaints", SeedData.complaints)
        putAll("bookings", SeedData.bookings)
        putAll("fines", SeedData.fines)

        batch.commit().await()
    }

    suspend fun updateSocietyContext(societyId: String, role: UserRole, flatNo: String? = null): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>(
                "societyId" to societyId.trim().take(80).ifEmpty { "demo-heights" },
                "activeRole" to role.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!flatNo.isNullOrBlank()) {
                updates["flatNo"] = flatNo.trim().take(40)
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addVisitor(
        name: String,
        flatNo: String,
        purpose: String,
        vehicleNo: String = "",
        phone: String = "",
        notes: String = "",
        category: String = "Visitor",
        status: String = "PENDING"
    ): Result<Unit> {
        var path = "visitors"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank()) { "Visitor name is required." }
            require(flatNo.isNotBlank()) { "Flat number is required." }
            require(purpose.isNotBlank()) { "Purpose of visit is required." }
            val ref = userDoc(uid).collection("visitors").document()
            path = ref.path
            val payload = mapOf<String, Any?>(
                "name" to name.trim().take(120),
                "flatNo" to flatNo.trim().take(60),
                "purpose" to purpose.trim().take(160),
                "vehicleNo" to vehicleNo.trim().take(40).ifEmpty { null },
                "category" to category.trim().take(60).ifEmpty { null },
                "phone" to phone.trim().take(30).ifEmpty { null },
                "notes" to notes.trim().take(400).ifEmpty { null },
                "status" to status,
                "timeIn" to nowTimeLabel(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateVisitorStatus(visitorId: String, newStatus: String): Result<Unit> {
        var path = "visitors/$visitorId"
        return try {
            val uid = requireUserId()
            require(visitorId.isNotBlank()) { "Visitor ID required." }
            val ref = userDoc(uid).collection("visitors").document(visitorId)
            path = ref.path
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == "IN") updates["timeIn"] = nowTimeLabel()
            if (newStatus == "OUT") updates["timeOut"] = nowTimeLabel()
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun payBill(billId: String, receiptNo: String): Result<Unit> {
        var path = "bills/$billId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("bills").document(billId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to "PAID",
                    "receiptNo" to receiptNo.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveResident(
        existingId: String?,
        flatNo: String,
        ownerName: String,
        phone: String,
        floor: String,
        vehiclesSummary: String,
        vehicleNumbers: String,
        pets: String,
        familyMembers: Long,
        occupancy: String,
        emergencyContact: String
    ): Result<Unit> {
        var path = "residents"
        return try {
            val uid = requireUserId()
            require(flatNo.isNotBlank() && ownerName.isNotBlank() && phone.isNotBlank()) {
                "Flat number, owner name, and phone are required."
            }
            val collection = userDoc(uid).collection("residents")
            if (existingId.isNullOrBlank()) {
                val ref = collection.document()
                path = ref.path
                val payload = mapOf<String, Any?>(
                    "flatNo" to flatNo.trim().take(40),
                    "ownerName" to ownerName.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "floor" to floor.trim().take(40).ifEmpty { "1st Floor" },
                    "vehiclesSummary" to vehiclesSummary.trim().take(160).ifEmpty { null },
                    "vehicleNumbers" to vehicleNumbers.trim().take(200).ifEmpty { null },
                    "pets" to pets.trim().take(80).ifEmpty { null },
                    "familyMembers" to familyMembers.coerceIn(0L, 50L),
                    "occupancy" to occupancy.trim().take(60).ifEmpty { "Owner Occupied" },
                    "maintenanceStatus" to "Paid (March 2026)",
                    "emergencyContact" to emergencyContact.trim().take(40).ifEmpty { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val ref = collection.document(existingId)
                path = ref.path
                val updates = mapOf<String, Any?>(
                    "flatNo" to flatNo.trim().take(40),
                    "ownerName" to ownerName.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "floor" to floor.trim().take(40).ifEmpty { "1st Floor" },
                    "vehiclesSummary" to vehiclesSummary.trim().take(160),
                    "vehicleNumbers" to vehicleNumbers.trim().take(200),
                    "pets" to pets.trim().take(80),
                    "familyMembers" to familyMembers.coerceIn(0L, 50L),
                    "occupancy" to occupancy.trim().take(60).ifEmpty { "Owner Occupied" },
                    "emergencyContact" to emergencyContact.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveGuard(
        existingId: String?,
        name: String,
        phone: String,
        agency: String,
        altPhone: String,
        shift: String,
        status: String = "ACTIVE"
    ): Result<Unit> {
        var path = "guards"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank() && phone.isNotBlank()) { "Guard name and phone are required." }
            val safeShift = if (shift == "Night Shift") "Night Shift" else "Day Shift"
            val safeStatus = if (status == "OFF_DUTY") "OFF_DUTY" else "ACTIVE"
            val collection = userDoc(uid).collection("guards")
            if (existingId.isNullOrBlank()) {
                val ref = collection.document()
                path = ref.path
                val payload = mapOf<String, Any?>(
                    "name" to name.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "agency" to agency.trim().take(120).ifEmpty { "Self-employed" },
                    "altPhone" to altPhone.trim().take(30).ifEmpty { null },
                    "shift" to safeShift,
                    "status" to safeStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val ref = collection.document(existingId)
                path = ref.path
                ref.update(
                    mapOf(
                        "name" to name.trim().take(120),
                        "phone" to phone.trim().take(30),
                        "agency" to agency.trim().take(120).ifEmpty { "Self-employed" },
                        "altPhone" to altPhone.trim().take(30),
                        "shift" to safeShift,
                        "status" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGuard(guardId: String): Result<Unit> {
        var path = "guards/$guardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("guards").document(guardId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addNotice(title: String, body: String, category: String, pinned: Boolean): Result<Unit> {
        var path = "notices"
        return try {
            val uid = requireUserId()
            require(title.isNotBlank() && body.isNotBlank()) { "Title and message are required." }
            val ref = userDoc(uid).collection("notices").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(160),
                    "body" to body.trim().take(2000),
                    "category" to category.trim().take(60).ifEmpty { "General" },
                    "dateLabel" to todayDateLabel(),
                    "pinned" to pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addComplaint(title: String, description: String, flatNo: String, category: String): Result<String> {
        var path = "complaints"
        return try {
            val uid = requireUserId()
            require(title.isNotBlank() && description.isNotBlank()) { "Title and description are required." }
            val ref = userDoc(uid).collection("complaints").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(160),
                    "description" to description.trim().take(2000),
                    "flatNo" to flatNo.trim().take(40).ifEmpty { "Unit-101" },
                    "category" to category.trim().take(60).ifEmpty { "Maintenance" },
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateComplaintStatus(complaintId: String, status: String): Result<Unit> {
        var path = "complaints/$complaintId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("complaints").document(complaintId)
            path = ref.path
            ref.update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addBooking(amenity: String, dateLabel: String, timeSlot: String, flatNo: String): Result<Unit> {
        var path = "bookings"
        return try {
            val uid = requireUserId()
            require(amenity.isNotBlank() && dateLabel.isNotBlank()) { "Amenity and date are required." }
            val ref = userDoc(uid).collection("bookings").document()
            path = ref.path
            ref.set(
                mapOf(
                    "amenity" to amenity.trim().take(100),
                    "dateLabel" to dateLabel.trim().take(60),
                    "timeSlot" to timeSlot.trim().take(80).ifEmpty { "06:00 PM - 09:00 PM" },
                    "flatNo" to flatNo.trim().take(40).ifEmpty { "Unit-101" },
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(bookingId: String, status: String): Result<Unit> {
        var path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("bookings").document(bookingId)
            path = ref.path
            ref.update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addFine(flatNo: String, reason: String, amount: Long): Result<Unit> {
        var path = "fines"
        return try {
            val uid = requireUserId()
            require(flatNo.isNotBlank() && reason.isNotBlank() && amount > 0L) {
                "Flat number, reason, and positive amount are required."
            }
            val ref = userDoc(uid).collection("fines").document()
            path = ref.path
            ref.set(
                mapOf(
                    "flatNo" to flatNo.trim().take(40),
                    "reason" to reason.trim().take(240),
                    "amount" to amount.coerceIn(0L, 500000L),
                    "dateLabel" to todayDateLabel(),
                    "status" to "UNPAID",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markFinePaid(fineId: String): Result<Unit> {
        var path = "fines/$fineId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("fines").document(fineId)
            path = ref.path
            ref.update(mapOf("status" to "PAID", "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveChatMessage(sender: String, text: String): Result<Unit> {
        var path = "chatMessages"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("chatMessages").document()
            path = ref.path
            ref.set(
                mapOf(
                    "sender" to if (sender == "model") "model" else "user",
                    "text" to text.trim().take(8000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
