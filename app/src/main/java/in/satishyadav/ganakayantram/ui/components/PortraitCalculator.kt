package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.ui.CalculatorUiState
import `in`.satishyadav.ganakayantram.ui.theme.LocalCalculatorKeyColors
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.util.HapticHelper

private enum class PortraitKeyKind {
    NUMERAL,
    OPERATOR,
    EQUALS,
    UTILITY,
    CLEAR
}

@Composable
fun PortraitCalculator(
    state: CalculatorUiState,
    haptic: HapticHelper,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onParenthesis: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryStore: () -> Unit,
    onCopyResult: (String) -> Unit,
    onToggleThemeOverride: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    val backgroundColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(300),
        label = "portraitBg"
    )
    val keypadSurfaceColor by animateColorAsState(
        targetValue = keyColors.keypadSurface,
        animationSpec = tween(300),
        label = "portraitKeypad"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GanakayantramMiniLogo(size = 30.dp)
                Column {
                    Text(
                        text = "Gaṇakayantram",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val modeLabel = when (state.themeMode) {
                        ThemeMode.AUTO -> if (state.isDarkTheme) "Auto • Night" else "Auto • Day"
                        ThemeMode.MANUAL_DAY -> "Manual • Day"
                        ThemeMode.MANUAL_NIGHT -> "Manual • Night"
                    }
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenHistory) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Calculation History",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = {
                    haptic.tick()
                    onToggleThemeOverride()
                }) {
                    Icon(
                        imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (state.isDarkTheme) "Switch to Day Theme" else "Switch to Night Theme",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                IconButton(onClick = onOpenAbout) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "About Gaṇakayantram",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // 2-Line Display Area
        PortraitDisplay(
            state = state,
            onCopyResult = onCopyResult,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.34f)
                .padding(horizontal = 20.dp, vertical = 4.dp)
        )

        // Memory Row (MC, MR, M+, M-, MS)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MemoryPill("MC", enabled = state.hasMemory, modifier = Modifier.weight(1f)) {
                haptic.tick()
                onMemoryClear()
            }
            MemoryPill("MR", enabled = state.hasMemory, modifier = Modifier.weight(1f)) {
                haptic.tick()
                onMemoryRecall()
            }
            MemoryPill("M+", enabled = true, modifier = Modifier.weight(1f)) {
                haptic.tick()
                onMemoryAdd()
            }
            MemoryPill("M-", enabled = true, modifier = Modifier.weight(1f)) {
                haptic.tick()
                onMemorySubtract()
            }
            MemoryPill("MS", enabled = true, modifier = Modifier.weight(1f)) {
                haptic.tick()
                onMemoryStore()
            }
        }

        // Spacious Arithmetic Keypad
        Surface(
            color = keypadSurfaceColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.66f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rowMod = Modifier
                    .fillMaxWidth()
                    .weight(1f)

                Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PortraitKey("AC", PortraitKeyKind.CLEAR, Modifier.weight(1f)) {
                        haptic.tick(isStrong = true)
                        onClearAll()
                    }
                    PortraitIconKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace (Hold to Clear)",
                        kind = PortraitKeyKind.UTILITY,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.tick()
                            onBackspace()
                        },
                        onLongClick = {
                            haptic.tick(isStrong = true)
                            onClearAll()
                        }
                    )
                    PortraitKey("( )", PortraitKeyKind.UTILITY, Modifier.weight(1f)) {
                        haptic.tick()
                        onParenthesis()
                    }
                    PortraitKey("÷", PortraitKeyKind.OPERATOR, Modifier.weight(1f)) {
                        haptic.tick()
                        onOperator("÷")
                    }
                }

                Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PortraitKey("7", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("7") }
                    PortraitKey("8", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("8") }
                    PortraitKey("9", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("9") }
                    PortraitKey("×", PortraitKeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("×") }
                }

                Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PortraitKey("4", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("4") }
                    PortraitKey("5", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("5") }
                    PortraitKey("6", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("6") }
                    PortraitKey("−", PortraitKeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("−") }
                }

                Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PortraitKey("1", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("1") }
                    PortraitKey("2", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("2") }
                    PortraitKey("3", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("3") }
                    PortraitKey("+", PortraitKeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("+") }
                }

                Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PortraitKey("%", PortraitKeyKind.UTILITY, Modifier.weight(1f)) { haptic.tick(); onPostfix("%") }
                    PortraitKey("0", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("0") }
                    PortraitKey(".", PortraitKeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDecimal() }
                    PortraitKey("=", PortraitKeyKind.EQUALS, Modifier.weight(1f)) {
                        haptic.tick(isStrong = true)
                        onEvaluate()
                    }
                }

                // Subtle +/- & Rotate hint footer row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            haptic.tick()
                            onToggleSign()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = keyColors.utilityContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "+/− Sign",
                            style = MaterialTheme.typography.labelMedium,
                            color = keyColors.utilityContent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "Rotate for fx-991MS & India Finance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitDisplay(
    state: CalculatorUiState,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val exprScroll = rememberScrollState()
    LaunchedEffect(state.expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.hasMemory) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (state.charCount > 180) {
                Text(
                    text = "${state.charCount}/${state.maxLength}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.charCount >= state.maxLength) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            // Line 1: Scrollable / auto-shrinking expression line
            val exprFontSize = when {
                state.expression.length <= 12 -> 34.sp
                state.expression.length <= 20 -> 28.sp
                state.expression.length <= 32 -> 22.sp
                else -> 18.sp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = state.expression.ifEmpty { "0" },
                    fontSize = exprFontSize,
                    fontWeight = if (state.justEvaluated) FontWeight.Normal else FontWeight.Medium,
                    color = when {
                        state.expression.isEmpty() -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f)
                        state.justEvaluated -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onBackground
                    },
                    maxLines = 1,
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Line 2: Evaluated Bold Result (tap to copy) or Live Real-Time Preview or Error
            when {
                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                state.justEvaluated && state.evaluatedDisplay.isNotEmpty() -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onCopyResult(state.evaluatedDisplay) }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                        val resFontSize = when {
                            state.evaluatedDisplay.length <= 10 -> 44.sp
                            state.evaluatedDisplay.length <= 16 -> 34.sp
                            else -> 26.sp
                        }
                        Text(
                            text = state.evaluatedDisplay,
                            fontSize = resFontSize,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                state.previewResult != null -> {
                    Text(
                        text = "= ${state.previewResult}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    Spacer(modifier = Modifier.height(34.dp))
                }
            }
        }
    }
}

