package com.example.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NivasDoorWarm
import com.example.ui.theme.NivasError
import com.example.ui.theme.NivasOrbitBlue
import com.example.ui.theme.NivasOrbitNavy
import com.example.ui.theme.NivasOrbitTeal
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasShutterSlate
import com.example.ui.theme.NivasSuccess
import com.example.ui.theme.NivasSurfaceContainerLow
import com.example.ui.theme.NivasWarning
import com.example.ui.theme.NivasWindowGlow
import com.example.ui.theme.NivasWindowGlowSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Inline first-time guided tour steps anchored directly onto real screens (no modal popups).
 */
enum class TourStep(val stepNumber: Int, val totalSteps: Int) {
    WELCOME(1, 4),
    SELECT_SOCIETY(2, 4),
    SIGN_IN(3, 4),
    DASHBOARD(4, 4),
    DONE(4, 4)
}

/**
 * Miniature preview animation types placed inline directly above buttons or inside action cards.
 * Each visual strictly previews what the tap opens—never claiming a server action succeeded early.
 */
enum class GuidePreviewKind(val label: String, val accessibilityLabel: String) {
    FIND_SOCIETY("Opens society search", "Preview: house guide checks society list with magnifier"),
    SELECT_SOCIETY("Opens society sign-in", "Preview: selects residential community card"),
    SIGN_IN("Email, password shutter & door", "Preview: points to email, closes shutter for password"),
    VISITOR_PASS("Visitor pass form opens", "Preview: blank visitor pass form appears before approval"),
    VISITOR_ENTRY("Gate entry form opens", "Preview: guard logs arrival and sends owner alert"),
    ENTRY_BOOK("Live gate register opens", "Preview: visitor IN/OUT log rows unfold"),
    MAINTENANCE_BILL("Bill amount & status unfold", "Preview: maintenance bill unfolds showing due status"),
    COMPLAINT_FORM("Complaint form for Committee", "Preview: blank complaint form opens before submission"),
    AMENITY_CALENDAR("Calendar highlights open slot", "Preview: amenity calendar highlights available slot"),
    NOTICES_BOARD("Circulars & alerts unfold", "Preview: pinned society notice card opens"),
    FINES_RULES("Rules & dues card opens", "Preview: compliance fine record opens"),
    DIRECTORY_FLATS("Flat directory rows open", "Preview: resident flats and vehicle records appear"),
    GUARD_ROSTER("Shift roster cards open", "Preview: security guard shift cards appear"),
    EMERGENCY_DIAL("Quick-dial contacts open", "Preview: emergency helpline cards appear")
}

/**
 * Playful 3D-shaded little blue house character inspired directly by NivasMitra's Neighborhood Orbit logo.
 * Expressive rounded windows, soft specular roof bevel, ground shadow, and alternating teal/blue orbit dots.
 * Never depicts a boy, dog, or panda.
 */
@Composable
fun FriendlyOrbitHouseCharacter(
    state: HomeBrandState = HomeBrandState.IDLE,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    waveProgress: Float = 1f,
    contentDesc: String = "NivasMitra little house guide"
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val windowGlow by animateFloatAsState(
        targetValue = when (state) {
            HomeBrandState.EMAIL_FOCUSED -> 1f
            HomeBrandState.DOOR_OPEN -> 0.85f
            HomeBrandState.PASSWORD_PEEK -> 0.35f
            else -> 0f
        },
        animationSpec = if (reducedMotion) snap() else tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing),
        label = "charWindowGlow"
    )
    val shutterClosed by animateFloatAsState(
        targetValue = when (state) {
            HomeBrandState.PASSWORD_FOCUSED -> 1f
            HomeBrandState.PASSWORD_PEEK -> 0.25f
            else -> 0f
        },
        animationSpec = if (reducedMotion) snap() else tween(NivasMotionSpecs.FAST_MS, easing = FastOutSlowInEasing),
        label = "charShutter"
    )
    val doorOpen by animateFloatAsState(
        targetValue = if (state == HomeBrandState.DOOR_OPEN) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(NivasMotionSpecs.DOOR_OPEN_MS, easing = FastOutSlowInEasing),
        label = "charDoor"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDesc }
    ) {
        drawFriendly3DHouse(
            center = Offset(this.size.width / 2f, this.size.height / 2f),
            unit = minOf(this.size.width, this.size.height),
            windowGlow = windowGlow,
            shutterClosed = shutterClosed,
            doorOpen = doorOpen,
            orbitAngleDeg = if (reducedMotion) 0f else (1f - waveProgress) * -28f,
            errorState = state == HomeBrandState.FORM_ERROR
        )
    }
}

