package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantService
import com.example.data.AmenityBooking
import com.example.data.ChatMessage
import com.example.data.ComplaintItem
import com.example.data.FineRecord
import com.example.data.MaintenanceBill
import com.example.data.ResidentFlat
import com.example.data.SecurityGuard
import com.example.data.SocietyInfo
import com.example.data.SocietyNotice
import com.example.data.SocietyRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VisitorEntry
import com.example.data.findSociety
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiChatState {
    data object Idle : AiChatState
    data object Loading : AiChatState
    data class Streaming(val partialText: String) : AiChatState
    data class Error(val message: String) : AiChatState
}

class NivasMitraViewModel(
    private val repository: SocietyRepository,
    private val aiService: AiAssistantService = AiAssistantService(),
    initialSocietyId: String = "sara-kasturi",
    initialRole: UserRole = UserRole.RESIDENT,
    initialDisplayName: String = "Sandesh Shingankar",
    initialFlatNo: String = "A-101"
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(errorLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile().toUiStateFlow("Failed to load profile")

    val visitorsState: StateFlow<UiState<List<VisitorEntry>>> =
        repository.observeVisitors().toUiStateFlow("Failed to load visitors")

    val billsState: StateFlow<UiState<List<MaintenanceBill>>> =
        repository.observeBills().toUiStateFlow("Failed to load maintenance bills")

    val residentsState: StateFlow<UiState<List<ResidentFlat>>> =
        repository.observeResidents().toUiStateFlow("Failed to load residents")

    val guardsState: StateFlow<UiState<List<SecurityGuard>>> =
        repository.observeGuards().toUiStateFlow("Failed to load security guards")

    val noticesState: StateFlow<UiState<List<SocietyNotice>>> =
        repository.observeNotices().toUiStateFlow("Failed to load notices")

    val complaintsState: StateFlow<UiState<List<ComplaintItem>>> =
        repository.observeComplaints().toUiStateFlow("Failed to load complaints")

    val bookingsState: StateFlow<UiState<List<AmenityBooking>>> =
        repository.observeBookings().toUiStateFlow("Failed to load bookings")

    val finesState: StateFlow<UiState<List<FineRecord>>> =
        repository.observeFines().toUiStateFlow("Failed to load fines")

    val chatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        repository.observeChatMessages().toUiStateFlow("Failed to load chat history")

    private val _selectedSocietyId = MutableStateFlow(initialSocietyId)
    val selectedSocietyId: StateFlow<String> = _selectedSocietyId.asStateFlow()

    private val _activeRole = MutableStateFlow(initialRole)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiChatState: StateFlow<AiChatState> = _aiChatState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(
                defaultSocietyId = initialSocietyId,
                defaultRole = initialRole.key,
                defaultDisplayName = initialDisplayName,
                defaultFlatNo = initialFlatNo
            ).onFailure { e ->
                _snackbarMessage.value = e.localizedMessage ?: "Could not initialize society records."
            }
        }
    }

    val currentSociety: SocietyInfo
        get() = findSociety(_selectedSocietyId.value)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun selectSocietyAndRole(societyId: String, role: UserRole, flatNo: String? = null) {
        _selectedSocietyId.value = societyId
        _activeRole.value = role
        viewModelScope.launch {
            repository.updateSocietyContext(societyId, role, flatNo)
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Failed to update society." }
        }
    }

    fun addVisitor(
        name: String,
        flatNo: String,
        purpose: String,
        vehicleNo: String = "",
        phone: String = "",
        notes: String = "",
        category: String = "Visitor",
        status: String = "PENDING",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addVisitor(name, flatNo, purpose, vehicleNo, phone, notes, category, status)
                .onSuccess {
                    _snackbarMessage.value = when (status) {
                        "PREAPPROVED" -> "Pre-approval pass created for $name."
                        else -> "Sent for Flat Owner approval."
                    }
                    onSuccess()
                }
                .onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Failed to save visitor."
                }
        }
    }

    fun updateVisitorStatus(visitorId: String, visitorName: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateVisitorStatus(visitorId, newStatus)
                .onSuccess {
                    val label = when (newStatus) {
                        "APPROVED" -> "Approved entry for $visitorName."
                        "DENIED" -> "Denied entry for $visitorName."
                        "IN" -> "$visitorName marked IN."
                        "OUT" -> "$visitorName marked OUT."
                        else -> "Updated $visitorName status."
                    }
                    _snackbarMessage.value = label
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Update failed." }
        }
    }

    fun payBill(bill: MaintenanceBill) {
        viewModelScope.launch {
            val receipt = "SK-${bill.monthLabel.replace(" ", "-").uppercase()}"
            repository.payBill(bill.id, receipt)
                .onSuccess { _snackbarMessage.value = "Payment recorded! Receipt #$receipt ready." }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Payment failed." }
        }
    }

    fun saveResident(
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
        emergencyContact: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveResident(
                existingId, flatNo, ownerName, phone, floor,
                vehiclesSummary, vehicleNumbers, pets, familyMembers, occupancy, emergencyContact
            ).onSuccess {
                _snackbarMessage.value = "Saved flat $flatNo profile."
                onSuccess()
            }.onFailure { e ->
                _snackbarMessage.value = e.localizedMessage ?: "Could not save resident."
            }
        }
    }

    fun saveGuard(
        existingId: String?,
        name: String,
        phone: String,
        agency: String,
        altPhone: String,
        shift: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveGuard(existingId, name, phone, agency, altPhone, shift)
                .onSuccess {
                    _snackbarMessage.value = "Saved guard $name."
                    onSuccess()
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not save guard." }
        }
    }

    fun deleteGuard(guard: SecurityGuard) {
        viewModelScope.launch {
            repository.deleteGuard(guard.id)
                .onSuccess { _snackbarMessage.value = "Removed ${guard.name} from roster." }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not remove guard." }
        }
    }

    fun addNotice(title: String, body: String, category: String, pinned: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addNotice(title, body, category, pinned)
                .onSuccess {
                    _snackbarMessage.value = "Announcement published."
                    onSuccess()
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not post notice." }
        }
    }

    fun addComplaint(
        title: String,
        description: String,
        flatNo: String,
        category: String,
        onSuccess: (trackingId: String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addComplaint(title, description, flatNo, category)
                .onSuccess { docId ->
                    val trackingId = "CMP-${docId.take(6).uppercase()}"
                    _snackbarMessage.value = "Sent to Society Committee. Tracking ID: $trackingId"
                    onSuccess(trackingId)
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not submit complaint." }
        }
    }

    fun updateComplaintStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateComplaintStatus(id, status)
                .onSuccess { _snackbarMessage.value = "Complaint status updated." }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Update failed." }
        }
    }

    fun addBooking(amenity: String, dateLabel: String, timeSlot: String, flatNo: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addBooking(amenity, dateLabel, timeSlot, flatNo)
                .onSuccess {
                    _snackbarMessage.value = "Booking request sent for $amenity."
                    onSuccess()
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Booking failed." }
        }
    }

    fun updateBookingStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(id, status)
                .onSuccess { _snackbarMessage.value = "Booking marked $status." }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Update failed." }
        }
    }

    fun addFine(flatNo: String, reason: String, amount: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addFine(flatNo, reason, amount)
                .onSuccess {
                    _snackbarMessage.value = "Fine issued for Flat $flatNo."
                    onSuccess()
                }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Failed to issue fine." }
        }
    }

    fun markFinePaid(id: String) {
        viewModelScope.launch {
            repository.markFinePaid(id)
                .onSuccess { _snackbarMessage.value = "Fine marked as Paid." }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Update failed." }
        }
    }

    private fun buildLiveContextSummary(): String {
        val residents = (residentsState.value as? UiState.Success)?.data.orEmpty()
        val guards = (guardsState.value as? UiState.Success)?.data.orEmpty()
        val bills = (billsState.value as? UiState.Success)?.data.orEmpty()
        val visitors = (visitorsState.value as? UiState.Success)?.data.orEmpty()
        val notices = (noticesState.value as? UiState.Success)?.data.orEmpty()

        return buildString {
            appendLine("FLATS & RESIDENTS:")
            residents.forEach {
                appendLine("- Flat ${it.flatNo}: Owner ${it.ownerName}, Phone ${it.phone}, Floor ${it.floor}, Vehicles: ${it.vehicleNumbers.ifBlank { it.vehiclesSummary }}, Pets: ${it.pets.ifBlank { "None" }}, Status: ${it.maintenanceStatus}")
            }
            appendLine("\nSECURITY GUARDS:")
            guards.forEach {
                appendLine("- ${it.name} (${it.shift}, ${it.status}), Phone ${it.phone}, ${it.agency}")
            }
            appendLine("\nMAINTENANCE BILLS:")
            bills.forEach {
                appendLine("- ${it.flatNo} | ${it.monthLabel}: Rs.${it.amount}, Fine Rs.${it.fine}, Status: ${it.status}, Due ${it.dueDate}")
            }
            appendLine("\nRECENT VISITORS:")
            visitors.take(8).forEach {
                appendLine("- ${it.name} (${it.category}) -> Flat ${it.flatNo}, Purpose: ${it.purpose}, Vehicle: ${it.vehicleNo}, Status: ${it.status}, In: ${it.timeIn}, Out: ${it.timeOut}")
            }
            appendLine("\nNOTICES:")
            notices.take(5).forEach {
                appendLine("- ${it.title} (${it.dateLabel}): ${it.body}")
            }
        }
    }

    fun sendAiMessage(rawText: String) {
        val prompt = rawText.trim()
        if (prompt.isEmpty()) return
        if (_aiChatState.value is AiChatState.Loading || _aiChatState.value is AiChatState.Streaming) return

        val history = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()
        _aiChatState.value = AiChatState.Loading

        viewModelScope.launch {
            repository.saveChatMessage("user", prompt)
            try {
                val reply = aiService.streamReply(
                    societyName = currentSociety.name,
                    contextSummary = buildLiveContextSummary(),
                    history = history,
                    userPrompt = prompt,
                    onChunk = { partial ->
                        _aiChatState.value = AiChatState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    repository.saveChatMessage("model", reply)
                    _aiChatState.value = AiChatState.Idle
                } else {
                    _aiChatState.value = AiChatState.Error("Assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("NivasMitraVM", "AI request timed out", e)
                _aiChatState.value = AiChatState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NivasMitraVM", "AI request failed", e)
                _aiChatState.value = AiChatState.Error(
                    e.localizedMessage ?: "Assistant is currently unavailable. Please check connection and try again."
                )
            }
        }
    }
}