@Composable
private fun MemoryPill(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = keyColors.utilityContainer.copy(alpha = if (enabled) 0.9f else 0.35f),
        modifier = modifier.height(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) keyColors.utilityContent else keyColors.utilityContent.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun PortraitKey(
    label: String,
    kind: PortraitKeyKind,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(75),
        label = "pKeyScale"
    )

    val (container, content) = resolvePortraitColors(kind, keyColors)
    val shape = RoundedCornerShape(20.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = container,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = when {
                    label == "=" || label == "+" || label == "−" || label == "×" || label == "÷" -> 28.sp
                    label.length > 2 -> 18.sp
                    else -> 24.sp
                },
                fontWeight = if (kind == PortraitKeyKind.EQUALS || kind == PortraitKeyKind.OPERATOR) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                },
                color = content
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PortraitIconKey(
    icon: ImageVector,
    contentDescription: String,
    kind: PortraitKeyKind,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(75),
        label = "pIconScale"
    )
    val (container, content) = resolvePortraitColors(kind, keyColors)
    val shape = RoundedCornerShape(20.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(container)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = content,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun resolvePortraitColors(
    kind: PortraitKeyKind,
    keyColors: `in`.satishyadav.ganakayantram.ui.theme.CalculatorKeyColors
): Pair<Color, Color> = when (kind) {
    PortraitKeyKind.NUMERAL -> keyColors.numeralContainer to keyColors.numeralContent
    PortraitKeyKind.OPERATOR -> keyColors.operatorContainer to keyColors.operatorContent
    PortraitKeyKind.EQUALS -> keyColors.equalsContainer to keyColors.equalsContent
    PortraitKeyKind.UTILITY -> keyColors.utilityContainer to keyColors.utilityContent
    PortraitKeyKind.CLEAR -> keyColors.clearContainer to keyColors.clearContent
}
