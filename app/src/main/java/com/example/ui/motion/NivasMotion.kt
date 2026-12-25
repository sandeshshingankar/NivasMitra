package com.example.ui.motion

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NivasDoorWarm
import com.example.ui.theme.NivasError
import com.example.ui.theme.NivasOrbitBlue
import com.example.ui.theme.NivasOrbitNavy
import com.example.ui.theme.NivasOrbitTeal
import com.example.ui.theme.NivasShutterSlate
import com.example.ui.theme.NivasSuccess
import com.example.ui.theme.NivasWarning
import com.example.ui.theme.NivasWindowGlow
import com.example.ui.theme.NivasWindowGlowSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared duration & easing tokens for NivasMitra's calm, purposeful motion system.
 * Warm and approachable for residents, older adults, guards, and committee staff.
 */
object NivasMotionSpecs {
    const val FAST_MS = 180
    const val MEDIUM_MS = 260
    const val INTRO_ORBIT_MS = 1250
    const val DOOR_OPEN_MS = 420
}

/**
 * Reads system animator duration scale so reduced-motion preferences are honored everywhere.
 */
@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * States for "The Responsive Home" brand mark derived directly from the Neighborhood Orbit logo.
 */
enum class HomeBrandState {
    /** Six dots settled evenly around the blue house. */
    IDLE,

    /** Email field focused: warm light glows in one house window. */
    EMAIL_FOCUSED,

    /** Password field focused (hidden): privacy shutter slides closed smoothly. */
    PASSWORD_FOCUSED,

    /** Password visible: shutter opens halfway so the state mirrors the eye toggle safely. */
    PASSWORD_PEEK,

    /** Genuine authentication succeeded: door opens to reveal a warm welcome glow. */
    DOOR_OPEN,

    /** Invalid input or wrong credentials: calm muted accent with zero harsh shaking. */
    FORM_ERROR
}

/**
 * "The Responsive Home": vector recreation of the Neighborhood Orbit logo whose house window,
 * privacy shutter, door, and six orbiting dots respond gently to user actions.
 */
