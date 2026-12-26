package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppScreen
import com.example.data.SocietyRepository
import com.example.data.UiState
import com.example.data.UserRole
import com.example.data.attemptAutoSignIn
import com.example.data.configureAppCheck
import com.example.data.findSociety
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutUser
import com.example.ui.NivasMitraViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AmenityBookingScreen
import com.example.ui.screens.ComplaintsScreen
import com.example.ui.screens.EntryLogsScreen
import com.example.ui.screens.FindSocietyScreen
import com.example.ui.screens.FineManagementScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.GuardDashboardScreen
import com.example.ui.screens.GuardRosterScreen
import com.example.ui.screens.MyMaintenanceScreen
import com.example.ui.screens.MyVisitorsScreen
import com.example.ui.screens.NewVisitorEntryScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.ResidentProfileScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.SignUpScreen
import com.example.ui.screens.UserManagementScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.motion.NivasScreenTransition
import com.example.ui.motion.TourStep
import com.example.ui.screens.EmergencyContactsScreen
import com.example.ui.theme.NivasMitraTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            NivasMitraTheme {
                NivasMitraApp()
            }
        }
    }
}

private fun dashboardForRole(role: UserRole): AppScreen = when (role) {
    UserRole.RESIDENT -> AppScreen.OwnerDashboard
    UserRole.GUARD -> AppScreen.GuardDashboard
    UserRole.ADMIN -> AppScreen.AdminDashboard
}

