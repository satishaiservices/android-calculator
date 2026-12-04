package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.ui.AppDestination
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.util.HapticHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GanakayantramTopBar(
    destination: AppDestination,
    isDarkTheme: Boolean,
    themeMode: ThemeMode,
    compact: Boolean,
    haptic: HapticHelper,
    onToggleDestination: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleThemeOverride: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeTooltipText = when (themeMode) {
        ThemeMode.AUTO -> if (isDarkTheme) {
            "Auto Night (6 PM–6 AM) • Tap to switch to Day"
        } else {
            "Auto Day (6 AM–6 PM) • Tap to switch to Night"
        }
        ThemeMode.MANUAL_DAY -> "Manual Day Override • Tap to switch to Night"
        ThemeMode.MANUAL_NIGHT -> "Manual Night Override • Tap to switch to Day"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 3.dp else 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand: Mini Logo + Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            GanakayantramMiniLogo(size = if (compact) 24.dp else 30.dp)
            Column {
                Text(
                    text = "Gaṇakayantram",
                    fontSize = if (compact) 15.sp else 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    val modeSub = when (themeMode) {
                        ThemeMode.AUTO -> if (isDarkTheme) "Auto • Night (6PM–6AM)" else "Auto • Day (6AM–6PM)"
                        ThemeMode.MANUAL_DAY -> "Manual • Day"
                        ThemeMode.MANUAL_NIGHT -> "Manual • Night"
                    }
                    Text(
                        text = modeSub,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        // Right Controls: Mode Switcher Chip + History + Theme Toggle + About
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val isConverter = destination == AppDestination.CONVERTER
            Surface(
                onClick = {
                    haptic.tick()
                    onToggleDestination()
                },
                shape = RoundedCornerShape(50),
                color = if (isConverter) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 10.dp else 10.dp,
                        vertical = if (compact) 5.dp else 6.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isConverter) Icons.Rounded.Calculate else Icons.Rounded.SwapHoriz,
                        contentDescription = if (isConverter) "Switch to Calculator" else "Switch to Unit & Base Converter",
                        tint = if (isConverter) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isConverter) "Calc" else "Convert",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isConverter) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }

            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier.size(if (compact) 34.dp else 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "Calculation History",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                )
            }

            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip {
                        Text(themeTooltipText)
                    }
                },
                state = rememberTooltipState()
            ) {
                IconButton(
                    onClick = {
                        haptic.tick()
                        onToggleThemeOverride()
                    },
                    modifier = Modifier.size(if (compact) 34.dp else 40.dp)
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = themeTooltipText,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenAbout,
                modifier = Modifier.size(if (compact) 34.dp else 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "About Gaṇakayantram",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                )
            }
        }
    }
}