private fun DrawScope.drawFriendly3DHouse(
    center: Offset,
    unit: Float,
    windowGlow: Float,
    shutterClosed: Float,
    doorOpen: Float,
    orbitAngleDeg: Float = 0f,
    errorState: Boolean = false
) {
    val cx = center.x
    val cy = center.y

    // Soft grounded shadow giving playful 3D depth
    drawOval(
        color = NivasOrbitNavy.copy(alpha = 0.14f),
        topLeft = Offset(cx - unit * 0.27f, cy + unit * 0.22f),
        size = Size(unit * 0.54f, unit * 0.10f)
    )

    // Six floating 3D-shaded orbit dots (alternating blue and teal)
    val orbitRadius = unit * 0.40f
    val dotAngles = listOf(-90f, -30f, 30f, 90f, 150f, 210f)
    dotAngles.forEachIndexed { idx, baseDeg ->
        val rad = (baseDeg + orbitAngleDeg) * (PI / 180.0)
        val dx = cx + (cos(rad) * orbitRadius).toFloat()
        val dy = cy + (sin(rad) * orbitRadius).toFloat()
        val r = unit * 0.064f
        val baseColor = when {
            errorState && (idx == 0 || idx == 3) -> NivasWarning
            idx % 2 == 0 -> NivasOrbitBlue
            else -> NivasOrbitTeal
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lerp(baseColor, Color.White, 0.35f), baseColor),
                center = Offset(dx - r * 0.3f, dy - r * 0.3f),
                radius = r * 1.4f
            ),
            radius = r,
            center = Offset(dx, dy)
        )
    }

    // 3D House body with subtle gradient shading
    val bodyW = unit * 0.38f
    val bodyLeft = cx - bodyW / 2f
    val bodyTop = cy - unit * 0.04f
    val bodyBottom = cy + unit * 0.22f
    val bodyH = bodyBottom - bodyTop

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(lerp(NivasOrbitBlue, Color.White, 0.16f), NivasOrbitBlue, NivasOrbitNavy.copy(alpha = 0.85f)),
            start = Offset(bodyLeft, bodyTop),
            end = Offset(bodyLeft + bodyW, bodyBottom)
        ),
        topLeft = Offset(bodyLeft, bodyTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(unit * 0.045f, unit * 0.045f)
    )

    // Pitched 3D overhanging roof with bevel shadow
    val roofPeak = Offset(cx, cy - unit * 0.22f)
    val roofLeft = Offset(cx - unit * 0.24f, cy - unit * 0.02f)
    val roofRight = Offset(cx + unit * 0.24f, cy - unit * 0.02f)
    val roofPath = Path().apply {
        moveTo(roofPeak.x, roofPeak.y)
        lineTo(roofRight.x, roofRight.y)
        lineTo(roofLeft.x, roofLeft.y)
        close()
    }
    drawPath(
        path = roofPath,
        brush = Brush.verticalGradient(
            colors = listOf(lerp(NivasOrbitBlue, Color.White, 0.26f), NivasOrbitBlue),
            startY = roofPeak.y,
            endY = roofLeft.y
        )
    )
    // Eave shadow line
    drawLine(
        color = NivasOrbitNavy.copy(alpha = 0.28f),
        start = Offset(bodyLeft, bodyTop + unit * 0.018f),
        end = Offset(bodyLeft + bodyW, bodyTop + unit * 0.018f),
        strokeWidth = unit * 0.018f,
        cap = StrokeCap.Round
    )

    // Two expressive rounded windows (act like friendly eyes without turning into a cartoon mascot!)
    val winW = unit * 0.088f
    val winH = unit * 0.072f
    val winY = bodyTop + unit * 0.048f
    val leftWinX = cx - unit * 0.135f
    val rightWinX = cx + unit * 0.047f

    listOf(leftWinX, rightWinX).forEachIndexed { idx, wx ->
        val isLit = (idx == 0 && windowGlow > 0.05f) || (idx == 1 && windowGlow > 0.45f)
        if (isLit) {
            drawCircle(
                color = NivasWindowGlowSoft.copy(alpha = 0.55f * windowGlow),
                radius = winW * 0.85f,
                center = Offset(wx + winW / 2f, winY + winH / 2f)
            )
        }
        drawRoundRect(
            color = if (isLit) lerp(Color.White, NivasWindowGlow, windowGlow) else Color.White.copy(alpha = 0.94f),
            topLeft = Offset(wx, winY),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(unit * 0.022f, unit * 0.022f)
        )
        // Friendly eye-pupil dot inside window when idle/email focused
        if (shutterClosed < 0.65f) {
            drawCircle(
                color = NivasOrbitNavy.copy(alpha = 0.65f * (1f - shutterClosed)),
                radius = unit * 0.013f,
                center = Offset(wx + winW * 0.55f, winY + winH * 0.52f)
            )
        }
        // Privacy shutter slides cleanly over windows on password focus
        if (shutterClosed > 0.02f) {
            drawRoundRect(
                color = NivasShutterSlate,
                topLeft = Offset(wx, winY),
                size = Size(winW, winH * shutterClosed),
                cornerRadius = CornerRadius(unit * 0.020f, unit * 0.020f)
            )
        }
    }

    // Warm recessed doorway at bottom center
    val doorW = unit * 0.10f
    val doorH = unit * 0.11f
    val doorLeft = cx - doorW / 2f
    val doorTop = bodyBottom - doorH
    drawRoundRect(
        color = if (doorOpen > 0.05f) lerp(Color.White, NivasDoorWarm, doorOpen) else Color.White.copy(alpha = 0.95f),
        topLeft = Offset(doorLeft, doorTop),
        size = Size(doorW, doorH),
        cornerRadius = CornerRadius(unit * 0.02f, unit * 0.02f)
    )
    if (doorOpen > 0.02f) {
        val leafW = doorW * (1f - 0.68f * doorOpen)
        drawRect(
            color = NivasOrbitNavy.copy(alpha = 0.25f + 0.35f * (1f - doorOpen)),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(leafW, doorH)
        )
    }

    if (errorState) {
        drawRoundRect(
            color = NivasError.copy(alpha = 0.5f),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(unit * 0.045f, unit * 0.045f),
            style = Stroke(width = unit * 0.018f)
        )
    }
}

