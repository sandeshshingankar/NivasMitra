package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvailableSocieties
import com.example.data.SocietyInfo
import com.example.ui.components.BadgeTone
import com.example.ui.components.NivasTopBar
import com.example.ui.components.SocietyLogo
import com.example.ui.components.StatusBadge
import com.example.ui.motion.CharacterGuideScene
import com.example.ui.motion.NivasCharacterGuide
import com.example.ui.motion.TourStep
import com.example.ui.theme.NivasHeroBackdrop
import com.example.ui.theme.NivasMitraTheme
import com.example.ui.theme.NivasOnSuccessContainer
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasPrimaryContainer
import com.example.ui.theme.NivasPrimaryCta
import com.example.ui.theme.NivasSocietySlate
import com.example.ui.theme.NivasSuccessContainer
import com.example.ui.theme.NivasSurfaceContainerLow

@Composable
fun WelcomeScreen(
    isSigningIn: Boolean,
    authError: String?,
    playIntroOrbit: Boolean = false,
    onIntroOrbitFinished: () -> Unit = {},
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onFindSociety: () -> Unit,
    onContinueWithGoogle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, NivasHeroBackdrop, NivasSurfaceContainerLow)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Official Neighborhood Orbit logo kept clearly separate at the top
            Image(
                painter = painterResource(id = R.drawable.img_nivasmitra_orbit_logo),
                contentDescription = "NivasMitra Neighborhood Orbit logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(82.dp)
                    .aspectRatio(1120f / 850f)
                    .testTag("welcome_nivasmitra_logo")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Smart gate security, maintenance bills & resident help for your housing society.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Unified rounded hero + action card: large 3D house character immediately above Find Your Society
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    NivasCharacterGuide(
                        scene = CharacterGuideScene.WELCOME_FIND_SOCIETY,
                        compact = false,
                        roundedCorners = false,
                        playOnEnter = playIntroOrbit,
                        onAnimationFinished = onIntroOrbitFinished,
                        skippable = tourStep == TourStep.WELCOME,
                        onSkip = onSkipTour,
                        maxHeight = 205.dp,
                        modifier = Modifier.testTag("welcome_house_hero_scene")
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                        }

                        Button(
                            onClick = onFindSociety,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NivasPrimaryCta),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("welcome_find_society_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ManageSearch,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Find Your Society",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onContinueWithGoogle,
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, NivasPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("welcome_google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = NivasPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Signing in...")
                            } else {
                                Text(
                                    text = "Sign In with Google",
                                    color = NivasPrimary,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "English & मराठी supported across society notices and assistant",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FindSocietyScreen(
    tourStep: TourStep = TourStep.DONE,
    onSkipTour: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onBack: () -> Unit,
    onSelectSociety: (SocietyInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) AvailableSocieties
        else AvailableSocieties.filter {
            it.name.lowercase().contains(q) || it.area.lowercase().contains(q)
        }
    }

    Scaffold(
        topBar = {
            NivasTopBar(
                title = "Find Your Society",
                subtitle = "Select your residential community",
                onBack = onBack
            )
        },
        containerColor = NivasSurfaceContainerLow
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Image(
                painter = painterResource(id = R.drawable.img_nivasmitra_orbit_logo),
                contentDescription = "NivasMitra brand logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 176.dp)
                    .fillMaxWidth(0.48f)
                    .aspectRatio(1120f / 850f)
                    .testTag("select_society_nivasmitra_logo")
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search by society name or area") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = NivasPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("find_society_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            NivasCharacterGuide(
                scene = CharacterGuideScene.SOCIETY_SCAN,
                compact = true,
                playOnEnter = true,
                skippable = tourStep == TourStep.SELECT_SOCIETY,
                onSkip = onSkipTour,
                maxHeight = 136.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${filtered.size} ${if (filtered.size == 1) "society" else "societies"} available",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Apartment,
                            contentDescription = null,
                            tint = NivasSocietySlate,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No societies match \"$query\"",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try searching for Sara Kasturi, Green Valley, or Skylark.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filtered, key = { it.id }) { society ->
                        SocietyOptionCard(
                            society = society,
                            onClick = { onSelectSociety(society) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SocietyEmblemBadge(
    societyId: String,
    societyName: String,
    modifier: Modifier = Modifier
) {
    when (societyId) {
        "sara-kasturi" -> Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = modifier
                .size(48.dp)
                .testTag("society_emblem_sara_kasturi")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sara_kasturi_emblem),
                    contentDescription = "Sara Kasturi Residential Society logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        else -> {
            val (initials, bg, fg) = when (societyId) {
                "demo-green-valley" -> Triple("GV", NivasSuccessContainer, NivasOnSuccessContainer)
                "demo-skylark" -> Triple("ST", NivasPrimaryContainer, NivasPrimary)
                else -> {
                    val derived = societyName
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercaseChar().toString() }
                        .ifBlank { "SC" }
                    Triple(derived, NivasSurfaceContainerLow, NivasPrimary)
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.18f)),
                modifier = modifier
                    .size(48.dp)
                    .testTag("society_initials_${societyId}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = fg
                    )
                }
            }
        }
    }
}

@Composable
private fun SocietyOptionCard(
    society: SocietyInfo,
    onClick: () -> Unit
) {
    val actionLabel = if (society.demo) "Demo preview" else "Continue to sign in"
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("society_card_${society.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SocietyEmblemBadge(societyId = society.id, societyName = society.shortName)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = society.shortName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (society.demo) {
                        StatusBadge(text = "DEMO", tone = BadgeTone.INFO)
                    } else {
                        StatusBadge(text = "ACTIVE", tone = BadgeTone.SUCCESS)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${society.area} • ${society.totalFlats} Flats",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (society.demo) MaterialTheme.colorScheme.onSurfaceVariant else NivasPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (society.demo) "Open ${society.shortName} demo preview" else "Continue to sign in for ${society.shortName}",
                tint = NivasPrimary
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800, name = "Welcome Screen")
@Composable
private fun WelcomeScreenPreview() {
    NivasMitraTheme {
        WelcomeScreen(
            isSigningIn = false,
            authError = null,
            playIntroOrbit = false,
            onFindSociety = {},
            onContinueWithGoogle = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Welcome Screen Small Phone")
@Composable
private fun WelcomeScreenSmallPreview() {
    NivasMitraTheme {
        WelcomeScreen(
            isSigningIn = false,
            authError = null,
            playIntroOrbit = false,
            onFindSociety = {},
            onContinueWithGoogle = {}
        )
    }
}

@Preview(showBackground = true, name = "Select Society Screen")
@Composable
private fun FindSocietyScreenPreview() {
    NivasMitraTheme {
        FindSocietyScreen(
            onBack = {},
            onSelectSociety = {}
        )
    }
}

