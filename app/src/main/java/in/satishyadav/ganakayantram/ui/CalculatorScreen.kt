package `in`.satishyadav.ganakayantram.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import `in`.satishyadav.ganakayantram.ui.components.AboutModal
import `in`.satishyadav.ganakayantram.ui.components.CalcSolveDialog
import `in`.satishyadav.ganakayantram.ui.components.ConstConvDialog
import `in`.satishyadav.ganakayantram.ui.components.DisplayFormatDialog
import `in`.satishyadav.ganakayantram.ui.components.EquationSolverDialog
import `in`.satishyadav.ganakayantram.ui.components.GanakayantramTopBar
import `in`.satishyadav.ganakayantram.ui.components.HistorySheet
import `in`.satishyadav.ganakayantram.ui.components.LandscapeCalculatorWorkspace
import `in`.satishyadav.ganakayantram.ui.components.MatrixVectorDialog
import `in`.satishyadav.ganakayantram.ui.components.ModePickerDialog
import `in`.satishyadav.ganakayantram.ui.components.PortraitCalculator
import `in`.satishyadav.ganakayantram.ui.components.StatisticsDialog
import `in`.satishyadav.ganakayantram.ui.components.UnitBaseConverterScreen
import `in`.satishyadav.ganakayantram.util.HapticHelper
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val haptic = remember(context) { HapticHelper(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showHistorySheet by remember { mutableStateOf(false) }
    var showAboutModal by remember { mutableStateOf(false) }
    var constTabIndex by remember { mutableIntStateOf(0) }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Gaṇakayantram Result", text))
        haptic.tick()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = "Copied: $text",
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            GanakayantramTopBar(
                destination = state.destination,
                isDarkTheme = state.isDarkTheme,
                themeMode = state.themeMode,
                compact = isLandscape,
                haptic = haptic,
                onToggleDestination = viewModel::toggleDestination,
                onOpenHistory = { showHistorySheet = true },
                onToggleThemeOverride = viewModel::toggleThemeOverride,
                onOpenAbout = { showAboutModal = true }
            )

            when (state.destination) {
                AppDestination.CONVERTER -> {
                    UnitBaseConverterScreen(
                        isLandscape = isLandscape,
                        haptic = haptic,
                        onCopyValue = ::copyToClipboard,
                        onRecordHistory = viewModel::recordCustomHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
                AppDestination.CALCULATOR -> {
                    if (isLandscape) {
                        LandscapeCalculatorWorkspace(
                            state = state,
                            haptic = haptic,
                            onSelectTab = viewModel::setLandscapeTab,
                            onDigit = viewModel::appendDigit,
                            onDecimal = viewModel::appendDecimalPoint,
                            onOperator = viewModel::appendOperator,
                            onPostfix = viewModel::appendPostfix,
                            onToken = viewModel::appendToken,
                            onBackspace = viewModel::backspace,
                            onClearAll = viewModel::clearAll,
                            onEvaluate = { viewModel.evaluate(isScientificContext = true) },
                            onToggleShift = viewModel::toggleShift,
                            onToggleAlpha = viewModel::toggleAlpha,
                            onToggleHyp = viewModel::toggleHyp,
                            onToggleSto = viewModel::toggleSto,
                            onToggleRcl = viewModel::toggleRcl,
                            onVariableKey = viewModel::handleVariableKey,
                            onMoveLeft = viewModel::moveCursorLeft,
                            onMoveRight = viewModel::moveCursorRight,
                            onReplayUp = viewModel::replayUp,
                            onReplayDown = viewModel::replayDown,
                            onCycleAngleUnit = viewModel::cycleAngleUnit,
                            onShiftEng = viewModel::shiftEngineering,
                            onToggleSd = viewModel::toggleStandardDecimalFraction,
                            onFractionKey = viewModel::handleFractionKey,
                            onDmsKey = viewModel::handleDmsKey,
                            onTogglePolarComplex = viewModel::togglePolarComplexDisplay,
                            onMemoryAdd = viewModel::memoryAdd,
                            onMemorySubtract = viewModel::memorySubtract,
                            onAddCurrentToSd = viewModel::addCurrentValueToSdData,
                            onOpenSheet = viewModel::openSheet,
                            onOpenSheetWithConstTab = { constTabIndex = it },
                            onCopyResult = ::copyToClipboard,
                            onSendFinanceToCalc = viewModel::importFinanceAmount
                        )
                    } else {
                        PortraitCalculator(
                            state = state,
                            haptic = haptic,
                            onDigit = viewModel::appendDigit,
                            onDecimal = viewModel::appendDecimalPoint,
                            onOperator = viewModel::appendOperator,
                            onPostfix = viewModel::appendPostfix,
                            onParenthesis = viewModel::appendSmartParenthesis,
                            onToggleSign = viewModel::toggleSign,
                            onBackspace = viewModel::backspace,
                            onClearAll = viewModel::clearAll,
                            onEvaluate = { viewModel.evaluate(isScientificContext = false) },
                            onMemoryClear = viewModel::memoryClear,
                            onMemoryRecall = viewModel::memoryRecall,
                            onMemoryAdd = viewModel::memoryAdd,
                            onMemorySubtract = viewModel::memorySubtract,
                            onMemoryStore = viewModel::memoryStore,
                            onCopyResult = ::copyToClipboard,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        HistorySheet(
            history = state.history,
            onDismiss = { showHistorySheet = false },
            onSelectExpression = viewModel::useHistoryExpression,
            onCopyResult = ::copyToClipboard,
            onDeleteEntry = viewModel::deleteHistoryEntry,
            onClearAll = viewModel::clearHistory
        )
    }

    if (showAboutModal) {
        AboutModal(
            themeMode = state.themeMode,
            onResetThemeToAuto = viewModel::resetThemeToAuto,
            onDismiss = { showAboutModal = false }
        )
    }

    when (state.activeSheet) {
        ScientificSheet.NONE -> Unit
        ScientificSheet.MODE_PICKER -> ModePickerDialog(
            currentMode = state.calcMode,
            currentRegType = state.regType,
            onSelectMode = viewModel::setCalcMode,
            onSelectRegType = viewModel::setRegType,
            onOpenDisp = { viewModel.openSheet(ScientificSheet.DISPLAY_FORMAT) },
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.DISPLAY_FORMAT -> DisplayFormatDialog(
            current = state.displayFormat,
            onSelect = viewModel::setDisplayFormat,
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.CONST_CONV -> ConstConvDialog(
            initialTab = constTabIndex,
            onInsertConstant = viewModel::insertScientificConstant,
            onApplyConversion = viewModel::applyUnitConversion,
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.STATISTICS -> StatisticsDialog(
            state = state,
            onAddPoint = viewModel::addStatDataFromInputOrDialog,
            onRemovePoint = viewModel::removeStatPointAt,
            onClearPoints = viewModel::clearStatData,
            onSelectRegType = viewModel::setRegType,
            onPublishResult = { display, scalar ->
                viewModel.setResultFromSolver(display, scalar)
                viewModel.recordCustomHistory(state.calcMode.label, display, state.calcMode.label)
            },
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.EQUATION -> EquationSolverDialog(
            onPublishResult = { display, scalar ->
                viewModel.setResultFromSolver(display, scalar)
                viewModel.recordCustomHistory("EQN Solver", display, "EQN")
            },
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.MATRIX_VECTOR -> MatrixVectorDialog(
            state = state,
            onUpdateMatrix = viewModel::updateMatrix,
            onUpdateVector = viewModel::updateVector,
            onPublishResult = { display, scalar ->
                viewModel.setResultFromSolver(display, scalar)
                viewModel.recordCustomHistory(state.calcMode.label, display, state.calcMode.label)
            },
            onDismiss = viewModel::closeSheet
        )
        ScientificSheet.CALC_SOLVE -> CalcSolveDialog(
            state = state,
            onEvaluateCalc = viewModel::evaluateCalcWithVariables,
            onSolveForX = viewModel::solveForX,
            onDismiss = viewModel::closeSheet
        )
    }
}
