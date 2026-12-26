package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SocietyInfo
import com.example.data.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.NivasTopBar
import com.example.ui.components.SocietyLogo
import com.example.ui.components.StatusBadge
import com.example.ui.motion.CharacterGuideScene
import com.example.ui.motion.CharacterReaction
import com.example.ui.motion.NivasCharacterGuide
import com.example.ui.motion.NivasRevealContent
import com.example.ui.motion.TourStep
import com.example.ui.theme.NivasInputSurface
import com.example.ui.theme.NivasOnWarningContainer
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSurfaceContainerLow
import com.example.ui.theme.NivasWarningContainer

@Composable
fun SignInScreen(
    society: SocietyInfo,
    selectedRole: UserRole,
    flatNo: String,
    isAuthenticated: Boolean,
    isSigningIn: Boolean,
    authError: String?,
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onBack: () -> Unit,
    onChangeSociety: () -> Unit,
    onRoleSelected: (UserRole) -> Unit,
    onFlatNoChange: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onEnterPortal: () -> Unit,
    onNavigateSignUp: () -> Unit,
    onNavigateForgotPassword: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailSignInMessage by remember { mutableStateOf<String?>(null) }
    var emailFieldError by remember { mutableStateOf<String?>(null) }
    var passwordFieldError by remember { mutableStateOf<String?>(null) }
    var emailFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }

    val characterReaction = when {
        isAuthenticated -> CharacterReaction.DOOR_OPEN
        passwordFocused && passwordVisible -> CharacterReaction.PASSWORD_PEEK
        passwordFocused -> CharacterReaction.PASSWORD_FOCUSED
        emailFocused -> CharacterReaction.EMAIL_FOCUSED
        else -> CharacterReaction.NEUTRAL
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Sign In",
                subtitle = society.shortName,
                onBack = onBack,
                trailingLabel = "Change",
                onTrailingClick = onChangeSociety,
                trailingTestTag = "sign_in_change_society_button"
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NivasCharacterGuide(
                        scene = CharacterGuideScene.LOGIN,
                        compact = true,
                        roundedCorners = true,
                        playOnEnter = true,
                        reaction = characterReaction,
                        skippable = tourStep == TourStep.SIGN_IN,
                        onSkip = onSkipTour,
                        maxHeight = 128.dp,
                        modifier = Modifier.testTag("sign_in_responsive_home")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SocietyEmblemBadge(societyId = society.id, societyName = society.shortName)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = society.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = society.area,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (society.demo) {
                                    StatusBadge(text = "DEMO", tone = BadgeTone.INFO)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Choose your portal role",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoleChip(
                            label = "Resident",
                            icon = Icons.Filled.Home,
                            selected = selectedRole == UserRole.RESIDENT,
                            onClick = { onRoleSelected(UserRole.RESIDENT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_chip_resident")
                        )
                        RoleChip(
                            label = "Security",
                            icon = Icons.Filled.Security,
                            selected = selectedRole == UserRole.GUARD,
                            onClick = { onRoleSelected(UserRole.GUARD) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_chip_guard")
                        )
                        RoleChip(
                            label = "Admin",
                            icon = Icons.Filled.AdminPanelSettings,
                            selected = selectedRole == UserRole.ADMIN,
                            onClick = { onRoleSelected(UserRole.ADMIN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_chip_admin")
                        )
                    }

                    if (selectedRole == UserRole.RESIDENT) {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = flatNo,
                            onValueChange = onFlatNoChange,
                            label = { Text("Flat Number") },
                            placeholder = { Text("e.g., Unit-101") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = NivasInputSurface.copy(alpha = 0.4f),
                                unfocusedContainerColor = NivasInputSurface.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_in_flat_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailFieldError = null
                            emailSignInMessage = null
                        },
                        label = { Text("Email") },
                        placeholder = { Text("e.g., resident@example.com") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null
                            )
                        },
                        isError = emailFieldError != null,
                        supportingText = emailFieldError?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NivasInputSurface.copy(alpha = 0.4f),
                            unfocusedContainerColor = NivasInputSurface.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { emailFocused = it.isFocused }
                            .testTag("sign_in_email_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordFieldError = null
                            emailSignInMessage = null
                        },
                        label = { Text("Password") },
                        placeholder = { Text("Enter your password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("sign_in_toggle_password_button")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        "Hide password"
                                    } else {
                                        "Show password"
                                    }
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        isError = passwordFieldError != null,
                        supportingText = passwordFieldError?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NivasInputSurface.copy(alpha = 0.4f),
                            unfocusedContainerColor = NivasInputSurface.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { passwordFocused = it.isFocused }
                            .testTag("sign_in_password_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onNavigateForgotPassword,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sign_in_forgot_password_button")
                        ) {
                            Text(
                                text = "Forgot Password?",
                                color = NivasPrimary,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    NivasRevealContent(visible = !emailSignInMessage.isNullOrBlank()) {
                        Column {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NivasWarningContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = emailSignInMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NivasOnWarningContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    Button(
                        onClick = {
                            val trimmedEmail = email.trim()
                            var valid = true
                            if (trimmedEmail.isEmpty() || !trimmedEmail.contains("@")) {
                                emailFieldError = "Enter a valid email address."
                                valid = false
                            }
                            if (password.isEmpty()) {
                                passwordFieldError = "Enter your password."
                                valid = false
                            }
                            if (valid) {
                                emailSignInMessage =
                                    "Email/password authentication is not configured for this app yet. Please use Sign in with Google below."
                            }
                        },
                        enabled = !isSigningIn,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NivasPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("email_sign_in_button")
                    ) {
                        Text(
                            text = "Sign In with Email",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f))
                        Text(
                            text = "OR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (isAuthenticated) {
                        Button(
                            onClick = onEnterPortal,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("enter_portal_button")
                        ) {
                            Text(
                                text = "Open ${selectedRole.label} Portal",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Button(
                            onClick = onGoogleSignIn,
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Signing in with Google...")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sign in with Google",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onNavigateForgotPassword,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("forgot_password_link")
                        ) {
                            Text("Account Help")
                        }
                        TextButton(
                            onClick = onNavigateSignUp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sign_up_link")
                        ) {
                            Text("New Resident? Join")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NivasPrimary else NivasSurfaceContainerLow,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 56.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
    }
}

@Composable
fun SignUpScreen(
    society: SocietyInfo,
    isSigningIn: Boolean,
    onBack: () -> Unit,
    onGoogleSignInWithProfile: (displayName: String, flatNo: String, role: UserRole) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var flatNo by remember { mutableStateOf("Unit-101") }
    var selectedRole by remember { mutableStateOf(UserRole.RESIDENT) }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Join ${society.shortName}",
                subtitle = "Create your verified society profile",
                onBack = onBack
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NivasCharacterGuide(
                        scene = CharacterGuideScene.SIGN_UP,
                        compact = true,
                        maxHeight = 118.dp
                    )
                    Text(
                        text = "Register with Google Sign-In",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "NivasMitra uses your Google account to keep your flat approvals, maintenance receipts, and visitor logs secure across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g., Alex Sample") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_up_name_input")
                    )
                    OutlinedTextField(
                        value = flatNo,
                        onValueChange = { flatNo = it },
                        label = { Text("Flat Number") },
                        placeholder = { Text("e.g., Unit-101") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_up_flat_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoleChip(
                            label = "Resident",
                            icon = Icons.Filled.Home,
                            selected = selectedRole == UserRole.RESIDENT,
                            onClick = { selectedRole = UserRole.RESIDENT },
                            modifier = Modifier.weight(1f)
                        )
                        RoleChip(
                            label = "Security",
                            icon = Icons.Filled.Security,
                            selected = selectedRole == UserRole.GUARD,
                            onClick = { selectedRole = UserRole.GUARD },
                            modifier = Modifier.weight(1f)
                        )
                        RoleChip(
                            label = "Admin",
                            icon = Icons.Filled.AdminPanelSettings,
                            selected = selectedRole == UserRole.ADMIN,
                            onClick = { selectedRole = UserRole.ADMIN },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = { onGoogleSignInWithProfile(name.trim(), flatNo.trim(), selectedRole) },
                        enabled = !isSigningIn,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("sign_up_google_button")
                    ) {
                        Text(
                            text = if (isSigningIn) "Connecting..." else "Continue with Google",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    society: SocietyInfo,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Account & Sign-In Help",
                subtitle = society.shortName,
                onBack = onBack
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NivasCharacterGuide(
                        scene = CharacterGuideScene.ACCOUNT_HELP,
                        compact = true,
                        maxHeight = 122.dp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = NivasPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No society password to remember",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "NivasMitra protects your society workspace with Google Sign-In instead of a separate password. If you cannot access your account, recover your Google account password in device settings or ask the society office to update your registered flat email.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NivasPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("account_help_back_button")
                    ) {
                        Text("Return to Sign In")
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 390, heightDp = 820, name = "Sign In Screen")
@Composable
private fun SignInScreenPreview() {
    com.example.ui.theme.NivasMitraTheme {
        SignInScreen(
            society = com.example.data.AvailableSocieties.first(),
            selectedRole = UserRole.RESIDENT,
            flatNo = "Unit-101",
            isAuthenticated = false,
            isSigningIn = false,
            authError = null,
            onBack = {},
            onChangeSociety = {},
            onRoleSelected = {},
            onFlatNoChange = {},
            onGoogleSignIn = {},
            onEnterPortal = {},
            onNavigateSignUp = {},
            onNavigateForgotPassword = {}
        )
    }
}