@Composable
fun ResponsiveHomeMark(
    state: HomeBrandState,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    playIntroOrbit: Boolean = false,
    onIntroOrbitFinished: () -> Unit = {},
    description: String = "NivasMitra neighborhood home mark"
) {
    val reducedMotion = rememberPrefersReducedMotion()

    val orbitAngle = remember { Animatable(0f) }
    LaunchedEffect(playIntroOrbit, reducedMotion) {
        if (playIntroOrbit && !reducedMotion) {
            orbitAngle.snapTo(0f)
            orbitAngle.animateTo(
                targetValue = 360f,
                animationSpec = tween(
                    durationMillis = NivasMotionSpecs.INTRO_ORBIT_MS,
                    easing = FastOutSlowInEasing
                )
            )
            orbitAngle.snapTo(0f)
            onIntroOrbitFinished()
        } else if (playIntroOrbit) {
            orbitAngle.snapTo(0f)
            onIntroOrbitFinished()
        }
    }

    val specFloat = if (reducedMotion) snap<Float>() else tween(
        durationMillis = NivasMotionSpecs.FAST_MS,
        easing = FastOutSlowInEasing
    )
    val doorSpec = if (reducedMotion) snap<Float>() else tween(
        durationMillis = NivasMotionSpecs.DOOR_OPEN_MS,
        easing = FastOutSlowInEasing
    )

    val windowGlow by animateFloatAsState(
        targetValue = when (state) {
            HomeBrandState.EMAIL_FOCUSED -> 1f
            HomeBrandState.DOOR_OPEN -> 0.85f
            HomeBrandState.PASSWORD_PEEK -> 0.35f
            else -> 0f
        },
        animationSpec = specFloat,
        label = "windowGlow"
    )

    val shutterClosed by animateFloatAsState(
        targetValue = when (state) {
            HomeBrandState.PASSWORD_FOCUSED -> 1f
            HomeBrandState.PASSWORD_PEEK -> 0.25f
            else -> 0f
        },
        animationSpec = specFloat,
        label = "shutterClosed"
    )

    val doorOpen by animateFloatAsState(
        targetValue = if (state == HomeBrandState.DOOR_OPEN) 1f else 0f,
        animationSpec = doorSpec,
        label = "doorOpen"
    )

    val dotScale by animateFloatAsState(
        targetValue = when (state) {
            HomeBrandState.EMAIL_FOCUSED, HomeBrandState.DOOR_OPEN -> 1.07f
            HomeBrandState.PASSWORD_FOCUSED -> 0.94f
            else -> 1f
        },
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dotScale"
    )

    val errorTint = NivasWarning
    val dotAngleOffset = if (reducedMotion) 0f else orbitAngle.value

    val stateDesc = when (state) {
        HomeBrandState.EMAIL_FOCUSED -> "$description, window lit while entering email"
        HomeBrandState.PASSWORD_FOCUSED -> "$description, privacy shutter closed for password"
        HomeBrandState.PASSWORD_PEEK -> "$description, privacy shutter opened while password is visible"
        HomeBrandState.DOOR_OPEN -> "$description, welcome door open"
        HomeBrandState.FORM_ERROR -> "$description, needs attention"
        else -> description
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = stateDesc }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val unit = minOf(w, h)

        // 1. Six orbiting dots matching Neighborhood Orbit alternating blue/teal hexagon
        val orbitRadius = unit * 0.39f
        val dotRadius = unit * 0.072f * dotScale
        val dotAnglesDeg = listOf(-90f, -30f, 30f, 90f, 150f, 210f)
        val dotColors = listOf(
            NivasOrbitBlue, // top
            NivasOrbitTeal, // top-right
            NivasOrbitBlue, // bottom-right
            NivasOrbitTeal, // bottom
            NivasOrbitBlue, // bottom-left
            NivasOrbitTeal  // top-left
        )

        dotAnglesDeg.forEachIndexed { idx, baseDeg ->
            val rad = (baseDeg + dotAngleOffset) * (PI / 180.0)
            val dx = cx + (cos(rad) * orbitRadius).toFloat()
            val dy = cy + (sin(rad) * orbitRadius).toFloat()
            val color = if (state == HomeBrandState.FORM_ERROR && (idx == 0 || idx == 3)) {
                errorTint
            } else {
                dotColors[idx]
            }
            drawCircle(color = color, radius = dotRadius, center = Offset(dx, dy))
        }

        // 2. Central Neighborhood Orbit house silhouette
        val houseW = unit * 0.40f
        val houseLeft = cx - houseW / 2f
        val houseRight = cx + houseW / 2f
        val roofPeakY = cy - unit * 0.21f
        val eaveY = cy - unit * 0.045f
        val baseY = cy + unit * 0.21f

        val housePath = Path().apply {
            moveTo(cx, roofPeakY)
            lineTo(houseRight, eaveY)
            lineTo(houseRight, baseY)
            lineTo(houseLeft, baseY)
            lineTo(houseLeft, eaveY)
            close()
        }
        drawPath(path = housePath, color = NivasOrbitBlue)

        // Subtle calm outline only when form needs attention (no harsh shake)
        if (state == HomeBrandState.FORM_ERROR) {
            drawPath(
                path = housePath,
                color = NivasError.copy(alpha = 0.55f),
                style = Stroke(width = unit * 0.018f)
            )
        }

        // 3. Doorway cutout + warm welcome door panel
        val doorW = houseW * 0.28f
        val doorH = (baseY - eaveY) * 0.52f
        val doorLeft = cx - doorW / 2f
        val doorTop = baseY - doorH

        // Warm interior glow appears as door opens on genuine sign-in
        drawRoundRect(
            color = if (doorOpen > 0.05f) {
                lerp(Color.White, NivasDoorWarm, doorOpen)
            } else {
                Color.White
            },
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(unit * 0.012f, unit * 0.012f)
        )

        if (doorOpen > 0.02f) {
            // Hinged door leaf swinging softly inward/left
            val leafW = doorW * (1f - 0.68f * doorOpen)
            drawRect(
                color = NivasOrbitNavy.copy(alpha = 0.22f + 0.35f * (1f - doorOpen)),
                topLeft = Offset(doorLeft, doorTop),
                size = Size(leafW, doorH)
            )
        }

        // 4. Upper gable window reacting to email focus / password shutter
        val winSize = unit * 0.095f
        val winLeft = cx - winSize / 2f
        val winTop = eaveY - winSize * 0.38f

        if (windowGlow > 0.02f || shutterClosed > 0.02f) {
            // Soft outer halo when email field is focused
            if (windowGlow > 0.02f) {
                drawCircle(
                    color = NivasWindowGlowSoft.copy(alpha = 0.55f * windowGlow),
                    radius = winSize * 0.95f,
                    center = Offset(cx, winTop + winSize / 2f)
                )
            }

            // Window glass
            drawRoundRect(
                color = lerp(Color.White, NivasWindowGlow, windowGlow),
                topLeft = Offset(winLeft, winTop),
                size = Size(winSize, winSize),
                cornerRadius = CornerRadius(unit * 0.016f, unit * 0.016f)
            )

            // Window mullion lines when lit
            if (windowGlow > 0.2f && shutterClosed < 0.7f) {
                val mullionColor = NivasOrbitBlue.copy(alpha = 0.45f * windowGlow)
                drawLine(
                    color = mullionColor,
                    start = Offset(cx, winTop),
                    end = Offset(cx, winTop + winSize),
                    strokeWidth = unit * 0.01f
                )
                drawLine(
                    color = mullionColor,
                    start = Offset(winLeft, winTop + winSize / 2f),
                    end = Offset(winLeft + winSize, winTop + winSize / 2f),
                    strokeWidth = unit * 0.01f
                )
            }

            // Privacy shutter sliding smoothly downward when password field is focused
            if (shutterClosed > 0.02f) {
                val shutterH = winSize * shutterClosed
                drawRoundRect(
                    color = NivasShutterSlate,
                    topLeft = Offset(winLeft, winTop),
                    size = Size(winSize, shutterH),
                    cornerRadius = CornerRadius(unit * 0.014f, unit * 0.014f)
                )
                // Subtle horizontal slats for clarity
                val slatCount = 3
                for (i in 1..slatCount) {
                    val y = winTop + (winSize / (slatCount + 1)) * i
                    if (y < winTop + shutterH - unit * 0.008f) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.28f),
                            start = Offset(winLeft + unit * 0.01f, y),
                            end = Offset(winLeft + winSize - unit * 0.01f, y),
                            strokeWidth = unit * 0.008f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

/**
 * Matching Neighborhood Orbit wordmark ("Nivas" dark navy + "Mitra" royal blue).
 */
@Composable
fun NivasOrbitWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 30.sp
) {
    val label = remember {
        buildAnnotatedString {
            withStyle(SpanStyle(color = NivasOrbitNavy, fontWeight = FontWeight.ExtraBold)) {
                append("Nivas")
            }
            withStyle(SpanStyle(color = NivasOrbitBlue, fontWeight = FontWeight.Bold)) {
                append("Mitra")
            }
        }
    }
    Text(
        text = label,
        fontSize = fontSize,
        letterSpacing = (-0.5).sp,
        style = MaterialTheme.typography.headlineLarge,
        modifier = modifier
    )
}

/**
 * Miniature security gate barrier indicator for visitor cards.
 * Opens ONLY when confirmed Firestore status is APPROVED, PREAPPROVED, or IN.
 */
@Composable
fun NivasGateStatusIndicator(
    status: String,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val upper = status.uppercase()
    val isOpen = upper == "APPROVED" || upper == "PREAPPROVED" || upper == "IN"
    val targetAngle = if (isOpen) -62f else 0f

    val armAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = NivasMotionSpecs.MEDIUM_MS,
            easing = FastOutSlowInEasing
        ),
        label = "gateArmAngle"
    )

    val barColor = when (upper) {
        "IN", "APPROVED", "PREAPPROVED" -> NivasSuccess
        "PENDING" -> NivasWarning
        "DENIED" -> NivasError
        else -> NivasShutterSlate.copy(alpha = 0.7f)
    }

    val desc = if (isOpen) "Gate open for $upper visitor" else "Gate closed for $upper visitor"

    Canvas(
        modifier = modifier
            .size(width = 34.dp, height = 22.dp)
            .semantics { contentDescription = desc }
    ) {
        val postX = size.width * 0.22f
        val postTop = size.height * 0.42f
        val postBottom = size.height * 0.90f
        val pivot = Offset(postX, postTop + 2.dp.toPx())

        // Base post
        drawRoundRect(
            color = NivasOrbitNavy,
            topLeft = Offset(postX - 3.dp.toPx(), postTop),
            size = Size(6.dp.toPx(), postBottom - postTop),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Barrier arm rotates up when approved/in
        rotate(degrees = armAngle, pivot = pivot) {
            drawLine(
                color = barColor,
                start = pivot,
                end = Offset(size.width * 0.92f, pivot.y),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = Color.White, radius = 1.6.dp.toPx(), center = pivot)
    }
}

/**
 * Calm status dot (gentle breathe when active; completely static under reduced motion).
 */
@Composable
fun NivasStatusDot(
    color: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val alpha = if (active && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "statusDot")
        val anim by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dotAlpha"
        )
        anim
    } else {
        1f
    }

    Canvas(modifier = modifier.size(size)) {
        drawCircle(color = color.copy(alpha = alpha))
    }
}