@Composable
private fun NivasMitraApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var selectedSocietyId by remember { mutableStateOf("demo-heights") }
    var pendingRole by remember { mutableStateOf(UserRole.RESIDENT) }
    var pendingFlatNo by remember { mutableStateOf("Unit-101") }
    var pendingDisplayName by remember { mutableStateOf("Alex Sample") }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var hasPlayedWelcomeIntro by remember { mutableStateOf(false) }
    var authIsForward by remember { mutableStateOf(true) }
    val tourPrefs = remember { context.getSharedPreferences("nivas_tour_prefs", Context.MODE_PRIVATE) }
    var tourStep by remember {
        mutableStateOf(
            if (tourPrefs.getBoolean("tour_completed", false)) TourStep.DONE else TourStep.WELCOME
        )
    }

    val skipOrFinishTour: () -> Unit = {
        tourStep = TourStep.DONE
        tourPrefs.edit().putBoolean("tour_completed", true).apply()
    }
    val replayAuthTour: () -> Unit = {
        tourPrefs.edit().putBoolean("tour_completed", false).apply()
        tourStep = TourStep.WELCOME
    }
    val replayDashboardTour: () -> Unit = {
        tourStep = TourStep.DASHBOARD
    }

    val authBackstack = remember { mutableStateListOf<AppScreen>(AppScreen.Welcome) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val user = currentUser
    if (user == null) {
        val currentAuthScreen = authBackstack.lastOrNull() ?: AppScreen.Welcome

        BackHandler(enabled = authBackstack.size > 1) {
            authIsForward = false
            authBackstack.removeAt(authBackstack.lastIndex)
        }

        val triggerGoogleSignIn: () -> Unit = {
            if (!isSigningIn) {
                isSigningIn = true
                authError = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isSigningIn = false
                        if (tourStep != TourStep.DONE) {
                            tourStep = TourStep.DASHBOARD
                        }
                        currentUser = Firebase.auth.currentUser
                    },
                    onAuthError = { message ->
                        isSigningIn = false
                        authError = message
                    },
                    onAuthCancelled = {
                        isSigningIn = false
                    },
                    scope = scope
                )
            }
        }

        val pushAuth: (AppScreen) -> Unit = { next ->
            authIsForward = true
            authBackstack.add(next)
        }
        val popAuth: () -> Unit = {
            if (authBackstack.size > 1) {
                authIsForward = false
                authBackstack.removeAt(authBackstack.lastIndex)
            }
        }

        NivasScreenTransition(
            targetState = currentAuthScreen,
            isForward = authIsForward
        ) { screen ->
            when (screen) {
                AppScreen.FindSociety -> FindSocietyScreen(
                    tourStep = tourStep,
                    onSkipTour = skipOrFinishTour,
                    onReplayTour = replayAuthTour,
                    onBack = popAuth,
                    onSelectSociety = { society ->
                        selectedSocietyId = society.id
                        if (tourStep == TourStep.SELECT_SOCIETY || tourStep == TourStep.WELCOME) {
                            tourStep = TourStep.SIGN_IN
                        }
                        pushAuth(AppScreen.SignIn)
                    }
                )
                AppScreen.SignIn -> SignInScreen(
                    society = findSociety(selectedSocietyId),
                    selectedRole = pendingRole,
                    flatNo = pendingFlatNo,
                    isAuthenticated = false,
                    isSigningIn = isSigningIn,
                    authError = authError,
                    tourStep = tourStep,
                    onSkipTour = skipOrFinishTour,
                    onReplayTour = replayAuthTour,
                    onBack = popAuth,
                    onChangeSociety = { pushAuth(AppScreen.FindSociety) },
                    onRoleSelected = { pendingRole = it },
                    onFlatNoChange = { pendingFlatNo = it },
                    onGoogleSignIn = triggerGoogleSignIn,
                    onEnterPortal = triggerGoogleSignIn,
                    onNavigateSignUp = { pushAuth(AppScreen.SignUp) },
                    onNavigateForgotPassword = { pushAuth(AppScreen.ForgotPassword) }
                )
                AppScreen.SignUp -> SignUpScreen(
                    society = findSociety(selectedSocietyId),
                    isSigningIn = isSigningIn,
                    onBack = popAuth,
                    onGoogleSignInWithProfile = { name, flat, role ->
                        if (name.isNotBlank()) pendingDisplayName = name
                        if (flat.isNotBlank()) pendingFlatNo = flat
                        pendingRole = role
                        triggerGoogleSignIn()
                    }
                )
                AppScreen.ForgotPassword -> ForgotPasswordScreen(
                    society = findSociety(selectedSocietyId),
                    onBack = popAuth
                )
                else -> WelcomeScreen(
                    isSigningIn = isSigningIn,
                    authError = authError,
                    playIntroOrbit = !hasPlayedWelcomeIntro,
                    onIntroOrbitFinished = { hasPlayedWelcomeIntro = true },
                    tourStep = tourStep,
                    onSkipTour = skipOrFinishTour,
                    onReplayTour = replayAuthTour,
                    onFindSociety = {
                        if (tourStep == TourStep.WELCOME) {
                            tourStep = TourStep.SELECT_SOCIETY
                        }
                        pushAuth(AppScreen.FindSociety)
                    },
                    onContinueWithGoogle = triggerGoogleSignIn
                )
            }
        }
    } else {
        key(user.uid) {
            val viewModel: NivasMitraViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        NivasMitraViewModel(
                            repository = SocietyRepository(context.applicationContext),
                            initialSocietyId = selectedSocietyId,
                            initialRole = pendingRole,
                            initialDisplayName = user.displayName?.takeIf { it.isNotBlank() } ?: pendingDisplayName,
                            initialFlatNo = pendingFlatNo
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = viewModel,
                tourStep = tourStep,
                onSkipTour = skipOrFinishTour,
                onReplayTour = replayDashboardTour,
                onCompleteTour = skipOrFinishTour,
                onSignOut = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = {
                            authBackstack.clear()
                            authBackstack.add(AppScreen.Welcome)
                            currentUser = null
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    viewModel: NivasMitraViewModel,
    tourStep: TourStep,
    onSkipTour: () -> Unit,
    onReplayTour: () -> Unit,
    onCompleteTour: () -> Unit,
    onSignOut: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val visitorsState by viewModel.visitorsState.collectAsStateWithLifecycle()
    val billsState by viewModel.billsState.collectAsStateWithLifecycle()
    val residentsState by viewModel.residentsState.collectAsStateWithLifecycle()
    val guardsState by viewModel.guardsState.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val complaintsState by viewModel.complaintsState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val finesState by viewModel.finesState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val selectedSocietyId by viewModel.selectedSocietyId.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val backstack = remember { mutableStateListOf<AppScreen>(dashboardForRole(activeRole)) }
    var isForwardNavigation by remember { mutableStateOf(true) }
    val currentScreen = backstack.lastOrNull() ?: dashboardForRole(activeRole)

    val profile = (profileState as? UiState.Success)?.data
    val society = findSociety(selectedSocietyId)
    val userFlatNo = profile?.flatNo?.ifBlank { "Unit-101" } ?: "Unit-101"

    val visitors = (visitorsState as? UiState.Success)?.data.orEmpty()
    val bills = (billsState as? UiState.Success)?.data.orEmpty()
    val residents = (residentsState as? UiState.Success)?.data.orEmpty()
    val guards = (guardsState as? UiState.Success)?.data.orEmpty()
    val complaints = (complaintsState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val navigateTo: (AppScreen) -> Unit = { target ->
        if (target != currentScreen) {
            val isHomeTarget = target in listOf(
                AppScreen.OwnerDashboard,
                AppScreen.GuardDashboard,
                AppScreen.AdminDashboard
            )
            isForwardNavigation = !isHomeTarget
            if (isHomeTarget) {
                backstack.clear()
                backstack.add(target)
            } else {
                backstack.add(target)
            }
        }
    }

    val popBack: () -> Unit = {
        if (backstack.size > 1) {
            isForwardNavigation = false
            backstack.removeAt(backstack.lastIndex)
        }
    }

    val switchRole: (UserRole) -> Unit = { newRole ->
        isForwardNavigation = true
        viewModel.selectSocietyAndRole(selectedSocietyId, newRole)
        backstack.clear()
        backstack.add(dashboardForRole(newRole))
    }

    BackHandler(enabled = backstack.size > 1) {
        popBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = outerPadding.calculateBottomPadding())
        ) {
            NivasScreenTransition(
                targetState = currentScreen,
                isForward = isForwardNavigation
            ) { screen ->
                when (screen) {
                AppScreen.FindSociety -> FindSocietyScreen(
                    onBack = popBack,
                    onSelectSociety = { info ->
                        viewModel.selectSocietyAndRole(info.id, activeRole)
                        viewModel.showMessage("Switched to ${info.shortName}")
                        popBack()
                    }
                )
                AppScreen.OwnerDashboard -> OwnerDashboardScreen(
                    society = society,
                    profile = profile,
                    pendingVisitorsCount = visitors.count { it.status == "PENDING" },
                    overdueBillsCount = bills.count { it.status != "PAID" },
                    tourStep = tourStep,
                    onSkipTour = onSkipTour,
                    onReplayTour = onReplayTour,
                    onCompleteTour = onCompleteTour,
                    onNavigate = navigateTo,
                    onSwitchRole = switchRole,
                    onChangeSociety = { navigateTo(AppScreen.FindSociety) },
                    onSignOut = onSignOut
                )
                AppScreen.GuardDashboard -> GuardDashboardScreen(
                    society = society,
                    profile = profile,
                    insideCount = visitors.count { it.status == "IN" },
                    pendingCount = visitors.count { it.status == "PENDING" },
                    tourStep = tourStep,
                    onSkipTour = onSkipTour,
                    onReplayTour = onReplayTour,
                    onCompleteTour = onCompleteTour,
                    onNavigate = navigateTo,
                    onSwitchRole = switchRole,
                    onChangeSociety = { navigateTo(AppScreen.FindSociety) },
                    onSignOut = onSignOut
                )
                AppScreen.AdminDashboard -> AdminDashboardScreen(
                    society = society,
                    flatsCount = residents.size,
                    guardsCount = guards.size,
                    openComplaintsCount = complaints.count { it.status != "RESOLVED" },
                    tourStep = tourStep,
                    onSkipTour = onSkipTour,
                    onReplayTour = onReplayTour,
                    onCompleteTour = onCompleteTour,
                    onNavigate = navigateTo,
                    onSwitchRole = switchRole,
                    onChangeSociety = { navigateTo(AppScreen.FindSociety) },
                    onSignOut = onSignOut
                )
                AppScreen.MyVisitors -> MyVisitorsScreen(
                    flatNo = userFlatNo,
                    visitorsState = visitorsState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onPreApprove = { name, purpose, vehicle, phone ->
                        viewModel.addVisitor(
                            name = name,
                            flatNo = userFlatNo,
                            purpose = purpose,
                            vehicleNo = vehicle,
                            phone = phone,
                            category = "Guest",
                            status = "PREAPPROVED"
                        )
                    },
                    onUpdateStatus = { visitor, status ->
                        viewModel.updateVisitorStatus(visitor.id, visitor.name, status)
                    }
                )
                AppScreen.NewVisitorEntry -> NewVisitorEntryScreen(
                    role = activeRole,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onSaveVisitor = { name, flat, purpose, vehicle, phone, notes, cat, onDone ->
                        viewModel.addVisitor(
                            name = name,
                            flatNo = flat,
                            purpose = purpose,
                            vehicleNo = vehicle,
                            phone = phone,
                            notes = notes,
                            category = cat,
                            status = "PENDING",
                            onSuccess = onDone
                        )
                    }
                )
                AppScreen.EntryLogs -> EntryLogsScreen(
                    role = activeRole,
                    visitorsState = visitorsState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onUpdateStatus = { visitor, status ->
                        viewModel.updateVisitorStatus(visitor.id, visitor.name, status)
                    }
                )
                AppScreen.MyMaintenance -> MyMaintenanceScreen(
                    flatNo = userFlatNo,
                    billsState = billsState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onPayBill = { viewModel.payBill(it) }
                )
                AppScreen.UserManagement -> UserManagementScreen(
                    role = activeRole,
                    residentsState = residentsState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onAddFlat = { flatNo, owner, phone, floor, vehicles, onDone ->
                        viewModel.saveResident(
                            existingId = null,
                            flatNo = flatNo,
                            ownerName = owner,
                            phone = phone,
                            floor = floor,
                            vehiclesSummary = if (vehicles.isBlank()) "None" else "Registered",
                            vehicleNumbers = vehicles,
                            pets = "None",
                            familyMembers = 1L,
                            occupancy = "Owner Occupied",
                            emergencyContact = "",
                            onSuccess = onDone
                        )
                    }
                )
                is AppScreen.ResidentProfile -> ResidentProfileScreen(
                    flat = residents.firstOrNull { it.id == screen.flatId },
                    onBack = popBack,
                    onSaveProfile = { updated ->
                        viewModel.saveResident(
                            existingId = updated.id,
                            flatNo = updated.flatNo,
                            ownerName = updated.ownerName,
                            phone = updated.phone,
                            floor = updated.floor,
                            vehiclesSummary = updated.vehiclesSummary,
                            vehicleNumbers = updated.vehicleNumbers,
                            pets = updated.pets,
                            familyMembers = updated.familyMembers,
                            occupancy = updated.occupancy,
                            emergencyContact = updated.emergencyContact
                        )
                    }
                )
                AppScreen.GuardRoster -> GuardRosterScreen(
                    guardsState = guardsState,
                    onBack = popBack,
                    onSaveGuard = { id, name, phone, agency, altPhone, shift, onDone ->
                        viewModel.saveGuard(id, name, phone, agency, altPhone, shift, onDone)
                    },
                    onDeleteGuard = { viewModel.deleteGuard(it) }
                )
                AppScreen.AiAssistant -> AiAssistantScreen(
                    society = society,
                    messagesState = chatState,
                    aiState = aiChatState,
                    onBack = popBack,
                    onSendMessage = { viewModel.sendAiMessage(it) }
                )
                AppScreen.Notices -> NoticesScreen(
                    role = activeRole,
                    noticesState = noticesState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onAddNotice = { title, body, cat, pinned, onDone ->
                        viewModel.addNotice(title, body, cat, pinned, onDone)
                    }
                )
                AppScreen.Complaints -> ComplaintsScreen(
                    role = activeRole,
                    flatNo = userFlatNo,
                    complaintsState = complaintsState,
                    onBack = popBack,
                    onNavigate = navigateTo,
                    onAddComplaint = { title, desc, flat, cat, onDone ->
                        viewModel.addComplaint(title, desc, flat, cat, onDone)
                    },
                    onUpdateStatus = { id, status -> viewModel.updateComplaintStatus(id, status) }
                )
                AppScreen.AmenityBooking -> AmenityBookingScreen(
                    role = activeRole,
                    flatNo = userFlatNo,
                    bookingsState = bookingsState,
                    onBack = popBack,
                    onAddBooking = { amenity, date, slot, flat, onDone ->
                        viewModel.addBooking(amenity, date, slot, flat, onDone)
                    },
                    onUpdateStatus = { id, status -> viewModel.updateBookingStatus(id, status) }
                )
                AppScreen.FineManagement -> FineManagementScreen(
                    role = activeRole,
                    finesState = finesState,
                    onBack = popBack,
                    onAddFine = { flat, reason, amt, onDone ->
                        viewModel.addFine(flat, reason, amt, onDone)
                    },
                    onMarkPaid = { viewModel.markFinePaid(it) }
                )
                AppScreen.EmergencyContacts -> EmergencyContactsScreen(onBack = popBack)
                else -> OwnerDashboardScreen(
                    society = society,
                    profile = profile,
                    pendingVisitorsCount = visitors.count { it.status == "PENDING" },
                    overdueBillsCount = bills.count { it.status != "PAID" },
                    tourStep = tourStep,
                    onSkipTour = onSkipTour,
                    onReplayTour = onReplayTour,
                    onCompleteTour = onCompleteTour,
                    onNavigate = navigateTo,
                    onSwitchRole = switchRole,
                    onChangeSociety = { navigateTo(AppScreen.FindSociety) },
                    onSignOut = onSignOut
                )
                }
            }
        }
    }
}
