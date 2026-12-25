package com.example.ui.motion

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NivasDoorWarm
import com.example.ui.theme.NivasHeroBackdrop
import com.example.ui.theme.NivasOrbitTeal
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasShutterSlate
import com.example.ui.theme.NivasWarning
import com.example.ui.theme.NivasWindowGlow
import kotlin.math.abs

/**
 * Interactive reaction states for the reusable 3D blue-house Character Guide.
 * On Login, these respond live to field focus, password visibility toggle, and real auth success.
 */
enum class CharacterReaction {
    NEUTRAL,
    EMAIL_FOCUSED,
    PASSWORD_FOCUSED,
    PASSWORD_PEEK,
    DOOR_OPEN
}

/**
 * Every inline scene supported by the ONE reusable [NivasCharacterGuide].
 * All scenes reuse the exact same illustrated 3D blue house character artwork in res/drawable.
 */
enum class CharacterGuideScene(
    @DrawableRes val imageRes: Int,
    val aspectRatio: Float,
    val accessibilityDescription: String,
    val tagKey: String
) {
    WELCOME_FIND_SOCIETY(
        imageRes = R.drawable.img_welcome_house_guide,
        aspectRatio = 1185f / 580f,
        accessibilityDescription = "Friendly 3D blue house character holding a magnifying glass and pointing to a miniature list of societies",
        tagKey = "welcome_find_society"
    ),
    SOCIETY_SCAN(
        imageRes = R.drawable.img_welcome_house_guide,
        aspectRatio = 1185f / 580f,
        accessibilityDescription = "Friendly 3D blue house character scanning the list of residential societies with a magnifying glass",
        tagKey = "society_scan"
    ),
    LOGIN(
        imageRes = R.drawable.img_house_guide_login,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character pointing toward the email and password fields with its door closed until sign-in succeeds",
        tagKey = "login"
    ),
    SIGN_UP(
        imageRes = R.drawable.img_house_guide_login,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character showing the society profile registration fields",
        tagKey = "sign_up"
    ),
    ACCOUNT_HELP(
        imageRes = R.drawable.img_house_guide_login,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character explaining Google Sign-In account recovery",
        tagKey = "account_help"
    ),
    RESIDENT_DASHBOARD(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character holding a clipboard and pointing at resident quick actions",
        tagKey = "resident_dashboard"
    ),
    GUARD_DASHBOARD(
        imageRes = R.drawable.img_house_guide_gate,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character beside a security gate holding a check-in badge",
        tagKey = "guard_dashboard"
    ),
    ADMIN_DASHBOARD(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character holding a committee clipboard for approvals and reviews",
        tagKey = "admin_dashboard"
    ),
    VISITOR_PASS(
        imageRes = R.drawable.img_house_guide_gate,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character showing a gate barrier and blank visitor pass form before approval",
        tagKey = "visitor_pass"
    ),
    VISITOR_GATE_ENTRY(
        imageRes = R.drawable.img_house_guide_gate,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character beside the security gate ready to log a pending visitor entry",
        tagKey = "visitor_gate_entry"
    ),
    ENTRY_BOOK(
        imageRes = R.drawable.img_house_guide_gate,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character showing the gate barrier and live visitor entry book",
        tagKey = "entry_book"
    ),
    GUARD_ROSTER(
        imageRes = R.drawable.img_house_guide_gate,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character holding a blank check-in badge for the security guard roster without marking attendance",
        tagKey = "guard_roster"
    ),
    MAINTENANCE_BILL(
        imageRes = R.drawable.img_house_guide_bill,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character unfolding a maintenance bill sheet before payment verification",
        tagKey = "maintenance_bill"
    ),
    FINES_RULES(
        imageRes = R.drawable.img_house_guide_bill,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character presenting a compliance fine sheet before settlement",
        tagKey = "fines_rules"
    ),
    COMPLAINT_FORM(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character holding a clipboard to open a complaint form before submission",
        tagKey = "complaint_form"
    ),
    AMENITY_CALENDAR(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character pointing at available slots on a miniature calendar before booking confirmation",
        tagKey = "amenity_calendar"
    ),
    NOTICES_BOARD(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character pinning an announcement on the society notice board",
        tagKey = "notices_board"
    ),
    DIRECTORY_FLATS(
        imageRes = R.drawable.img_welcome_house_guide,
        aspectRatio = 1185f / 580f,
        accessibilityDescription = "Friendly 3D blue house character checking flat and resident directory cards with a magnifying glass",
        tagKey = "directory_flats"
    ),
    RESIDENT_PROFILE(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character holding a flat profile clipboard",
        tagKey = "resident_profile"
    ),
    EMERGENCY_DIAL(
        imageRes = R.drawable.img_house_guide_clipboard,
        aspectRatio = 1260f / 660f,
        accessibilityDescription = "Friendly 3D blue house character pointing to quick-dial emergency contacts",
        tagKey = "emergency_dial"
    )
}

