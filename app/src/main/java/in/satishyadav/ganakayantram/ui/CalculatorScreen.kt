package `in`.satishyadav.ganakayantram.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.domain.AngleUnit
import `in`.satishyadav.ganakayantram.ui.components.AboutModal
import `in`.satishyadav.ganakayantram.ui.components.GanakayantramMiniLogo
import `in`.satishyadav.ganakayantram.ui.components.HistorySheet
import `in`.satishyadav.ganakayantram.ui.theme.LocalCalculatorKeyColors
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.util.HapticHelper

private enum class KeyKind {
    NUMERAL,
    OPERATOR,
    EQUALS,
    UTILITY,
    CLEAR
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onParenthesis: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onToggleThemeOverride: () -> Unit,
    onResetThemeToAuto: () -> Unit,
    onUseHistoryExpression: (String) -> Unit,
    onUseHistoryResult: (String) -> Unit,
    onDeleteHistoryEntry: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current
    val haptic = remember(context) { HapticHelper(context) }
    val keyColors = LocalCalculatorKeyColors.current

    var showHistorySheet by remember { mutableStateOf(false) }
    var showAboutModal by remember { mutableStateOf(false) }

    val backgroundColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(350),
        label = "bg"
    )
    val keypadSurfaceColor by animateColorAsState(
        targetValue = keyColors.keypadSurface,
        animationSpec = tween(350),
        label = "keypadSurface"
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                IconButton(onClick = { showHistorySheet = true }) {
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

                IconButton(onClick = { showAboutModal = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "About Gaṇakayantram",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Display Panel
        CalculatorDisplay(
            state = state,
            onBackspace = {
                haptic.tick()
                onBackspace()
            },
            onToggleAngleUnit = {
                haptic.tick()
                onToggleAngleUnit()
            },
            onToggleScientific = {
                haptic.tick()
                onToggleScientific()
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.36f)
                .padding(horizontal = 20.dp, vertical = 6.dp)
        )

        // Keypad Container
        Surface(
            color = keypadSurfaceColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.64f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Expandable Scientific Strip
                AnimatedVisibility(
                    visible = state.isScientificExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScientificChip("sin", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("sin(")
                            }
                            ScientificChip("cos", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("cos(")
                            }
                            ScientificChip("tan", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("tan(")
                            }
                            ScientificChip("ln", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("ln(")
                            }
                            ScientificChip("log", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("log(")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScientificChip("√", Modifier.weight(1f)) {
                                haptic.tick()
                                onFunction("√(")
                            }
                            ScientificChip("^", Modifier.weight(1f)) {
                                haptic.tick()
                                onOperator("^")
                            }
                            ScientificChip("π", Modifier.weight(1f)) {
                                haptic.tick()
                                onConstant("π")
                            }
                            ScientificChip("e", Modifier.weight(1f)) {
                                haptic.tick()
                                onConstant("e")
                            }
                            ScientificChip("!", Modifier.weight(1f)) {
                                haptic.tick()
                                onPostfix("!")
                            }
                        }
                    }
                }

                // Main 5x4 Keypad Grid
                val rowModifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)

                Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcKey("AC", KeyKind.CLEAR, Modifier.weight(1f)) {
                        haptic.tick(isStrong = true)
                        onClearAll()
                    }
                    CalcKey("( )", KeyKind.UTILITY, Modifier.weight(1f)) {
                        haptic.tick()
                        onParenthesis()
                    }
                    CalcKey("%", KeyKind.UTILITY, Modifier.weight(1f)) {
                        haptic.tick()
                        onPostfix("%")
                    }
                    CalcKey("÷", KeyKind.OPERATOR, Modifier.weight(1f)) {
                        haptic.tick()
                        onOperator("÷")
                    }
                }

                Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcKey("7", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("7") }
                    CalcKey("8", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("8") }
                    CalcKey("9", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("9") }
                    CalcKey("×", KeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("×") }
                }

                Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcKey("4", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("4") }
                    CalcKey("5", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("5") }
                    CalcKey("6", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("6") }
                    CalcKey("−", KeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("−") }
                }

                Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcKey("1", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("1") }
                    CalcKey("2", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("2") }
                    CalcKey("3", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("3") }
                    CalcKey("+", KeyKind.OPERATOR, Modifier.weight(1f)) { haptic.tick(); onOperator("+") }
                }

                Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcKey("±", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onToggleSign() }
                    CalcKey("0", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDigit("0") }
                    CalcKey(".", KeyKind.NUMERAL, Modifier.weight(1f)) { haptic.tick(); onDecimal() }
                    CalcKey("=", KeyKind.EQUALS, Modifier.weight(1f)) {
                        haptic.tick(isStrong = true)
                        onEvaluate()
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        HistorySheet(
            history = state.history,
            onDismiss = { showHistorySheet = false },
            onSelectExpression = onUseHistoryExpression,
            onSelectResult = onUseHistoryResult,
            onDeleteEntry = onDeleteHistoryEntry,
            onClearAll = onClearHistory
        )
    }

    if (showAboutModal) {
        AboutModal(
            themeMode = state.themeMode,
            onResetThemeToAuto = onResetThemeToAuto,
            onDismiss = { showAboutModal = false }
        )
    }
}