/**
 * Compact inline preview strip rendered directly above a primary button or inside the top of an action card.
 * Non-looping! Sits still at its settled visual by default unless autoPlay=true (active tour step) or replayed.
 */
@Composable
fun InlineActionPreviewStrip(
    kind: GuidePreviewKind,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    compact: Boolean = true,
    onSurfaceBackground: Color = NivasSurfaceContainerLow,
    testTag: String = "inline_preview_${kind.name.lowercase()}"
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var replayCount by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(if (autoPlay && !reducedMotion) 0f else 1f) }

    LaunchedEffect(autoPlay, replayCount, reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else if (autoPlay || replayCount > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
        } else {
            progress.snapTo(1f)
        }
    }

    val p = progress.value
    val stripHeight = if (compact) 52.dp else 64.dp

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = onSurfaceBackground,
        border = BorderStroke(
            width = 1.dp,
            color = if (autoPlay) NivasPrimary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = stripHeight)
                .padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Friendly little 3D house guide
            FriendlyOrbitHouseCharacter(
                state = when (kind) {
                    GuidePreviewKind.SIGN_IN -> if (p < 0.55f) HomeBrandState.EMAIL_FOCUSED else HomeBrandState.PASSWORD_FOCUSED
                    else -> HomeBrandState.IDLE
                },
                size = if (compact) 42.dp else 50.dp,
                waveProgress = p,
                contentDesc = kind.accessibilityLabel
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Center: Miniature animated UI preview matching exactly what the tap opens
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 24.dp else 28.dp)
                ) {
                    drawMiniOutcomePreview(kind = kind, progress = p)
                }
                Text(
                    text = kind.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = NivasOrbitNavy.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }

            // Right: Explicit replay control (48dp touch target) so users can replay anytime without blocking main button
            IconButton(
                onClick = { replayCount += 1 },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTag}_replay")
            ) {
                Icon(
                    imageVector = if (replayCount == 0 && !autoPlay) Icons.Filled.PlayArrow else Icons.Filled.Replay,
                    contentDescription = "Replay preview: ${kind.label}",
                    tint = NivasPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawMiniOutcomePreview(kind: GuidePreviewKind, progress: Float) {
    val w = size.width
    val h = size.height
    val reveal = progress.coerceIn(0f, 1f)
    val slideX = (1f - reveal) * 14f

    fun card(x: Float, y: Float, cw: Float, ch: Float, fill: Color = Color.White, border: Color = NivasOrbitBlue.copy(alpha = 0.25f)) {
        drawRoundRect(color = fill, topLeft = Offset(x, y), size = Size(cw, ch), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        drawRoundRect(color = border, topLeft = Offset(x, y), size = Size(cw, ch), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()), style = Stroke(1.dp.toPx()))
    }

    when (kind) {
        GuidePreviewKind.FIND_SOCIETY -> {
            // 3 society list rows slide in beside a magnifier ring
            val rowW = (w * 0.62f).coerceAtLeast(48f)
            for (i in 0..2) {
                val ry = i * (h / 3f) + 1f
                val alpha = ((reveal - i * 0.14f) / 0.6f).coerceIn(0.25f, 1f)
                card(slideX + i * 2f, ry, rowW, h / 3f - 3f, Color.White.copy(alpha = alpha))
                drawCircle(NivasOrbitTeal.copy(alpha = alpha), radius = 2.6.dp.toPx(), center = Offset(slideX + 6.dp.toPx() + i * 2f, ry + (h / 6f) - 1.5f))
                drawLine(NivasOrbitNavy.copy(alpha = 0.45f * alpha), Offset(slideX + 12.dp.toPx() + i * 2f, ry + (h / 6f) - 1.5f), Offset(slideX + rowW - 8.dp.toPx(), ry + (h / 6f) - 1.5f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
            // Magnifier icon gliding gently over the list
            val magX = rowW * 0.85f + 12.dp.toPx() - (1f - reveal) * 8f
            val magY = h * 0.42f
            drawCircle(NivasOrbitBlue, radius = 5.5.dp.toPx(), center = Offset(magX, magY), style = Stroke(2.dp.toPx()))
            drawLine(NivasOrbitBlue, Offset(magX + 4.dp.toPx(), magY + 4.dp.toPx()), Offset(magX + 8.dp.toPx(), magY + 8.dp.toPx()), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
        }
        GuidePreviewKind.SELECT_SOCIETY -> {
            // Society card slides forward with highlight border
            val cw = w * 0.86f
            card(slideX, 2f, cw, h - 4f, Color.White, NivasOrbitBlue.copy(alpha = 0.4f + 0.5f * reveal))
            drawCircle(NivasOrbitBlue, radius = 5.5.dp.toPx(), center = Offset(slideX + 10.dp.toPx(), h / 2f))
            drawLine(NivasOrbitNavy.copy(alpha = 0.7f), Offset(slideX + 20.dp.toPx(), h * 0.36f), Offset(slideX + cw * 0.65f, h * 0.36f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
            drawLine(NivasOrbitTeal.copy(alpha = 0.85f), Offset(slideX + 20.dp.toPx(), h * 0.66f), Offset(slideX + cw * 0.48f, h * 0.66f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        GuidePreviewKind.SIGN_IN -> {
            // Email line + password privacy dots box (door stays closed until real sign-in!)
            val cw = w * 0.88f
            card(0f, 1f, cw, h * 0.42f, Color.White, if (reveal < 0.5f) NivasWindowGlow else NivasOrbitBlue.copy(alpha = 0.3f))
            card(0f, h * 0.54f, cw, h * 0.42f, Color.White, if (reveal >= 0.5f) NivasShutterSlate else NivasOrbitBlue.copy(alpha = 0.3f))
            for (i in 0..3) {
                drawCircle(NivasShutterSlate.copy(alpha = 0.75f), radius = 1.8.dp.toPx(), center = Offset(8.dp.toPx() + i * 7.dp.toPx(), h * 0.75f))
            }
        }
        GuidePreviewKind.VISITOR_PASS, GuidePreviewKind.VISITOR_ENTRY -> {
            // Blank visitor pass form unfolds (never shows "Approved" check!)
            val fh = (h - 2f) * (0.45f + 0.55f * reveal)
            val cw = w * 0.88f
            card(slideX, 1f, cw, fh, Color.White, NivasOrbitTeal.copy(alpha = 0.7f))
            drawLine(NivasOrbitNavy.copy(alpha = 0.55f), Offset(slideX + 8.dp.toPx(), 1f + fh * 0.34f), Offset(slideX + cw * 0.52f, 1f + fh * 0.34f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawRoundRect(NivasWarning.copy(alpha = 0.25f), Offset(slideX + cw - 28.dp.toPx(), 1f + fh * 0.22f), Size(22.dp.toPx(), 8.dp.toPx()), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
            if (fh > 14f) {
                drawLine(NivasOrbitBlue.copy(alpha = 0.35f), Offset(slideX + 8.dp.toPx(), 1f + fh * 0.68f), Offset(slideX + cw * 0.72f, 1f + fh * 0.68f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        GuidePreviewKind.MAINTENANCE_BILL -> {
            // Bill sheet unfolds showing amount bar and neutral/DUE pill (no PAID checkmark!)
            val bw = w * 0.88f * (0.55f + 0.45f * reveal)
            card(0f, 1f, bw, h - 2f, Color.White, NivasOrbitBlue.copy(alpha = 0.4f))
            drawLine(NivasOrbitNavy.copy(alpha = 0.75f), Offset(8.dp.toPx(), h * 0.35f), Offset(bw * 0.48f, h * 0.35f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(NivasOrbitBlue.copy(alpha = 0.55f), Offset(8.dp.toPx(), h * 0.68f), Offset(bw * 0.34f, h * 0.68f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawRoundRect(NivasError.copy(alpha = 0.22f), Offset(bw - 24.dp.toPx(), h * 0.28f), Size(18.dp.toPx(), 9.dp.toPx()), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        }
        GuidePreviewKind.COMPLAINT_FORM -> {
            // Complaint form slides open (no tracking ID shown before submit!)
            val cw = w * 0.82f
            card(slideX, 1f, cw, h - 2f, Color.White, NivasOrbitBlue.copy(alpha = 0.4f))
            drawLine(NivasOrbitNavy.copy(alpha = 0.5f), Offset(slideX + 8.dp.toPx(), h * 0.34f), Offset(slideX + cw * 0.6f, h * 0.34f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(NivasOrbitBlue.copy(alpha = 0.35f), Offset(slideX + 8.dp.toPx(), h * 0.66f), Offset(slideX + cw * 0.76f, h * 0.66f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            // Small send arrow indicating Committee recipient
            val ax = slideX + cw + 4.dp.toPx()
            drawLine(NivasOrbitTeal, Offset(ax, h / 2f), Offset(ax + 8.dp.toPx(), h / 2f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        GuidePreviewKind.AMENITY_CALENDAR -> {
            // 4x2 calendar grid opens and highlights one available slot (no confirmed tick!)
            val cellW = (w * 0.82f) / 4f - 2.dp.toPx()
            val cellH = h / 2f - 2.dp.toPx()
            for (r in 0..1) {
                for (c in 0..3) {
                    val isSlot = r == 1 && c == 2
                    val fill = if (isSlot) lerp(Color.White, NivasOrbitTeal.copy(alpha = 0.55f), reveal) else Color.White
                    val border = if (isSlot) NivasOrbitTeal else NivasOrbitBlue.copy(alpha = 0.25f)
                    card(c * (cellW + 2.dp.toPx()), r * (cellH + 2.dp.toPx()), cellW, cellH, fill, border)
                }
            }
        }
        else -> {
            // Clean 2-row unfolding card for Entry Book, Notices, Fines, Directory, Guards, Emergency
            val cw = w * 0.88f
            for (i in 0..1) {
                val ry = i * (h / 2f) + 1f
                val alpha = ((reveal - i * 0.2f) / 0.7f).coerceIn(0.3f, 1f)
                card(slideX, ry, cw, h / 2f - 2.5f, Color.White.copy(alpha = alpha))
                val accent = when (kind) {
                    GuidePreviewKind.EMERGENCY_DIAL -> NivasError
                    GuidePreviewKind.ENTRY_BOOK -> NivasSuccess
                    GuidePreviewKind.FINES_RULES -> NivasWarning
                    else -> NivasOrbitBlue
                }
                drawCircle(accent.copy(alpha = alpha), radius = 2.6.dp.toPx(), center = Offset(slideX + 6.dp.toPx(), ry + (h / 4f) - 1.2f))
                drawLine(NivasOrbitNavy.copy(alpha = 0.55f * alpha), Offset(slideX + 13.dp.toPx(), ry + (h / 4f) - 1.2f), Offset(slideX + cw * 0.72f, ry + (h / 4f) - 1.2f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

/**
 * Non-blocking inline tour strip anchored at the top of real screens during the first visit.
 * Never overlays a popup or disables the underlying button.
 */
@Composable
fun InlineTourBanner(
    currentStep: TourStep,
    message: String,
    onSkip: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = currentStep != TourStep.DONE
    val bg by animateColorAsState(
        targetValue = if (active) NivasPrimary.copy(alpha = 0.08f) else Color.White,
        label = "tourBannerBg"
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, if (active) NivasPrimary.copy(alpha = 0.35f) else Color.LightGray.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_tour_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (active) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quick Guide • Step ${currentStep.stepNumber} of ${currentStep.totalSteps}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NivasPrimary
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = NivasOrbitNavy
                    )
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tour_skip_button")
                ) {
                    Text("Skip", color = NivasPrimary)
                }
            } else {
                Text(
                    text = "Need a walkthrough of the buttons?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onReplay,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tour_replay_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp), tint = NivasPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Replay Tour", color = NivasPrimary)
                }
            }
        }
    }
}