/**
 * Reusable directional screen transition honoring reduced-motion settings.
 */
@Composable
fun <S> NivasScreenTransition(
    targetState: S,
    isForward: Boolean,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any = { it as Any },
    content: @Composable (S) -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()

    AnimatedContent(
        targetState = targetState,
        contentKey = contentKey,
        modifier = modifier,
        transitionSpec = {
            if (reducedMotion) {
                ContentTransform(
                    targetContentEnter = fadeIn(animationSpec = snap()),
                    initialContentExit = fadeOut(animationSpec = snap())
                )
            } else {
                val enterOffset: (Int) -> Int = { full ->
                    if (isForward) full / 10 else -full / 10
                }
                val exitOffset: (Int) -> Int = { full ->
                    if (isForward) -full / 14 else full / 14
                }
                (fadeIn(tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(
                        animationSpec = tween(NivasMotionSpecs.MEDIUM_MS, easing = FastOutSlowInEasing),
                        initialOffsetX = enterOffset
                    )) togetherWith
                    (fadeOut(tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(
                            animationSpec = tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing),
                            targetOffsetX = exitOffset
                        ))
            }
        },
        label = "NivasScreenTransition"
    ) { screen ->
        content(screen)
    }
}

/**
 * Smooth reveal container for inline forms, receipts, confirmations, and tracking badges.
 */
@Composable
fun NivasRevealContent(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(NivasMotionSpecs.FAST_MS)) +
            expandVertically(tween(NivasMotionSpecs.MEDIUM_MS, easing = FastOutSlowInEasing)),
        exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(NivasMotionSpecs.FAST_MS)) +
            shrinkVertically(tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing))
    ) {
        Box { content() }
    }
}

/**
 * Small helper combining icon + text with clean spacing for status confirmations.
 */
@Composable
fun NivasInlineStatus(
    indicator: @Composable () -> Unit,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        indicator()
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color
        )
    }
}
