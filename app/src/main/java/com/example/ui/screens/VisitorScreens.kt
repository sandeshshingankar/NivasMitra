package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppScreen
import com.example.data.UiState
import com.example.data.UserRole
import com.example.data.VisitorEntry
import com.example.ui.components.BadgeTone
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoadingBanner
import com.example.ui.components.NivasBottomBar
import com.example.ui.components.NivasTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.motion.CharacterGuideScene
import com.example.ui.motion.NivasCharacterGuide
import com.example.ui.motion.NivasGateStatusIndicator
import com.example.ui.motion.NivasRevealContent
import com.example.ui.theme.NivasError
import com.example.ui.theme.NivasInputSurface
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSocietySlate
import com.example.ui.theme.NivasSuccess
import com.example.ui.theme.NivasSurfaceContainerLow

private fun visitorTone(status: String): BadgeTone = when (status.uppercase()) {
    "IN", "APPROVED", "PREAPPROVED" -> BadgeTone.SUCCESS
    "PENDING" -> BadgeTone.WARNING
    "DENIED" -> BadgeTone.ERROR
    else -> BadgeTone.NEUTRAL
}

@Composable
fun MyVisitorsScreen(
    flatNo: String,
    visitorsState: UiState<List<VisitorEntry>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onPreApprove: (name: String, purpose: String, vehicle: String, phone: String) -> Unit,
    onUpdateStatus: (VisitorEntry, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var formOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "My Visitors",
                subtitle = "Flat $flatNo • Pre-approvals & Gate Alerts",
                onBack = onBack,
                trailingLabel = if (formOpen) "Hide" else "+ Invite Visitor",
                onTrailingClick = { formOpen = !formOpen },
                trailingTestTag = "my_visitors_toggle_form_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = UserRole.RESIDENT,
                currentScreen = AppScreen.MyVisitors,
                onNavigate = onNavigate
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "visitor_pass_preview") {
                NivasCharacterGuide(
                    scene = CharacterGuideScene.VISITOR_PASS,
                    compact = true,
                    maxHeight = 114.dp
                )
            }
            item(key = "preapprove_form") {
                NivasRevealContent(visible = formOpen) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Pre-Approve a Guest or Delivery",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Creates a visitor pass for gate security. The gate opens only after status is approved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Visitor Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("preapprove_name_input")
                            )
                            OutlinedTextField(
                                value = purpose,
                                onValueChange = { purpose = it },
                                label = { Text("Purpose (e.g., Family Guest, Parcel)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("preapprove_purpose_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = vehicle,
                                    onValueChange = { vehicle = it },
                                    label = { Text("Vehicle No.") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = {
                                    if (name.isNotBlank()) {
                                        onPreApprove(
                                            name.trim(),
                                            purpose.trim().ifBlank { "Guest Visit" },
                                            vehicle.trim().uppercase(),
                                            phone.trim()
                                        )
                                        name = ""
                                        purpose = ""
                                        vehicle = ""
                                        phone = ""
                                        formOpen = false
                                    }
                                },
                                enabled = name.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("preapprove_submit_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create Visitor Pass")
                            }
                        }
                    }
                }
            }

            when (visitorsState) {
                is UiState.Loading -> item { LoadingBanner("Loading visitors...") }
                is UiState.Error -> item { ErrorBanner(visitorsState.message) }
                is UiState.Success -> {
                    val all = visitorsState.data
                    val waiting = all.filter { it.status == "PENDING" }
                    val others = all.filter { it.status != "PENDING" }

                    if (waiting.isNotEmpty()) {
                        item {
                            Text(
                                text = "Waiting at Gate (${waiting.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        items(waiting, key = { it.id }) { visitor ->
                            VisitorApprovalCard(
                                visitor = visitor,
                                showApproveDeny = true,
                                showGateControls = false,
                                onUpdateStatus = { status -> onUpdateStatus(visitor, status) }
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Recent & Pre-Approved Visitors",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (others.isEmpty()) {
                        item {
                            Text(
                                text = "No recent visitors yet. Tap + Invite to pre-approve a guest.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(others, key = { it.id }) { visitor ->
                            VisitorApprovalCard(
                                visitor = visitor,
                                showApproveDeny = false,
                                showGateControls = false,
                                onUpdateStatus = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewVisitorEntryScreen(
    role: UserRole,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onSaveVisitor: (
        name: String,
        flatNo: String,
        purpose: String,
        vehicleNo: String,
        phone: String,
        notes: String,
        category: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var flatNo by remember { mutableStateOf("Unit-101") }
    var purpose by remember { mutableStateOf("") }
    var vehicleNo by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Visitor") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val categories = listOf("Visitor", "Delivery", "Maid", "Electrician", "Cab")

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            photoBitmap = bitmap
        }
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "New Visitor Entry",
                subtitle = "Log gate arrival & send owner alert",
                onBack = onBack
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = role,
                currentScreen = AppScreen.NewVisitorEntry,
                onNavigate = onNavigate
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NivasInputSurface.copy(alpha = 0.65f))
                            .clickable { cameraLauncher.launch(null) }
                            .testTag("new_visitor_camera_box")
                    ) {
                        val bmp = photoBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Captured visitor photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Capture visitor photo",
                                    tint = NivasPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap to capture visitor photo (Optional)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = "Visitor Type",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.take(3).forEach { cat ->
                            CategoryChip(
                                label = cat,
                                selected = category == cat,
                                onClick = { category = cat },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.drop(3).forEach { cat ->
                            CategoryChip(
                                label = cat,
                                selected = category == cat,
                                onClick = { category = cat },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("new_visitor_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = flatNo,
                            onValueChange = { flatNo = it },
                            label = { Text("Flat No. *") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("new_visitor_flat_input")
                        )
                        OutlinedTextField(
                            value = vehicleNo,
                            onValueChange = { vehicleNo = it },
                            label = { Text("Vehicle No.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("new_visitor_vehicle_input")
                        )
                    }
                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("Purpose of Visit *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("new_visitor_purpose_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("new_visitor_phone_input")
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Gate Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    NivasCharacterGuide(
                        scene = CharacterGuideScene.VISITOR_GATE_ENTRY,
                        compact = true,
                        maxHeight = 110.dp
                    )
                    Text(
                        text = "Saves entry as Pending and alerts Flat ${flatNo.trim().uppercase().ifBlank { "owner" }} before gate entry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (name.isNotBlank() && flatNo.isNotBlank()) {
                                onSaveVisitor(
                                    name.trim(),
                                    flatNo.trim().uppercase(),
                                    purpose.trim().ifBlank { "$category Visit" },
                                    vehicleNo.trim().uppercase(),
                                    phone.trim(),
                                    notes.trim(),
                                    category
                                ) { onBack() }
                            }
                        },
                        enabled = name.isNotBlank() && flatNo.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("new_visitor_submit_button")
                    ) {
                        Text(
                            text = "Send Approval Request",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NivasPrimary else NivasSurfaceContainerLow,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
    }
}

@Composable
fun EntryLogsScreen(
    role: UserRole,
    visitorsState: UiState<List<VisitorEntry>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onUpdateStatus: (VisitorEntry, String) -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Entry Book / Logs",
                subtitle = "Live gate register",
                onBack = onBack,
                trailingLabel = "+ New",
                onTrailingClick = { onNavigate(AppScreen.NewVisitorEntry) },
                trailingTestTag = "entry_logs_new_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = role,
                currentScreen = AppScreen.EntryLogs,
                onNavigate = onNavigate
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NivasSocietySlate.copy(alpha = 0.25f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "PENDING", "IN", "OUT").forEach { key ->
                    CategoryChip(
                        label = key,
                        selected = filter == key,
                        onClick = { filter = key },
                        modifier = Modifier.weight(1f).testTag("logs_filter_$key")
                    )
                }
            }
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                NivasCharacterGuide(
                    scene = CharacterGuideScene.ENTRY_BOOK,
                    compact = true,
                    maxHeight = 108.dp
                )
            }

            when (visitorsState) {
                is UiState.Loading -> LoadingBanner("Loading entry book...")
                is UiState.Error -> ErrorBanner(visitorsState.message)
                is UiState.Success -> {
                    val itemsList = visitorsState.data.filter {
                        filter == "ALL" || it.status.equals(filter, ignoreCase = true)
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(itemsList, key = { it.id }) { visitor ->
                            VisitorApprovalCard(
                                visitor = visitor,
                                showApproveDeny = false,
                                showGateControls = true,
                                onUpdateStatus = { newStatus -> onUpdateStatus(visitor, newStatus) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitorApprovalCard(
    visitor: VisitorEntry,
    showApproveDeny: Boolean,
    showGateControls: Boolean,
    onUpdateStatus: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("visitor_card_${visitor.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NivasSurfaceContainerLow)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = NivasPrimary)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = visitor.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${visitor.category} • Flat ${visitor.flatNo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NivasGateStatusIndicator(status = visitor.status)
                    StatusBadge(text = visitor.status, tone = visitorTone(visitor.status))
                }
            }

            Text(
                text = "Purpose: ${visitor.purpose}",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (visitor.vehicleNo.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(visitor.vehicleNo, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (visitor.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(visitor.phone, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (visitor.timeIn.isNotBlank() || visitor.timeOut.isNotBlank()) {
                Text(
                    text = "In: ${visitor.timeIn.ifBlank { "--" }}   •   Out: ${visitor.timeOut.ifBlank { "--" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showApproveDeny) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onUpdateStatus("APPROVED") },
                        colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("visitor_approve_${visitor.id}")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve")
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus("DENIED") },
                        border = BorderStroke(1.dp, NivasError),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("visitor_deny_${visitor.id}")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = NivasError, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deny", color = NivasError)
                    }
                }
            }

            if (showGateControls && visitor.status in listOf("PENDING", "APPROVED", "PREAPPROVED", "IN")) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (visitor.status == "PENDING") {
                        OutlinedButton(
                            onClick = { onUpdateStatus("APPROVED") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Approve")
                        }
                    }
                    if (visitor.status in listOf("PENDING", "APPROVED", "PREAPPROVED")) {
                        Button(
                            onClick = { onUpdateStatus("IN") },
                            colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Mark IN")
                        }
                    }
                    if (visitor.status == "IN") {
                        Button(
                            onClick = { onUpdateStatus("OUT") },
                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Mark OUT")
                        }
                    }
                }
            }
        }
    }
}
