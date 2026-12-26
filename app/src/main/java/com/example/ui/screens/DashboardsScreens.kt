package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppScreen
import com.example.data.SocietyInfo
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.FloatingAssistantButton
import com.example.ui.components.NivasBottomBar
import com.example.ui.components.NivasMenuCard
import com.example.ui.components.NivasTopBar
import com.example.ui.components.SocietyLogo
import com.example.ui.components.StatusBadge
import com.example.ui.motion.CharacterGuideScene
import com.example.ui.motion.NivasCharacterGuide
import com.example.ui.motion.TourStep
import com.example.ui.theme.NivasNavyBar
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSurfaceContainerLow
import com.example.ui.theme.NivasWarningContainer

@Composable
private fun RoleSwitcherDialog(
    currentRole: UserRole,
    onDismiss: () -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onChangeSociety: () -> Unit,
    onSignOut: () -> Unit
) {
    var confirmSignOut by remember { mutableStateOf(false) }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sign Out of NivasMitra?") },
            text = {
                Text("You can sign back in with Google at any time. Your society records remain safely saved.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmSignOut = false
                        onDismiss()
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text("Stay Signed In") }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Switch Portal or Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Preview another role in this society:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                UserRole.entries.forEach { role ->
                    Surface(
                        onClick = {
                            onSelectRole(role)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (role == currentRole) MaterialTheme.colorScheme.primaryContainer else NivasSurfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("switch_role_${role.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${role.label} Portal",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            if (role == currentRole) {
                                StatusBadge(text = "CURRENT", tone = BadgeTone.INFO)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onChangeSociety()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dialog_change_society_button")
                ) {
                    Text("Change Society")
                }
                TextButton(
                    onClick = { confirmSignOut = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dialog_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun OwnerDashboardScreen(
    society: SocietyInfo,
    profile: UserProfile?,
    pendingVisitorsCount: Int,
    overdueBillsCount: Int,
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onCompleteTour: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onChangeSociety: () -> Unit,
    onSignOut: () -> Unit
) {
    var showSwitchDialog by remember { mutableStateOf(false) }

    if (showSwitchDialog) {
        RoleSwitcherDialog(
            currentRole = UserRole.RESIDENT,
            onDismiss = { showSwitchDialog = false },
            onSelectRole = onSwitchRole,
            onChangeSociety = onChangeSociety,
            onSignOut = onSignOut
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Flat Owner Portal",
                subtitle = "${society.shortName} • Flat ${profile?.flatNo ?: "Unit-101"}",
                trailingIcon = Icons.Filled.SwapHoriz,
                trailingContentDescription = "Switch role or sign out",
                onTrailingClick = { showSwitchDialog = true },
                trailingTestTag = "owner_switch_role_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = UserRole.RESIDENT,
                currentScreen = AppScreen.OwnerDashboard,
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingAssistantButton(onClick = { onNavigate(AppScreen.AiAssistant) })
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
            DashboardHeroCard(
                society = society,
                greeting = "Hello, ${profile?.displayName ?: "Alex Sample"}",
                badgeText = "Flat ${profile?.flatNo ?: "Unit-101"}",
                showGenericAvatar = true
            )

            if (pendingVisitorsCount > 0 || overdueBillsCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (pendingVisitorsCount > 0) {
                        QuickAlertCard(
                            title = "$pendingVisitorsCount Waiting",
                            subtitle = "At Main Gate",
                            tone = BadgeTone.WARNING,
                            onClick = { onNavigate(AppScreen.MyVisitors) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (overdueBillsCount > 0) {
                        QuickAlertCard(
                            title = "$overdueBillsCount Overdue",
                            subtitle = "Maintenance Bill",
                            tone = BadgeTone.ERROR,
                            onClick = { onNavigate(AppScreen.MyMaintenance) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            NivasCharacterGuide(
                scene = CharacterGuideScene.RESIDENT_DASHBOARD,
                compact = true,
                skippable = tourStep == TourStep.DASHBOARD,
                onSkip = onSkipTour,
                maxHeight = 122.dp
            )

            NivasMenuCard(
                icon = Icons.Filled.PersonAdd,
                title = "Invite Visitor",
                subtitle = "Opens visitor pass form & gate approvals",
                badgeText = if (pendingVisitorsCount > 0) "$pendingVisitorsCount WAITING" else null,
                testTag = "owner_menu_visitors",
                tourHighlight = tourStep == TourStep.DASHBOARD,
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.MyVisitors)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.ReceiptLong,
                title = "View Maintenance Bill",
                subtitle = "Check bill status, review payment & receipts",
                badgeText = if (overdueBillsCount > 0) "DUE" else null,
                testTag = "owner_menu_bills",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.MyMaintenance)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Campaign,
                title = "Read Notices & Circulars",
                subtitle = "AGM alerts, water tank cleaning & updates",
                testTag = "owner_menu_notices",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.Notices)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.ReportProblem,
                title = "Raise a Complaint",
                subtitle = "Opens form sent to Society Committee",
                testTag = "owner_menu_complaints",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.Complaints)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.EventAvailable,
                title = "Check Availability",
                subtitle = "Browse clubhouse hall, lawn & terrace slots",
                testTag = "owner_menu_amenities",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.AmenityBooking)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Gavel,
                title = "View Fines & Rules",
                subtitle = "Parking compliance & society dues",
                testTag = "owner_menu_fines",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.FineManagement)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Call,
                title = "Emergency Contacts",
                subtitle = "One-tap dial gate, manager & helplines",
                testTag = "owner_menu_emergency",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.EmergencyContacts)
                }
            )
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun GuardDashboardScreen(
    society: SocietyInfo,
    profile: UserProfile?,
    insideCount: Int,
    pendingCount: Int,
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onCompleteTour: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onChangeSociety: () -> Unit,
    onSignOut: () -> Unit
) {
    var showSwitchDialog by remember { mutableStateOf(false) }

    if (showSwitchDialog) {
        RoleSwitcherDialog(
            currentRole = UserRole.GUARD,
            onDismiss = { showSwitchDialog = false },
            onSelectRole = onSwitchRole,
            onChangeSociety = onChangeSociety,
            onSignOut = onSignOut
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Security Guard Portal",
                subtitle = society.shortName,
                trailingIcon = Icons.Filled.SwapHoriz,
                trailingContentDescription = "Switch role or sign out",
                onTrailingClick = { showSwitchDialog = true },
                trailingTestTag = "guard_switch_role_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = UserRole.GUARD,
                currentScreen = AppScreen.GuardDashboard,
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingAssistantButton(onClick = { onNavigate(AppScreen.AiAssistant) })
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
            DashboardHeroCard(
                society = society,
                greeting = "Main Gate Desk",
                badgeText = "On Duty",
                showGenericAvatar = false
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAlertCard(
                    title = "$insideCount Inside",
                    subtitle = "Active Visitors",
                    tone = BadgeTone.SUCCESS,
                    onClick = { onNavigate(AppScreen.EntryLogs) },
                    modifier = Modifier.weight(1f)
                )
                QuickAlertCard(
                    title = "$pendingCount Pending",
                    subtitle = "Owner Approval",
                    tone = BadgeTone.WARNING,
                    onClick = { onNavigate(AppScreen.EntryLogs) },
                    modifier = Modifier.weight(1f)
                )
            }

            NivasCharacterGuide(
                scene = CharacterGuideScene.GUARD_DASHBOARD,
                compact = true,
                skippable = tourStep == TourStep.DASHBOARD,
                onSkip = onSkipTour,
                maxHeight = 122.dp
            )

            Button(
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.NewVisitorEntry)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("guard_new_visitor_cta")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Log New Visitor Entry",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            NivasMenuCard(
                icon = Icons.Filled.History,
                title = "Open Entry Book",
                subtitle = "Mark visitors IN/OUT & verify approvals",
                testTag = "guard_menu_logs",
                tourHighlight = tourStep == TourStep.DASHBOARD,
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.EntryLogs)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Apartment,
                title = "Resident Directory & Flats",
                subtitle = "Verify vehicle numbers & owner phones",
                testTag = "guard_menu_directory",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.UserManagement)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Campaign,
                title = "Society Notices",
                subtitle = "Parking drives & gate instructions",
                testTag = "guard_menu_notices",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.Notices)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Call,
                title = "Emergency Contacts",
                subtitle = "Quick dial police, ambulance & manager",
                testTag = "guard_menu_emergency",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.EmergencyContacts)
                }
            )
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun AdminDashboardScreen(
    society: SocietyInfo,
    flatsCount: Int,
    guardsCount: Int,
    openComplaintsCount: Int,
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onCompleteTour: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onChangeSociety: () -> Unit,
    onSignOut: () -> Unit
) {
    var showSwitchDialog by remember { mutableStateOf(false) }

    if (showSwitchDialog) {
        RoleSwitcherDialog(
            currentRole = UserRole.ADMIN,
            onDismiss = { showSwitchDialog = false },
            onSelectRole = onSwitchRole,
            onChangeSociety = onChangeSociety,
            onSignOut = onSignOut
        )
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Admin Dashboard",
                subtitle = "${society.shortName} • Committee",
                trailingIcon = Icons.Filled.SwapHoriz,
                trailingContentDescription = "Switch role or sign out",
                onTrailingClick = { showSwitchDialog = true },
                trailingTestTag = "admin_switch_role_button"
            )
        },
        bottomBar = {
            NivasBottomBar(
                role = UserRole.ADMIN,
                currentScreen = AppScreen.AdminDashboard,
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingAssistantButton(onClick = { onNavigate(AppScreen.AiAssistant) })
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
            DashboardHeroCard(
                society = society,
                greeting = "Committee Overview",
                badgeText = "$flatsCount Flats",
                showGenericAvatar = false
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAlertCard(
                    title = "$guardsCount Guards",
                    subtitle = "Active Roster",
                    tone = BadgeTone.INFO,
                    onClick = { onNavigate(AppScreen.GuardRoster) },
                    modifier = Modifier.weight(1f)
                )
                QuickAlertCard(
                    title = "$openComplaintsCount Open",
                    subtitle = "Complaints",
                    tone = BadgeTone.WARNING,
                    onClick = { onNavigate(AppScreen.Complaints) },
                    modifier = Modifier.weight(1f)
                )
            }

            NivasCharacterGuide(
                scene = CharacterGuideScene.ADMIN_DASHBOARD,
                compact = true,
                skippable = tourStep == TourStep.DASHBOARD,
                onSkip = onSkipTour,
                maxHeight = 122.dp
            )

            NivasMenuCard(
                icon = Icons.Filled.Apartment,
                title = "Manage Flats & Residents",
                subtitle = "Directory, resident profiles & vehicle records",
                testTag = "admin_menu_users",
                tourHighlight = tourStep == TourStep.DASHBOARD,
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.UserManagement)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Badge,
                title = "Manage Guard Roster",
                subtitle = "Update shifts, agencies & contact details",
                testTag = "admin_menu_guards",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.GuardRoster)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.History,
                title = "Audit Entry Book",
                subtitle = "Review live IN/OUT records across gates",
                testTag = "admin_menu_visitors",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.EntryLogs)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.ReportProblem,
                title = "Manage Complaints",
                subtitle = "Track & resolve wing maintenance issues",
                testTag = "admin_menu_complaints",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.Complaints)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Campaign,
                title = "Publish Notices",
                subtitle = "Send circulars & pin priority alerts",
                testTag = "admin_menu_notices",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.Notices)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.EventAvailable,
                title = "Review Bookings",
                subtitle = "Approve or decline clubhouse reservations",
                testTag = "admin_menu_amenities",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.AmenityBooking)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Gavel,
                title = "Manage Fines",
                subtitle = "Issue & settle society compliance fines",
                testTag = "admin_menu_fines",
                onClick = {
                    if (tourStep == TourStep.DASHBOARD) onCompleteTour()
                    onNavigate(AppScreen.FineManagement)
                }
            )
            NivasMenuCard(
                icon = Icons.Filled.Videocam,
                title = "Security Cameras",
                subtitle = "Live CCTV feed integration (not connected)",
                badgeText = "Pending setup",
                enabled = false,
                testTag = "admin_menu_cameras",
                onClick = {}
            )
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
private fun DashboardHeroCard(
    society: SocietyInfo,
    greeting: String,
    badgeText: String,
    showGenericAvatar: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NivasNavyBar,
        contentColor = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showGenericAvatar) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Resident avatar",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else {
                SocietyLogo(societyId = society.id, size = 56.dp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = society.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusBadge(text = badgeText, tone = BadgeTone.INFO)
            }
        }
    }
}

@Composable
private fun QuickAlertCard(
    title: String,
    subtitle: String,
    tone: BadgeTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.heightIn(min = 68.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatusBadge(text = title, tone = tone)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 390, heightDp = 820, name = "Resident Dashboard")
@Composable
private fun OwnerDashboardPreview() {
    com.example.ui.theme.NivasMitraTheme {
        OwnerDashboardScreen(
            society = com.example.data.AvailableSocieties.first(),
            profile = null,
            pendingVisitorsCount = 1,
            overdueBillsCount = 1,
            onNavigate = {},
            onSwitchRole = {},
            onChangeSociety = {},
            onSignOut = {}
        )
    }
}

