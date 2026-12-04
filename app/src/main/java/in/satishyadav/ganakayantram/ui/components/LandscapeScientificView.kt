package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.domain.CalcMode
import `in`.satishyadav.ganakayantram.domain.DisplayFormat
import `in`.satishyadav.ganakayantram.ui.CalculatorUiState
import `in`.satishyadav.ganakayantram.ui.LandscapeTab
import `in`.satishyadav.ganakayantram.ui.ScientificSheet
import `in`.satishyadav.ganakayantram.ui.theme.LocalCalculatorKeyColors
import `in`.satishyadav.ganakayantram.util.HapticHelper

@Composable
fun LandscapeCalculatorWorkspace(
    state: CalculatorUiState,
    haptic: HapticHelper,
    onSelectTab: (LandscapeTab) -> Unit,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onToken: (String, Boolean) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleShift: () -> Unit,
    onToggleAlpha: () -> Unit,
    onToggleHyp: () -> Unit,
    onToggleSto: () -> Unit,
    onToggleRcl: () -> Unit,
    onVariableKey: (String) -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onReplayUp: () -> Unit,
    onReplayDown: () -> Unit,
    onCycleAngleUnit: () -> Unit,
    onShiftEng: (Int) -> Unit,
    onToggleSd: () -> Unit,
    onFractionKey: () -> Unit,
    onDmsKey: () -> Unit,
    onTogglePolarComplex: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onAddCurrentToSd: () -> Unit,
    onOpenSheet: (ScientificSheet) -> Unit,
    onOpenSheetWithConstTab: (Int) -> Unit,
    onCopyResult: (String) -> Unit,
    onSendFinanceToCalc: (String) -> Unit,
    onToggleThemeOverride: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        // Compact Landscape Header with Mode Switcher (fx-991MS | India Finance)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GanakayantramMiniLogo(size = 24.dp)
                Text(
                    text = "Gaṇakayantram",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(modifier = Modifier.padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TabPill(
                            label = "fx-991MS",
                            icon = Icons.Rounded.Functions,
                            selected = state.landscapeTab == LandscapeTab.SCIENTIFIC,
                            onClick = { onSelectTab(LandscapeTab.SCIENTIFIC) }
                        )
                        TabPill(
                            label = "India Finance",
                            icon = Icons.Rounded.CurrencyRupee,
                            selected = state.landscapeTab == LandscapeTab.INDIA_FINANCE,
                            onClick = { onSelectTab(LandscapeTab.INDIA_FINANCE) }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenHistory, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = "History", modifier = Modifier.size(19.dp))
                }
                IconButton(
                    onClick = { haptic.tick(); onToggleThemeOverride() },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onOpenAbout, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Info, contentDescription = "About", modifier = Modifier.size(19.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (state.landscapeTab == LandscapeTab.INDIA_FINANCE) {
            IndiaFinanceView(
                initialAmount = state.lastScalarValue?.toPlainString(),
                onCopyValue = onCopyResult,
                onSendToCalculator = onSendFinanceToCalc,
                modifier = Modifier.fillMaxSize()
            )
            return@Column
        }

        // 2-Line S-V.P.A.M. Display Panel
        SvPamDisplay(
            state = state,
            onCycleAngleUnit = onCycleAngleUnit,
            onOpenMode = { onOpenSheet(ScientificSheet.MODE_PICKER) },
            onOpenDisp = { onOpenSheet(ScientificSheet.DISPLAY_FORMAT) },
            onCopyResult = onCopyResult
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Casio fx-991MS Dual-Block Keypad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // LEFT BLOCK: Scientific Keys + Alpha Variables + Replay/Control
            Surface(
                color = keyColors.keypadSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1.38f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Control & Replay Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.9f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FxKey(
                            primary = "SHIFT",
                            bg = if (state.shiftActive) MaterialTheme.colorScheme.tertiary else keyColors.utilityContainer,
                            fg = if (state.shiftActive) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1.1f)
                        ) { haptic.tick(); onToggleShift() }

                        FxKey(
                            primary = "ALPHA",
                            bg = if (state.alphaActive) MaterialTheme.colorScheme.primary else keyColors.utilityContainer,
                            fg = if (state.alphaActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1.1f)
                        ) { haptic.tick(); onToggleAlpha() }

                        FxKey("◀", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(0.8f)) {
                            haptic.tick(); onMoveLeft()
                        }
                        FxKey("▲", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(0.8f)) {
                            haptic.tick(); onReplayUp()
                        }
                        FxKey("▼", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(0.8f)) {
                            haptic.tick(); onReplayDown()
                        }
                        FxKey("▶", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(0.8f)) {
                            haptic.tick(); onMoveRight()
                        }
                        FxKey("MODE", secondary = "CLR", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1.05f)) {
                            haptic.tick()
                            if (state.shiftActive) onClearAll() else onOpenSheet(ScientificSheet.MODE_PICKER)
                        }
                        FxKey(
                            primary = if (state.shiftActive) "CONV" else "CONST",
                            secondary = "CONV",
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1.1f)
                        ) {
                            haptic.tick()
                            onOpenSheetWithConstTab(if (state.shiftActive) 1 else 0)
                            onOpenSheet(ScientificSheet.CONST_CONV)
                        }
                    }

                    // Scientific Row 1
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("x⁻¹", secondary = "x!", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.shiftActive) onPostfix("!") else onToken("^-1", false)
                        }
                        FxKey("nCr", secondary = "nPr", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "P" else "C", false)
                        }
                        FxKey("Pol(", secondary = "Rec(", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "Rec(" else "Pol(", true)
                        }
                        FxKey("x³", secondary = "∛", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.shiftActive) onToken("∛(", true) else onToken("^3", false)
                        }
                        FxKey("x²", secondary = "√", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.shiftActive) onToken("√(", true) else onToken("^2", false)
                        }
                        FxKey("xʸ", secondary = "ˣ√", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "ˣ√" else "^", false)
                        }
                    }

                    // Scientific Row 2
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("a b/c", secondary = "d/c", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick(); onFractionKey()
                        }
                        FxKey("°′″", secondary = "B", shiftActive = state.shiftActive, alphaActive = state.alphaActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("B") else onDmsKey()
                        }
                        FxKey("hyp", secondary = "C", alphaActive = state.alphaActive, bg = if (state.hypActive) MaterialTheme.colorScheme.tertiary else keyColors.utilityContainer, fg = if (state.hypActive) MaterialTheme.colorScheme.onTertiary else keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("C") else onToggleHyp()
                        }
                        FxKey(
                            primary = if (state.hypActive) "sinh" else "sin",
                            secondary = if (state.alphaActive) "D" else if (state.hypActive) "asinh" else "sin⁻¹",
                            shiftActive = state.shiftActive,
                            alphaActive = state.alphaActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            when {
                                state.alphaActive -> onVariableKey("D")
                                state.hypActive && state.shiftActive -> onToken("asinh(", true)
                                state.hypActive -> onToken("sinh(", true)
                                state.shiftActive -> onToken("asin(", true)
                                else -> onToken("sin(", true)
                            }
                        }
                        FxKey(
                            primary = if (state.hypActive) "cosh" else "cos",
                            secondary = if (state.alphaActive) "E" else if (state.hypActive) "acosh" else "cos⁻¹",
                            shiftActive = state.shiftActive,
                            alphaActive = state.alphaActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            when {
                                state.alphaActive -> onVariableKey("E")
                                state.hypActive && state.shiftActive -> onToken("acosh(", true)
                                state.hypActive -> onToken("cosh(", true)
                                state.shiftActive -> onToken("acos(", true)
                                else -> onToken("cos(", true)
                            }
                        }
                        FxKey(
                            primary = if (state.hypActive) "tanh" else "tan",
                            secondary = if (state.alphaActive) "F" else if (state.hypActive) "atanh" else "tan⁻¹",
                            shiftActive = state.shiftActive,
                            alphaActive = state.alphaActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            when {
                                state.alphaActive -> onVariableKey("F")
                                state.hypActive && state.shiftActive -> onToken("atanh(", true)
                                state.hypActive -> onToken("tanh(", true)
                                state.shiftActive -> onToken("atan(", true)
                                else -> onToken("tan(", true)
                            }
                        }
                    }

                    // Scientific Row 3
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("log", secondary = "10ˣ", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "10^(" else "log(", true)
                        }
                        FxKey("ln", secondary = "eˣ", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "e^(" else "ln(", true)
                        }
                        FxKey("Abs", secondary = "A", alphaActive = state.alphaActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("A") else onToken("abs(", true)
                        }
                        FxKey("CALC", secondary = "SOLVE", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onOpenSheet(ScientificSheet.CALC_SOLVE)
                        }
                        FxKey("∫dx", secondary = "d/dx", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onToken(if (state.shiftActive) "ddx(" else "∫(", true)
                        }
                        FxKey("ENG", secondary = "←ENG", shiftActive = state.shiftActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            onShiftEng(if (state.shiftActive) -1 else 1)
                        }
                    }

                    // Scientific Row 4
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey(
                            primary = if (state.shiftActive) "STO" else "RCL",
                            secondary = "STO",
                            bg = if (state.stoActive || state.rclActive) MaterialTheme.colorScheme.tertiary else keyColors.utilityContainer,
                            fg = if (state.stoActive || state.rclActive) MaterialTheme.colorScheme.onTertiary else keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            if (state.shiftActive) onToggleSto() else onToggleRcl()
                        }
                        FxKey("(", secondary = "A", alphaActive = state.alphaActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("A") else onToken("(", true)
                        }
                        FxKey(")", secondary = "X", alphaActive = state.alphaActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("X") else onToken(")", false)
                        }
                        FxKey(",", secondary = "Y", alphaActive = state.alphaActive, bg = keyColors.utilityContainer, fg = keyColors.utilityContent, modifier = Modifier.weight(1f)) {
                            haptic.tick()
                            if (state.alphaActive) onVariableKey("Y") else onToken(",", false)
                        }
                        FxKey(
                            primary = if (state.calcMode == CalcMode.CMPLX) "i" else "S↔D",
                            secondary = if (state.calcMode == CalcMode.CMPLX) "∠" else "Conjg",
                            shiftActive = state.shiftActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            when {
                                state.calcMode == CalcMode.CMPLX && state.shiftActive -> onToken("∠", false)
                                state.calcMode == CalcMode.CMPLX -> onToken("i", true)
                                state.shiftActive -> onToken("conjg(", true)
                                else -> onToggleSd()
                            }
                        }
                        FxKey(
                            primary = if (state.calcMode == CalcMode.SD || state.calcMode == CalcMode.REG) "DT" else "M+",
                            secondary = "M− / M",
                            shiftActive = state.shiftActive,
                            alphaActive = state.alphaActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            when {
                                state.alphaActive -> onVariableKey("M")
                                state.stoActive || state.rclActive -> onVariableKey("M")
                                state.calcMode == CalcMode.SD || state.calcMode == CalcMode.REG -> onAddCurrentToSd()
                                state.shiftActive -> onMemorySubtract()
                                else -> onMemoryAdd()
                            }
                        }
                    }

                    // Quick Variable / Constant Strip (A..F, X, Y, π, e, Ran#)
                    Row(modifier = Modifier.fillMaxWidth().weight(0.75f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("A", "B", "C", "D", "E", "F", "X", "Y").forEach { v ->
                            FxKey(
                                primary = v,
                                bg = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                fg = MaterialTheme.colorScheme.primary,
                                fontSizeSp = 11,
                                modifier = Modifier.weight(1f)
                            ) {
                                haptic.tick()
                                onVariableKey(v)
                            }
                        }
                        FxKey("π", bg = MaterialTheme.colorScheme.background.copy(alpha = 0.7f), fg = MaterialTheme.colorScheme.tertiary, fontSizeSp = 12, modifier = Modifier.weight(1f)) {
                            haptic.tick(); onToken("π", true)
                        }
                        FxKey("e", bg = MaterialTheme.colorScheme.background.copy(alpha = 0.7f), fg = MaterialTheme.colorScheme.tertiary, fontSizeSp = 12, modifier = Modifier.weight(1f)) {
                            haptic.tick(); onToken("e", true)
                        }
                        FxKey("Ran#", bg = MaterialTheme.colorScheme.background.copy(alpha = 0.7f), fg = MaterialTheme.colorScheme.onSurfaceVariant, fontSizeSp = 9, modifier = Modifier.weight(1.2f)) {
                            haptic.tick(); onToken("Ran#", true)
                        }
                    }
                }
            }

            // RIGHT BLOCK: fx-991MS Numeric & Arithmetic Pad (4 rows x 5 cols)
            Surface(
                color = keyColors.keypadSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val rowMod = Modifier.fillMaxWidth().weight(1f)

                    Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("7", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("7") }
                        FxKey("8", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("8") }
                        FxKey("9", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("9") }
                        FxKey(
                            primary = "DEL",
                            bg = keyColors.clearContainer,
                            fg = keyColors.clearContent,
                            fontSizeSp = 13,
                            modifier = Modifier.weight(1f),
                            onLongClick = { haptic.tick(isStrong = true); onClearAll() }
                        ) { haptic.tick(); onBackspace() }
                        FxKey("AC", bg = keyColors.clearContainer, fg = keyColors.clearContent, fontSizeSp = 13, modifier = Modifier.weight(1f)) {
                            haptic.tick(isStrong = true); onClearAll()
                        }
                    }

                    Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("4", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("4") }
                        FxKey("5", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("5") }
                        FxKey("6", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("6") }
                        FxKey("×", bg = keyColors.operatorContainer, fg = keyColors.operatorContent, fontSizeSp = 18, modifier = Modifier.weight(1f)) { haptic.tick(); onOperator("×") }
                        FxKey("÷", bg = keyColors.operatorContainer, fg = keyColors.operatorContent, fontSizeSp = 18, modifier = Modifier.weight(1f)) { haptic.tick(); onOperator("÷") }
                    }

                    Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("1", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("1") }
                        FxKey("2", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("2") }
                        FxKey("3", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("3") }
                        FxKey("+", bg = keyColors.operatorContainer, fg = keyColors.operatorContent, fontSizeSp = 18, modifier = Modifier.weight(1f)) { haptic.tick(); onOperator("+") }
                        FxKey("−", bg = keyColors.operatorContainer, fg = keyColors.operatorContent, fontSizeSp = 18, modifier = Modifier.weight(1f)) { haptic.tick(); onOperator("−") }
                    }

                    Row(modifier = rowMod, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FxKey("0", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 17, modifier = Modifier.weight(1f)) { haptic.tick(); onDigit("0") }
                        FxKey(".", bg = keyColors.numeralContainer, fg = keyColors.numeralContent, fontSizeSp = 18, modifier = Modifier.weight(1f)) { haptic.tick(); onDecimal() }
                        FxKey("×10ˣ", secondary = "EXP", bg = keyColors.utilityContainer, fg = keyColors.utilityContent, fontSizeSp = 11, modifier = Modifier.weight(1f)) {
                            haptic.tick(); onToken("E", false)
                        }
                        FxKey(
                            primary = if (state.shiftActive) "%" else "Ans",
                            secondary = "%",
                            shiftActive = state.shiftActive,
                            bg = keyColors.utilityContainer,
                            fg = keyColors.utilityContent,
                            fontSizeSp = 12,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick()
                            if (state.shiftActive) onPostfix("%") else onToken("Ans", true)
                        }
                        FxKey(
                            primary = "=",
                            secondary = if (state.calcMode == CalcMode.CMPLX) "r∠θ" else "%",
                            bg = keyColors.equalsContainer,
                            fg = keyColors.equalsContent,
                            fontSizeSp = 20,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.tick(isStrong = true)
                            if (state.shiftActive && state.calcMode == CalcMode.CMPLX) {
                                onTogglePolarComplex()
                            } else {
                                onEvaluate()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SvPamDisplay(
    state: CalculatorUiState,
    onCycleAngleUnit: () -> Unit,
    onOpenMode: () -> Unit,
    onOpenDisp: () -> Unit,
    onCopyResult: (String) -> Unit
) {
    val exprScroll = rememberScrollState()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            // S-V.P.A.M. Status Indicator Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (state.shiftActive) StatusBadge("S", MaterialTheme.colorScheme.tertiary)
                    if (state.alphaActive) StatusBadge("A", MaterialTheme.colorScheme.primary)
                    if (state.hypActive) StatusBadge("hyp", MaterialTheme.colorScheme.secondary)
                    if (state.stoActive) StatusBadge("STO", MaterialTheme.colorScheme.tertiary)
                    if (state.rclActive) StatusBadge("RCL", MaterialTheme.colorScheme.primary)
                    if (state.hasMemory) StatusBadge("M", MaterialTheme.colorScheme.secondary)

                    StatusBadge(
                        text = state.calcMode.label,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenMode)
                    )
                    StatusBadge(
                        text = state.angleUnit.name,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.clickable(onClick = onCycleAngleUnit)
                    )
                    val dispTag = when (val f = state.displayFormat) {
                        is DisplayFormat.FIX -> "FIX ${f.places}"
                        is DisplayFormat.SCI -> "SCI ${f.sigDigits}"
                        is DisplayFormat.NORM -> "NORM"
                    }
                    StatusBadge(
                        text = dispTag,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(onClick = onOpenDisp)
                    )
                }

                if (state.charCount > 200) {
                    Text(
                        text = "${state.charCount}/${state.maxLength}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Line 1: S-V.P.A.M. Expression with cursor
            val displayExpr = if (state.expression.isEmpty()) {
                "|"
            } else {
                val pos = state.cursorPosition.coerceIn(0, state.expression.length)
                state.expression.substring(0, pos) + "|" + state.expression.substring(pos)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = displayExpr,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            // Line 2: Evaluated Output / Preview / Error (Right-aligned, tap to copy)
            val line2Text = state.errorMessage
                ?: state.evaluatedDisplay.ifEmpty { state.previewResult?.let { "= $it" } ?: "0" }
            val isCopyable = state.errorMessage == null && state.evaluatedDisplay.isNotEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isCopyable) Modifier.clickable { onCopyResult(state.evaluatedDisplay) } else Modifier
                    ),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCopyable) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy result",
                        tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = line2Text,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.errorMessage != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = color.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun TabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FxKey(
    primary: String,
    secondary: String? = null,
    shiftActive: Boolean = false,
    alphaActive: Boolean = false,
    bg: Color,
    fg: Color,
    fontSizeSp: Int = 12,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(bg)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 2.dp, vertical = 1.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (secondary != null) {
                Text(
                    text = secondary,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = if (shiftActive || alphaActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (shiftActive) {
                        MaterialTheme.colorScheme.tertiary
                    } else if (alphaActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        fg.copy(alpha = 0.7f)
                    },
                    maxLines = 1
                )
            }
            Text(
                text = primary,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 2).sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}
