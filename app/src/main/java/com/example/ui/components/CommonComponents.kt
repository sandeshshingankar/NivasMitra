package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppScreen
import com.example.data.UserRole
import com.example.ui.theme.NivasErrorContainer
import com.example.ui.theme.NivasNavyBar
import com.example.ui.theme.NivasOnErrorContainer
import com.example.ui.theme.NivasOnNavyBar
import com.example.ui.theme.NivasOnSocietySlate
import com.example.ui.theme.NivasOnSuccessContainer
import com.example.ui.theme.NivasOnWarningContainer
import com.example.ui.theme.NivasPrimary
import com.example.ui.theme.NivasSocietySlate
import com.example.ui.theme.NivasSuccessContainer
import com.example.ui.theme.NivasSurfaceContainerLow
import com.example.ui.theme.NivasWarningContainer

@Composable
fun NivasTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    trailingLabel: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String = "Action",
    trailingTestTag: String = "top_bar_trailing_button"
) {
    Surface(
        color = NivasNavyBar,
        contentColor = NivasOnNavyBar,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = backContentDescription,
                        tint = NivasOnNavyBar
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NivasOnNavyBar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = NivasOnNavyBar.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingIcon != null && onTrailingClick != null) {
                IconButton(
                    onClick = onTrailingClick,
                    modifier = Modifier.testTag(trailingTestTag)
                ) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = trailingContentDescription,
                        tint = NivasOnNavyBar
                    )
                }
            } else if (!trailingLabel.isNullOrBlank() && onTrailingClick != null) {
                Surface(
                    onClick = onTrailingClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(trailingTestTag)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = trailingLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = NivasOnNavyBar,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SocietyLogo(
    societyId: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val resId = if (societyId == "sara-kasturi") {
        R.drawable.img_sara_kasturi_logo
    } else {
        R.drawable.img_nivasmitra_logo
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = if (societyId == "sara-kasturi") "Sara Kasturi Residential Society logo" else "NivasMitra logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
    )
}

@Composable
fun NivasMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tourHighlight: Boolean = false
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) NivasSocietySlate else NivasSocietySlate.copy(alpha = 0.65f),
        contentColor = NivasOnSocietySlate,
        shadowElevation = if (enabled) 2.dp else 0.dp,
        border = if (tourHighlight) BorderStroke(2.dp, NivasPrimary) else null,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NivasOnSocietySlate,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NivasOnSocietySlate
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = NivasOnSocietySlate.copy(alpha = 0.85f)
                        )
                    }
                }
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NivasWarningContainer,
                        contentColor = NivasOnWarningContainer
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (enabled) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open $title",
                        tint = NivasOnSocietySlate
                    )
                }
            }
        }
    }
}

enum class BadgeTone { SUCCESS, WARNING, ERROR, INFO, NEUTRAL }

@Composable
fun StatusBadge(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        BadgeTone.SUCCESS -> NivasSuccessContainer to NivasOnSuccessContainer
        BadgeTone.WARNING -> NivasWarningContainer to NivasOnWarningContainer
        BadgeTone.ERROR -> NivasErrorContainer to NivasOnErrorContainer
        BadgeTone.INFO -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        BadgeTone.NEUTRAL -> NivasSurfaceContainerLow to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        contentColor = fg,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun FloatingAssistantButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(62.dp)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .testTag("floating_ai_assistant_button")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_assistant_bot),
            contentDescription = "Open NivasMitra AI Assistant",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
        )
    }
}

data class NavTabItem(
    val label: String,
    val icon: ImageVector,
    val target: AppScreen,
    val testTag: String
)

@Composable
fun NivasBottomBar(
    role: UserRole,
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit
) {
    val tabs = when (role) {
        UserRole.RESIDENT -> listOf(
            NavTabItem("Home", Icons.Filled.Home, AppScreen.OwnerDashboard, "nav_home"),
            NavTabItem("Visitors", Icons.Filled.Group, AppScreen.MyVisitors, "nav_visitors"),
            NavTabItem("Bills", Icons.Filled.ReceiptLong, AppScreen.MyMaintenance, "nav_bills"),
            NavTabItem("Notices", Icons.Filled.Campaign, AppScreen.Notices, "nav_notices")
        )
        UserRole.GUARD -> listOf(
            NavTabItem("Home", Icons.Filled.Home, AppScreen.GuardDashboard, "nav_home"),
            NavTabItem("New Entry", Icons.Filled.PersonAdd, AppScreen.NewVisitorEntry, "nav_new_entry"),
            NavTabItem("Logs", Icons.Filled.History, AppScreen.EntryLogs, "nav_logs"),
            NavTabItem("Notices", Icons.Filled.Campaign, AppScreen.Notices, "nav_notices")
        )
        UserRole.ADMIN -> listOf(
            NavTabItem("Home", Icons.Filled.Home, AppScreen.AdminDashboard, "nav_home"),
            NavTabItem("Flats", Icons.Filled.Apartment, AppScreen.UserManagement, "nav_flats"),
            NavTabItem("Issues", Icons.Filled.ReportProblem, AppScreen.Complaints, "nav_complaints"),
            NavTabItem("Notices", Icons.Filled.Campaign, AppScreen.Notices, "nav_notices")
        )
    }

    NavigationBar(
        containerColor = Color.White,
        contentColor = NivasPrimary,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        tabs.forEach { tab ->
            val selected = currentScreen == tab.target
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.target) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NivasPrimary,
                    selectedTextColor = NivasPrimary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

@Composable
fun LoadingBanner(text: String = "Loading society data...") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            strokeWidth = 2.5.dp,
            color = NivasPrimary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NivasErrorContainer,
        contentColor = NivasOnErrorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp)
        )
    }
}