@Composable
private fun CalculatorDisplay(
    state: CalculatorUiState,
    onBackspace: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onToggleScientific: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(state.expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Status & Utility Pill Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onToggleScientific,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Scientific",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = if (state.isScientificExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.isScientificExpanded) {
                    Surface(
                        onClick = onToggleAngleUnit,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (state.angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.charCount > 200) {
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

                IconButton(
                    onClick = onBackspace,
                    enabled = state.expression.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = if (state.expression.isNotEmpty()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        }
                    )
                }
            }
        }

        // Expression & Live Result
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            val exprFontSize = when {
                state.expression.length <= 10 -> 48.sp
                state.expression.length <= 16 -> 38.sp
                state.expression.length <= 24 -> 30.sp
                else -> 24.sp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = state.expression.ifEmpty { "0" },
                    fontSize = exprFontSize,
                    fontWeight = FontWeight.Medium,
                    color = if (state.expression.isEmpty()) {
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val subText = state.errorMessage ?: state.previewResult?.let { "= $it" } ?: ""
            val subColor = if (state.errorMessage != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }

            Text(
                text = subText,
                fontSize = if (state.errorMessage != null) 15.sp else 24.sp,
                fontWeight = if (state.errorMessage != null) FontWeight.Medium else FontWeight.Normal,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ScientificChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = keyColors.utilityContainer,
        modifier = modifier.height(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = keyColors.utilityContent
            )
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    kind: KeyKind,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(80),
        label = "keyScale"
    )

    val containerColor: Color
    val contentColor: Color
    when (kind) {
        KeyKind.NUMERAL -> {
            containerColor = keyColors.numeralContainer
            contentColor = keyColors.numeralContent
        }
        KeyKind.OPERATOR -> {
            containerColor = keyColors.operatorContainer
            contentColor = keyColors.operatorContent
        }
        KeyKind.EQUALS -> {
            containerColor = keyColors.equalsContainer
            contentColor = keyColors.equalsContent
        }
        KeyKind.UTILITY -> {
            containerColor = keyColors.utilityContainer
            contentColor = keyColors.utilityContent
        }
        KeyKind.CLEAR -> {
            containerColor = keyColors.clearContainer
            contentColor = keyColors.clearContent
        }
    }

    val shape = RoundedCornerShape(20.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        tonalElevation = if (kind == KeyKind.EQUALS) 2.dp else 0.dp,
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
                fontWeight = if (kind == KeyKind.EQUALS || kind == KeyKind.OPERATOR) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                },
                color = contentColor
            )
        }
    }
}
