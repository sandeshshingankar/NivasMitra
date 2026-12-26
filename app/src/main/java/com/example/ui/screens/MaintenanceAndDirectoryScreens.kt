package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppScreen
import com.example.data.MaintenanceBill
import com.example.data.ResidentFlat
import com.example.data.SecurityGuard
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
import com.example.ui.theme.NivasError
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSuccess
import com.example.ui.theme.NivasSurfaceContainerLow

private fun dialPhone(context: android.content.Context, phone: String) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    if (clean.isNotEmpty()) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        context.startActivity(intent)
    }
}

@Composable
fun MyMaintenanceScreen(
    flatNo: String,
    billsState: UiState<List<MaintenanceBill>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onPayBill: (MaintenanceBill) -> Unit
) {
    var pendingPayBill by remember { mutableStateOf<MaintenanceBill?>(null) }
    var receiptBill by remember { mutableStateOf<MaintenanceBill?>(null) }

    pendingPayBill?.let { bill ->
        AlertDialog(
            onDismissRequest = { pendingPayBill = null },
            title = { Text("Review Maintenance Payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Flat: ${bill.flatNo}")
                    Text("Billing Month: ${bill.monthLabel}")
                    Text("Maintenance Amount: ₹${bill.amount}")
                    if (bill.fine > 0) {
                        Text("Late Fee / Fine: ₹${bill.fine}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "Total Due: ₹${bill.amount + bill.fine}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NivasPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Prototype note: confirming records PAID status and generates a receipt reference in your society workspace without charging a bank account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPayBill(bill)
                        pendingPayBill = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                    modifier = Modifier.testTag("confirm_pay_bill_button")
                ) { Text("Confirm ₹${bill.amount + bill.fine}") }
            },
            dismissButton = {
                TextButton(onClick = { pendingPayBill = null }) { Text("Cancel") }
            }
        )
    }

    receiptBill?.let { bill ->
        AlertDialog(
            onDismissRequest = { receiptBill = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NivasSuccess)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Payment Receipt")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Receipt No: ${bill.receiptNo.ifBlank { "DH-${bill.monthLabel}" }}", fontWeight = FontWeight.Bold)
                    Text("Flat: ${bill.flatNo}")
                    Text("Billing Month: ${bill.monthLabel}")
                    Text("Amount Paid: ₹${bill.amount + bill.fine}")
                    Text("Status: PAID")
                }
            },
            confirmButton = {
                TextButton(onClick = { receiptBill = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "My Maintenance & Bills",
                subtitle = "Flat $flatNo",
                onBack = onBack
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = UserRole.RESIDENT,
                currentScreen = AppScreen.MyMaintenance,
                onNavigate = onNavigate
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (billsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading bills...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(billsState.message) }
            is UiState.Success -> {
                val bills = billsState.data
                val overdueTotal = bills.filter { it.status != "PAID" }.sumOf { it.amount + it.fine }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "maintenance_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.MAINTENANCE_BILL,
                            compact = true,
                            maxHeight = 118.dp
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (overdueTotal > 0) NivasError else NivasSuccess,
                            contentColor = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (overdueTotal > 0) "Total Dues Pending" else "All Bills Paid",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "₹$overdueTotal",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                                Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(36.dp))
                            }
                        }
                    }

                    items(bills, key = { it.id }) { bill ->
                        val isPaid = bill.status.equals("PAID", ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().testTag("bill_card_${bill.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = bill.monthLabel,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Due: ${bill.dueDate} • Flat ${bill.flatNo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(
                                        text = bill.status,
                                        tone = if (isPaid) BadgeTone.SUCCESS else BadgeTone.ERROR
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "₹${bill.amount}${if (bill.fine > 0) " + ₹${bill.fine} fine" else ""}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NivasPrimary
                                    )
                                    if (isPaid) {
                                        OutlinedButton(
                                            onClick = { receiptBill = bill },
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("bill_receipt_${bill.id}")
                                        ) {
                                            Text("View Receipt")
                                        }
                                    } else {
                                        Button(
                                            onClick = { pendingPayBill = bill },
                                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("bill_pay_${bill.id}")
                                        ) {
                                            Text("Review Payment")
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
}

@Composable
fun UserManagementScreen(
    role: UserRole,
    residentsState: UiState<List<ResidentFlat>>,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onAddFlat: (
        flatNo: String,
        ownerName: String,
        phone: String,
        floor: String,
        vehicles: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var flatNo by remember { mutableStateOf("") }
        var owner by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var floor by remember { mutableStateOf("1st Floor") }
        var vehicles by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Flat / Resident") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = flatNo, onValueChange = { flatNo = it }, label = { Text("Flat No.") }, singleLine = true)
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = floor, onValueChange = { floor = it }, label = { Text("Floor") }, singleLine = true)
                    OutlinedTextField(value = vehicles, onValueChange = { vehicles = it }, label = { Text("Vehicle Numbers") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (flatNo.isNotBlank() && owner.isNotBlank()) {
                            onAddFlat(flatNo.trim().uppercase(), owner.trim(), phone.trim(), floor.trim(), vehicles.trim().uppercase()) {
                                showAddDialog = false
                            }
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Flats & Residents",
                subtitle = "Directory & vehicle records",
                onBack = onBack,
                trailingLabel = if (role == UserRole.ADMIN) "+ Flat" else null,
                onTrailingClick = if (role == UserRole.ADMIN) ({ showAddDialog = true }) else null,
                trailingTestTag = "add_flat_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = role,
                currentScreen = AppScreen.UserManagement,
                onNavigate = onNavigate
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search flat, owner, or vehicle no.") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("flats_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            NivasCharacterGuide(
                scene = CharacterGuideScene.DIRECTORY_FLATS,
                compact = true,
                maxHeight = 110.dp
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (residentsState) {
                is UiState.Loading -> LoadingBanner("Loading flats...")
                is UiState.Error -> ErrorBanner(residentsState.message)
                is UiState.Success -> {
                    val q = query.trim().lowercase()
                    val filtered = residentsState.data.filter {
                        q.isEmpty() ||
                            it.flatNo.lowercase().contains(q) ||
                            it.ownerName.lowercase().contains(q) ||
                            it.vehicleNumbers.lowercase().contains(q)
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { flat ->
                            Surface(
                                onClick = { onNavigate(AppScreen.ResidentProfile(flat.id)) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth().testTag("flat_card_${flat.id}")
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
                                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = NivasPrimary)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${flat.flatNo} • ${flat.ownerName}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "${flat.floor} • ${flat.vehicleNumbers.ifBlank { flat.vehiclesSummary }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open flat profile")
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
fun ResidentProfileScreen(
    flat: ResidentFlat?,
    onBack: () -> Unit,
    onSaveProfile: (ResidentFlat) -> Unit
) {
    val context = LocalContext.current
    var showEdit by remember { mutableStateOf(false) }

    if (flat == null) {
        Scaffold(topBar = { NivasTopBar(title = "Resident Profile", onBack = onBack) }) { padding ->
            Box(Modifier.padding(padding)) { ErrorBanner("Resident profile not found.") }
        }
        return
    }

    if (showEdit) {
        var owner by remember { mutableStateOf(flat.ownerName) }
        var phone by remember { mutableStateOf(flat.phone) }
        var vehicles by remember { mutableStateOf(flat.vehicleNumbers) }
        var pets by remember { mutableStateOf(flat.pets) }
        var emergency by remember { mutableStateOf(flat.emergencyContact) }

        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit Flat ${flat.flatNo}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = vehicles, onValueChange = { vehicles = it }, label = { Text("Vehicle Numbers") }, singleLine = true)
                    OutlinedTextField(value = pets, onValueChange = { pets = it }, label = { Text("Pets") }, singleLine = true)
                    OutlinedTextField(value = emergency, onValueChange = { emergency = it }, label = { Text("Emergency Contact") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(
                            flat.copy(
                                ownerName = owner.trim(),
                                phone = phone.trim(),
                                vehicleNumbers = vehicles.trim().uppercase(),
                                pets = pets.trim(),
                                emergencyContact = emergency.trim()
                            )
                        )
                        showEdit = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Flat ${flat.flatNo}",
                subtitle = flat.occupancy,
                onBack = onBack,
                trailingIcon = Icons.Filled.Edit,
                trailingContentDescription = "Edit resident profile",
                onTrailingClick = { showEdit = true },
                trailingTestTag = "edit_resident_button"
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NivasCharacterGuide(
                scene = CharacterGuideScene.RESIDENT_PROFILE,
                compact = true,
                maxHeight = 112.dp
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(NivasSurfaceContainerLow)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Generic avatar for ${flat.ownerName}",
                            tint = NivasPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = flat.ownerName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${flat.flatNo} • ${flat.floor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusBadge(
                            text = flat.maintenanceStatus,
                            tone = if (flat.maintenanceStatus.contains("Overdue", true)) BadgeTone.ERROR else BadgeTone.SUCCESS
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileRow("Phone", flat.phone)
                    HorizontalDivider()
                    ProfileRow("Vehicles", flat.vehiclesSummary.ifBlank { "None" })
                    ProfileRow("Vehicle Numbers", flat.vehicleNumbers.ifBlank { "Not registered" })
                    HorizontalDivider()
                    ProfileRow("Family Members", "${flat.familyMembers}")
                    ProfileRow("Pets", flat.pets.ifBlank { "None" })
                    HorizontalDivider()
                    ProfileRow("Emergency Contact", flat.emergencyContact.ifBlank { "Not listed" })
                }
            }

            Button(
                onClick = { dialPhone(context, flat.phone) },
                colors = ButtonDefaults.buttonColors(containerColor = NivasSuccess),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("call_resident_button")
            ) {
                Icon(Icons.Filled.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call ${flat.ownerName}")
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun GuardRosterScreen(
    guardsState: UiState<List<SecurityGuard>>,
    onBack: () -> Unit,
    onSaveGuard: (
        existingId: String?,
        name: String,
        phone: String,
        agency: String,
        altPhone: String,
        shift: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteGuard: (SecurityGuard) -> Unit
) {
    val context = LocalContext.current
    var editingGuard by remember { mutableStateOf<SecurityGuard?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<SecurityGuard?>(null) }

    if (showAddDialog || editingGuard != null) {
        val current = editingGuard
        var name by remember(current) { mutableStateOf(current?.name ?: "") }
        var phone by remember(current) { mutableStateOf(current?.phone ?: "") }
        var agency by remember(current) { mutableStateOf(current?.agency ?: "from Demo Security Services") }
        var altPhone by remember(current) { mutableStateOf(current?.altPhone ?: "") }
        var shift by remember(current) { mutableStateOf(current?.shift ?: "Day Shift") }

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingGuard = null
            },
            title = { Text(if (current == null) "Add Security Guard" else "Edit Guard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = agency, onValueChange = { agency = it }, label = { Text("Agency") }, singleLine = true)
                    OutlinedTextField(value = altPhone, onValueChange = { altPhone = it }, label = { Text("Alt Phone") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Day Shift", "Night Shift").forEach { option ->
                            Surface(
                                onClick = { shift = option },
                                shape = RoundedCornerShape(10.dp),
                                color = if (shift == option) NivasPrimary else NivasSurfaceContainerLow,
                                contentColor = if (shift == option) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(option, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onSaveGuard(current?.id, name.trim(), phone.trim(), agency.trim(), altPhone.trim(), shift) {
                                showAddDialog = false
                                editingGuard = null
                            }
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingGuard = null }) { Text("Cancel") }
            }
        )
    }

    confirmDelete?.let { guard ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Remove Guard?") },
            text = { Text("Remove ${guard.name} from the security roster?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGuard(guard)
                        confirmDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NivasError)
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Security Guard Roster",
                subtitle = "Active shifts & agency contacts",
                onBack = onBack,
                trailingLabel = "+ Add",
                onTrailingClick = { showAddDialog = true },
                trailingTestTag = "add_guard_button"
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        when (guardsState) {
            is UiState.Loading -> Box(Modifier.padding(padding)) { LoadingBanner("Loading roster...") }
            is UiState.Error -> Box(Modifier.padding(padding)) { ErrorBanner(guardsState.message) }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "guard_roster_preview") {
                        NivasCharacterGuide(
                            scene = CharacterGuideScene.GUARD_ROSTER,
                            compact = true,
                            maxHeight = 114.dp
                        )
                    }
                    items(guardsState.data, key = { it.id }) { guard ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().testTag("guard_card_${guard.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NivasSurfaceContainerLow)
                                    ) {
                                        Icon(Icons.Filled.Badge, contentDescription = null, tint = NivasPrimary)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(guard.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(guard.agency, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusBadge(
                                        text = guard.shift,
                                        tone = if (guard.shift.contains("Night", true)) BadgeTone.INFO else BadgeTone.SUCCESS
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Phone: ${guard.phone}", style = MaterialTheme.typography.bodySmall)
                                    Row {
                                        IconButton(onClick = { dialPhone(context, guard.phone) }) {
                                            Icon(Icons.Filled.Call, contentDescription = "Call ${guard.name}", tint = NivasSuccess)
                                        }
                                        IconButton(onClick = { editingGuard = guard }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit ${guard.name}", tint = NivasPrimary)
                                        }
                                        IconButton(onClick = { confirmDelete = guard }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Remove ${guard.name}", tint = NivasError)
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
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 390, heightDp = 820, name = "Maintenance Bills")
@Composable
private fun MyMaintenancePreview() {
    com.example.ui.theme.NivasMitraTheme {
        MyMaintenanceScreen(
            flatNo = "Unit-101",
            billsState = UiState.Success(
                listOf(
                    MaintenanceBill(
                        id = "demo-bill",
                        flatNo = "Unit-101",
                        monthLabel = "January 2027",
                        amount = 3200,
                        fine = 0,
                        dueDate = "10 Jan 2027",
                        status = "DUE",
                        receiptNo = ""
                    )
                )
            ),
            onBack = {},
            onNavigate = {},
            onPayBill = {}
        )
    }
}