/**
 * The ONE reusable inline 3D blue-house Character Guide for NivasMitra.
 * - Placed directly above the main action on each screen (never repeated per row/button).
 * - Uses the exact same illustrated 3D blue house artwork across the app.
 * - Plays a short, silent, single-pass animation showing what the action opens, then settles into a crisp still pose.
 * - Honors reduced motion settings, provides one subtle Replay control, and is optionally skippable.
 * - Strictly sample visual only: never submits forms, approves visitors, pays bills, or changes Firestore data.
 */
@Composable
fun NivasCharacterGuide(
    scene: CharacterGuideScene,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    roundedCorners: Boolean = true,
    playOnEnter: Boolean = true,
    onAnimationFinished: () -> Unit = {},
    skippable: Boolean = false,
    onSkip: (() -> Unit)? = null,
    reaction: CharacterReaction = CharacterReaction.NEUTRAL,
    maxHeight: Dp = if (compact) 118.dp else 192.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var dismissed by remember(scene) { mutableStateOf(false) }
    var replayCount by remember(scene) { mutableIntStateOf(0) }
    val progress = remember(scene) { Animatable(if (playOnEnter && !reducedMotion) 0f else 1f) }

    LaunchedEffect(scene, playOnEnter, replayCount, reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
            if (playOnEnter && replayCount == 0) onAnimationFinished()
        } else if (playOnEnter || replayCount > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (compact) 950 else 1200,
                    easing = FastOutSlowInEasing
                )
            )
            if (playOnEnter && replayCount == 0) onAnimationFinished()
        } else {
            progress.snapTo(1f)
        }
    }

    // Live subtle reaction overlays strictly for Login focus/privacy shutter/auth success
    val shutterFraction by animateFloatAsState(
        targetValue = when (reaction) {
            CharacterReaction.PASSWORD_FOCUSED -> 1f
            CharacterReaction.PASSWORD_PEEK -> 0.25f
            else -> 0f
        },
        animationSpec = if (reducedMotion) snap() else tween(240, easing = FastOutSlowInEasing),
        label = "guideShutter"
    )
    val emailGlow by animateFloatAsState(
        targetValue = if (reaction == CharacterReaction.EMAIL_FOCUSED) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(240, easing = FastOutSlowInEasing),
        label = "guideEmailGlow"
    )
    val doorOpenGlow by animateFloatAsState(
        targetValue = if (reaction == CharacterReaction.DOOR_OPEN) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(380, easing = FastOutSlowInEasing),
        label = "guideDoorOpen"
    )

    val p = progress.value
    val entranceProgress = (p / 0.45f).coerceIn(0f, 1f)
    val revealProgress = ((p - 0.16f) / 0.54f).coerceIn(0f, 1f)
    val glintProgress = ((p - 0.40f) / 0.48f).coerceIn(0f, 1f)
    val showTransient = p < 0.99f && !reducedMotion

    val shape = if (roundedCorners) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp)

    AnimatedVisibility(
        visible = !dismissed,
        enter = fadeIn(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Surface(
            shape = shape,
            color = NivasHeroBackdrop,
            shadowElevation = if (roundedCorners) 2.dp else 0.dp,
            modifier = modifier
                .fillMaxWidth()
                .testTag("character_guide_${scene.tagKey}")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NivasHeroBackdrop)
                    .heightIn(max = maxHeight)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = if (compact) 300.dp else 420.dp)
                        .fillMaxWidth()
                        .aspectRatio(scene.aspectRatio)
                        .graphicsLayer {
                            translationY = (1f - entranceProgress) * (if (compact) 14.dp else 22.dp).toPx()
                            scaleX = 0.95f + 0.05f * entranceProgress
                            scaleY = 0.95f + 0.05f * entranceProgress
                            rotationZ = (1f - entranceProgress) * -1.2f
                        }
                ) {
                    Image(
                        painter = painterResource(id = scene.imageRes),
                        contentDescription = scene.accessibilityDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(shape)
                    )

                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height

                        // Single-play silent prop reveal overlays (all clear to 0f when settled)
                        if (showTransient) {
                            when (scene) {
                                CharacterGuideScene.WELCOME_FIND_SOCIETY,
                                CharacterGuideScene.SOCIETY_SCAN,
                                CharacterGuideScene.DIRECTORY_FLATS -> {
                                    // Scan reveal over miniature society building list on right
                                    val listLeft = w * 0.68f
                                    val revealX = listLeft + (w - listLeft) * revealProgress
                                    if (revealX < w) {
                                        drawRect(
                                            color = NivasHeroBackdrop.copy(alpha = 0.92f),
                                            topLeft = Offset(revealX, h * 0.12f),
                                            size = Size(w - revealX, h * 0.68f)
                                        )
                                    }
                                    if (glintProgress in 0.01f..0.99f) {
                                        val lensCx = w * 0.115f
                                        val lensCy = h * 0.48f
                                        val a = (1f - abs(glintProgress * 2f - 1f)) * 0.68f
                                        val shift = (glintProgress - 0.5f) * w * 0.06f
                                        drawLine(
                                            color = Color.White.copy(alpha = a),
                                            start = Offset(lensCx - w * 0.025f + shift, lensCy - h * 0.11f),
                                            end = Offset(lensCx + w * 0.018f + shift, lensCy + h * 0.06f),
                                            strokeWidth = 5.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        // Soft highlight scans down the society cards
                                        val scanY = h * (0.16f + 0.42f * glintProgress)
                                        drawRoundRect(
                                            color = NivasOrbitTeal.copy(alpha = a * 1.1f),
                                            topLeft = Offset(w * 0.69f, scanY),
                                            size = Size(w * 0.27f, h * 0.18f),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                            style = Stroke(width = 2.2.dp.toPx())
                                        )
                                    }
                                }

                                CharacterGuideScene.LOGIN,
                                CharacterGuideScene.SIGN_UP,
                                CharacterGuideScene.ACCOUNT_HELP -> {
                                    // Smooth reveal over the email + password field bars
                                    val barLeft = w * 0.66f
                                    val revealX = barLeft + (w - barLeft) * revealProgress
                                    if (revealX < w) {
                                        drawRect(
                                            color = NivasHeroBackdrop.copy(alpha = 0.90f),
                                            topLeft = Offset(revealX, h * 0.30f),
                                            size = Size(w - revealX, h * 0.45f)
                                        )
                                    }
                                    if (glintProgress in 0.01f..0.99f) {
                                        val a = (1f - abs(glintProgress * 2f - 1f)) * 0.85f
                                        drawRoundRect(
                                            color = NivasWindowGlow.copy(alpha = a),
                                            topLeft = Offset(w * 0.675f, h * 0.34f),
                                            size = Size(w * 0.285f, h * 0.16f),
                                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                            style = Stroke(width = 2.5.dp.toPx())
                                        )
                                    }
                                }

                                CharacterGuideScene.VISITOR_PASS,
                                CharacterGuideScene.VISITOR_GATE_ENTRY,
                                CharacterGuideScene.ENTRY_BOOK,
                                CharacterGuideScene.GUARD_DASHBOARD,
                                CharacterGuideScene.GUARD_ROSTER -> {
                                    // Reveal blank visitor pass & gate on the right (never shows approved checkmark!)
                                    val top = h * 0.10f
                                    val revealBottom = top + h * 0.78f * revealProgress
                                    if (revealBottom < h * 0.88f) {
                                        drawRect(
                                            color = NivasHeroBackdrop.copy(alpha = 0.90f),
                                            topLeft = Offset(w * 0.64f, revealBottom),
                                            size = Size(w * 0.34f, h * 0.88f - revealBottom)
                                        )
                                    }
                                    if (glintProgress in 0.01f..0.99f) {
                                        val a = (1f - abs(glintProgress * 2f - 1f)) * 0.75f
                                        drawRoundRect(
                                            color = NivasOrbitTeal.copy(alpha = a),
                                            topLeft = Offset(w * 0.665f, h * 0.14f),
                                            size = Size(w * 0.275f, h * 0.32f),
                                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                            style = Stroke(width = 2.2.dp.toPx())
                                        )
                                    }
                                }

                                CharacterGuideScene.MAINTENANCE_BILL,
                                CharacterGuideScene.FINES_RULES -> {
                                    // Bill scroll unfolds top-to-bottom (never stamps PAID!)
                                    val top = h * 0.14f
                                    val unfoldH = h * 0.72f * revealProgress
                                    if (unfoldH < h * 0.72f) {
                                        drawRect(
                                            color = NivasHeroBackdrop.copy(alpha = 0.92f),
                                            topLeft = Offset(w * 0.56f, top + unfoldH),
                                            size = Size(w * 0.42f, h * 0.72f - unfoldH)
                                        )
                                    }
                                    if (glintProgress in 0.01f..0.99f) {
                                        val a = (1f - abs(glintProgress * 2f - 1f)) * 0.80f
                                        drawRoundRect(
                                            color = NivasWarning.copy(alpha = a),
                                            topLeft = Offset(w * 0.62f, h * 0.45f),
                                            size = Size(w * 0.26f, h * 0.14f),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                            style = Stroke(width = 2.2.dp.toPx())
                                        )
                                    }
                                }

                                else -> {
                                    // Clipboard / Calendar / Notices / Approvals board gently reveals
                                    val left = w * 0.64f
                                    val revealX = left + (w - left) * revealProgress
                                    if (revealX < w) {
                                        drawRect(
                                            color = NivasHeroBackdrop.copy(alpha = 0.90f),
                                            topLeft = Offset(revealX, h * 0.10f),
                                            size = Size(w - revealX, h * 0.76f)
                                        )
                                    }
                                    if (glintProgress in 0.01f..0.99f) {
                                        val a = (1f - abs(glintProgress * 2f - 1f)) * 0.85f
                                        // Highlight available tile / pin area gently once
                                        drawRoundRect(
                                            color = NivasOrbitTeal.copy(alpha = a),
                                            topLeft = Offset(w * 0.775f, h * 0.54f),
                                            size = Size(w * 0.08f, h * 0.16f),
                                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                            style = Stroke(width = 2.2.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }

                        // Persistent live interactive reactions on Login (Email glow, Privacy shutter, Door open)
                        if (scene == CharacterGuideScene.LOGIN) {
                            if (emailGlow > 0.02f) {
                                drawRoundRect(
                                    color = NivasWindowGlow.copy(alpha = 0.85f * emailGlow),
                                    topLeft = Offset(w * 0.675f, h * 0.34f),
                                    size = Size(w * 0.285f, h * 0.165f),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }
                            if (shutterFraction > 0.02f) {
                                // Privacy shutter slides smoothly over the miniature password field box
                                val boxTop = h * 0.54f
                                val boxH = h * 0.17f
                                drawRoundRect(
                                    color = NivasShutterSlate.copy(alpha = 0.88f),
                                    topLeft = Offset(w * 0.68f, boxTop),
                                    size = Size(w * 0.275f, boxH * shutterFraction),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                                drawRoundRect(
                                    color = NivasOrbitTeal.copy(alpha = 0.8f * shutterFraction),
                                    topLeft = Offset(w * 0.675f, boxTop),
                                    size = Size(w * 0.285f, boxH),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                            if (doorOpenGlow > 0.02f) {
                                // Warm doorway glow only after real authentication succeeds
                                drawRoundRect(
                                    color = NivasDoorWarm.copy(alpha = 0.90f * doorOpenGlow),
                                    topLeft = Offset(w * 0.335f, h * 0.72f),
                                    size = Size(w * 0.085f, h * 0.18f),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Single subtle Replay control (+ optional Skip) tucked unobtrusively in top-right sky
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (skippable && onSkip != null) {
                        TextButton(
                            onClick = {
                                dismissed = true
                                onSkip()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("character_guide_skip_${scene.tagKey}")
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelSmall,
                                color = NivasPrimary.copy(alpha = 0.72f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { replayCount += 1 },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("character_guide_replay_${scene.tagKey}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Replay guide animation",
                            tint = NivasPrimary.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
