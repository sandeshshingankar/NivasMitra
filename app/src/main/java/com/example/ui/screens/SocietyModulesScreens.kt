package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.unit.dp
import com.example.data.AmenityBooking
import com.example.data.AppScreen
import com.example.data.ComplaintItem
import com.example.data.FineRecord
import com.example.data.SeedData
import com.example.data.SocietyNotice
import com.example.data.UiState
import com.example.data.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoadingBanner
import com.example.ui.components.NivasBottomBar
import com.example.ui.components.NivasTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.motion.CharacterGuideScene
import com.example.ui.motion.NivasCharacterGuide
import com.example.ui.motion.NivasRevealContent
import com.example.ui.motion.NivasStatusDot
import com.example.ui.theme.NivasError
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSuccess
import com.example.ui.theme.NivasSuccessContainer
import com.example.ui.theme.NivasOnSuccessContainer
import com.example.ui.theme.NivasSurfaceContainerLow

@Composable
fun NoticesScreen(
    role: UserRole,
    noticesState: UiState<List<SocietyNotice>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onAddNotice: (title: String, body: String, category: String, pinned: Boolean, onDone: () -> Unit) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("General") }
        var pinned by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Publish Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details") }, minLines = 2)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                        Text("Pin to top of notice board")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onAddNotice(title.trim(), body.trim(), category.trim().ifBlank { "General" }, pinned) {
                                showAdd = false
                            }
                        }
                    }
                ) { Text("Publish") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Notices & Announcements",
                subtitle = "Official society circulars",
                onBack = onBack,
                trailingLabel = if (role == UserRole.ADMIN) "+ Post" else null,
                onTrailingClick = if (role == UserRole.ADMIN) ({ showAdd = true }) else null,
                trailingTestTag = "add_notice_button"
            )
        },
        bottomBar = {
            NivasBottomBar(role = role, currentScreen = AppScreen.Notices, onNavigate = onNavigate)
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (noticesState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading notices...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(noticesState.message) }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "notices_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.NOTICES_BOARD,
                            compact = true,
                            maxHeight = 114.dp
                        )
                    }
                    items(noticesState.data.sortedByDescending { it.pinned }, key = { it.id }) { notice ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (notice.pinned) NivasPrimary.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("notice_card_${notice.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = if (notice.pinned) Icons.Filled.PushPin else Icons.Filled.Campaign,
                                            contentDescription = null,
                                            tint = NivasPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = notice.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    StatusBadge(text = notice.category, tone = BadgeTone.INFO)
                                }
                                Text(notice.body, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = notice.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComplaintsScreen(
    role: UserRole,
    flatNo: String,
    complaintsState: UiState<List<ComplaintItem>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onAddComplaint: (title: String, desc: String, flat: String, category: String, onDone: (trackingId: String) -> Unit) -> Unit,
    onUpdateStatus: (id: String, status: String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var lastTrackingId by remember { mutableStateOf<String?>(null) }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Electrical") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Raise a Complaint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sent directly to the Society Committee for Flat $flatNo. A tracking ID appears after it saves.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Issue Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddComplaint(title.trim(), desc.trim(), flatNo, category.trim().ifBlank { "Maintenance" }) { trackingId ->
                                lastTrackingId = trackingId
                                showAdd = false
                            }
                        }
                    },
                    enabled = title.isNotBlank()
                ) { Text("Send to Committee") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Complaints & Helpdesk",
                subtitle = "Sent to Society Committee",
                onBack = onBack,
                trailingLabel = "+ Raise",
                onTrailingClick = { showAdd = true },
                trailingTestTag = "add_complaint_button"
            )
        },
        bottomBar = {
            NivasBottomBar(role = role, currentScreen = AppScreen.Complaints, onNavigate = onNavigate)
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (complaintsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading complaints...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(complaintsState.message) }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "complaints_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.COMPLAINT_FORM,
                            compact = true,
                            maxHeight = 114.dp
                        )
                    }
                    item(key = "complaint_tracking_banner") {
                        NivasRevealContent(visible = !lastTrackingId.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NivasSuccessContainer,
                                modifier = Modifier.fillMaxWidth().testTag("complaint_tracking_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NivasStatusDot(color = NivasSuccess, active = true)
                                    Text(
                                        text = "Received by Committee • Tracking ID: ${lastTrackingId.orEmpty()}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NivasOnSuccessContainer
                                    )
                                }
                            }
                        }
                    }
                    items(complaintsState.data, key = { it.id }) { item ->
                        val tone = when (item.status) {
                            "RESOLVED" -> BadgeTone.SUCCESS
                            "IN_PROGRESS" -> BadgeTone.INFO
                            else -> BadgeTone.WARNING
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().testTag("complaint_card_${item.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = NivasPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                    StatusBadge(text = item.status, tone = tone)
                                }
                                Text(item.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Flat ${item.flatNo} • ${item.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (role == UserRole.ADMIN && item.status != "RESOLVED") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (item.status == "OPEN") {
                                            OutlinedButton(
                                                onClick = { onUpdateStatus(item.id, "IN_PROGRESS") },
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                            ) { Text("Start Work") }
                                        }
                                        Button(
                                            onClick = { onUpdateStatus(item.id, "RESOLVED") },
                                            colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) { Text("Resolve") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AmenityBookingScreen(
    role: UserRole,
    flatNo: String,
    bookingsState: UiState<List<AmenityBooking>>,
    onBack: () -> Unit,
    onAddBooking: (amenity: String, dateLabel: String, timeSlot: String, flat: String, onDone: () -> Unit) -> Unit,
    onUpdateStatus: (id: String, status: String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var reviewingBooking by remember { mutableStateOf(false) }
    var draftAmenity by remember { mutableStateOf("Clubhouse Hall") }
    var draftDate by remember { mutableStateOf("15 Jan 2027") }
    var draftSlot by remember { mutableStateOf("06:00 PM - 10:00 PM") }
    val slotOptions = listOf("09:00 AM - 01:00 PM", "02:00 PM - 06:00 PM", "06:00 PM - 10:00 PM")

    if (showAdd && !reviewingBooking) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Check Availability & Select Slot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = draftAmenity, onValueChange = { draftAmenity = it }, label = { Text("Amenity") }, singleLine = true)
                    OutlinedTextField(value = draftDate, onValueChange = { draftDate = it }, label = { Text("Date") }, singleLine = true)
                    Text(
                        text = "Select Time Slot",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    slotOptions.forEach { slot ->
                        val selected = draftSlot == slot
                        val bg by animateColorAsState(
                            targetValue = if (selected) NivasPrimary else NivasSurfaceContainerLow,
                            label = "slotBg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            label = "slotFg"
                        )
                        Surface(
                            onClick = { draftSlot = slot },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            contentColor = fg,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(slot, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftAmenity.isNotBlank() && draftDate.isNotBlank()) {
                            reviewingBooking = true
                        }
                    },
                    enabled = draftAmenity.isNotBlank() && draftDate.isNotBlank()
                ) { Text("Review Booking") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    if (showAdd && reviewingBooking) {
        AlertDialog(
            onDismissRequest = { reviewingBooking = false },
            title = { Text("Confirm Booking Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Amenity: ${draftAmenity.trim()}", fontWeight = FontWeight.Bold)
                    Text("Date: ${draftDate.trim()}")
                    Text("Time Slot: $draftSlot")
                    Text("Flat: $flatNo")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sends a reservation request to the Society Committee for approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBooking(draftAmenity.trim(), draftDate.trim(), draftSlot, flatNo) {
                            reviewingBooking = false
                            showAdd = false
                        }
                    }
                ) { Text("Send Request") }
            },
            dismissButton = {
                TextButton(onClick = { reviewingBooking = false }) { Text("Edit Slot") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Amenity Bookings",
                subtitle = "Check availability & reserve slots",
                onBack = onBack,
                trailingLabel = "+ Check Slots",
                onTrailingClick = {
                    reviewingBooking = false
                    showAdd = true
                },
                trailingTestTag = "add_booking_button"
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (bookingsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading bookings...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(bookingsState.message) }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "amenities_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.AMENITY_CALENDAR,
                            compact = true,
                            maxHeight = 114.dp
                        )
                    }
                    items(bookingsState.data, key = { it.id }) { booking ->
                        val tone = when (booking.status) {
                            "APPROVED" -> BadgeTone.SUCCESS
                            "REJECTED" -> BadgeTone.ERROR
                            else -> BadgeTone.WARNING
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = NivasPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(booking.amenity, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                    StatusBadge(text = booking.status, tone = tone)
                                }
                                Text("${booking.dateLabel} • ${booking.timeSlot}", style = MaterialTheme.typography.bodySmall)
                                Text("Flat ${booking.flatNo}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (role == UserRole.ADMIN && booking.status == "PENDING") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onUpdateStatus(booking.id, "APPROVED") },
                                            colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) { Text("Approve") }
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(booking.id, "REJECTED") },
                                            border = BorderStroke(1.dp, NivasError),
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) { Text("Decline", color = NivasError) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FineManagementScreen(
    role: UserRole,
    finesState: UiState<List<FineRecord>>,
    onBack: () -> Unit,
    onAddFine: (flatNo: String, reason: String, amount: Long, onDone: () -> Unit) -> Unit,
    onMarkPaid: (id: String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var confirmFine by remember { mutableStateOf<FineRecord?>(null) }

    confirmFine?.let { fine ->
        AlertDialog(
            onDismissRequest = { confirmFine = null },
            title = { Text("Mark Fine as Paid?") },
            text = {
                Text("Confirm ₹${fine.amount} fine for Flat ${fine.flatNo} (${fine.reason}) has been settled? This updates the society record.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarkPaid(fine.id)
                        confirmFine = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta)
                ) { Text("Confirm Paid") }
            },
            dismissButton = {
                TextButton(onClick = { confirmFine = null }) { Text("Cancel") }
            }
        )
    }

    if (showAdd) {
        var flatNo by remember { mutableStateOf("Unit-101") }
        var reason by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("500") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Issue Society Fine") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = flatNo, onValueChange = { flatNo = it }, label = { Text("Flat No.") }, singleLine = true)
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") }, minLines = 2)
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Amount (₹)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        if (flatNo.isNotBlank() && reason.isNotBlank() && amt > 0L) {
                            onAddFine(flatNo.trim().uppercase(), reason.trim(), amt) {
                                showAdd = false
                            }
                        }
                    }
                ) { Text("Issue") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Fine Management",
                subtitle = "Compliance & rule violations",
                onBack = onBack,
                trailingLabel = if (role == UserRole.ADMIN) "+ Issue" else null,
                onTrailingClick = if (role == UserRole.ADMIN) ({ showAdd = true }) else null,
                trailingTestTag = "add_fine_button"
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (finesState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading fines...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(finesState.message) }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "fines_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.FINES_RULES,
                            compact = true,
                            maxHeight = 114.dp
                        )
                    }
                    items(finesState.data, key = { it.id }) { fine ->
                        val isPaid = fine.status.equals("PAID", ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Gavel, contentDescription = null, tint = NivasPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Flat ${fine.flatNo}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                    StatusBadge(text = fine.status, tone = if (isPaid) BadgeTone.SUCCESS else BadgeTone.ERROR)
                                }
                                Text(fine.reason, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "₹${fine.amount} • ${fine.dateLabel}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = NivasPrimary
                                    )
                                    if (!isPaid) {
                                        Button(
                                            onClick = { confirmFine = fine },
                                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) { Text("Mark Paid") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyContactsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Emergency Contacts",
                subtitle = "One-tap dial for urgent help",
                onBack = onBack
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "emergency_preview") {
                NivasCharacterGuide(
                    scene = CharacterGuideScene.EMERGENCY_DIAL,
                    compact = true,
                    maxHeight = 114.dp
                )
            }
            items(SeedData.emergencyContacts, key = { it.id }) { contact ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("emergency_card_${contact.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NivasSurfaceContainerLow)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = NivasError)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${contact.role} • ${contact.available}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(contact.phone, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NivasPrimary)
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("dial_${contact.id}")
                        ) {
                            Text("Call")
                        }
                    }
                }
            }
        }
    }
}
