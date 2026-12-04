package `in`.satishyadav.ganakayantram.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.ganakayantram.data.local.AppDatabase
import `in`.satishyadav.ganakayantram.data.local.HistoryEntity
import `in`.satishyadav.ganakayantram.data.repository.HistoryRepository
import `in`.satishyadav.ganakayantram.domain.AngleUnit
import `in`.satishyadav.ganakayantram.domain.CalcMode
import `in`.satishyadav.ganakayantram.domain.CalculusEngine
import `in`.satishyadav.ganakayantram.domain.Complex
import `in`.satishyadav.ganakayantram.domain.DisplayFormat
import `in`.satishyadav.ganakayantram.domain.EvalContext
import `in`.satishyadav.ganakayantram.domain.EvaluationResult
import `in`.satishyadav.ganakayantram.domain.ExpressionParser
import `in`.satishyadav.ganakayantram.domain.FractionMode
import `in`.satishyadav.ganakayantram.domain.MatrixData
import `in`.satishyadav.ganakayantram.domain.NumberFormatter
import `in`.satishyadav.ganakayantram.domain.RegType
import `in`.satishyadav.ganakayantram.domain.ScientificConstant
import `in`.satishyadav.ganakayantram.domain.StatPoint
import `in`.satishyadav.ganakayantram.domain.UnitConversion
import `in`.satishyadav.ganakayantram.domain.Vector3
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.ui.theme.ThemeSchedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.time.LocalTime

enum class AppDestination {
    CALCULATOR,
    CONVERTER
}

enum class LandscapeTab {
    SCIENTIFIC,
    INDIA_FINANCE
}

enum class ScientificSheet {
    NONE,
    MODE_PICKER,
    DISPLAY_FORMAT,
    CONST_CONV,
    STATISTICS,
    EQUATION,
    MATRIX_VECTOR,
    CALC_SOLVE
}

data class CalculatorUiState(
    val expression: String = "",
    val cursorPosition: Int = 0,
    val evaluatedDisplay: String = "",
    val previewResult: String? = null,
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val lastScalarValue: BigDecimal? = null,
    val lastComplexValue: Complex? = null,
    val ansScalar: BigDecimal = BigDecimal.ZERO,
    val ansComplex: Complex = Complex.ZERO,
    val memoryValue: BigDecimal = BigDecimal.ZERO,
    val variables: Map<String, BigDecimal> = mapOf(
        "A" to BigDecimal.ZERO,
        "B" to BigDecimal.ZERO,
        "C" to BigDecimal.ZERO,
        "D" to BigDecimal.ZERO,
        "E" to BigDecimal.ZERO,
        "F" to BigDecimal.ZERO,
        "X" to BigDecimal.ZERO,
        "Y" to BigDecimal.ZERO,
        "M" to BigDecimal.ZERO
    ),
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val displayFormat: DisplayFormat = DisplayFormat.NORM,
    val engShift: Int = 0,
    val fractionMode: FractionMode = FractionMode.NONE,
    val dmsActive: Boolean = false,
    val polarComplexOutput: Boolean = false,
    val shiftActive: Boolean = false,
    val alphaActive: Boolean = false,
    val hypActive: Boolean = false,
    val stoActive: Boolean = false,
    val rclActive: Boolean = false,
    val calcMode: CalcMode = CalcMode.COMP,
    val regType: RegType = RegType.LINEAR,
    val sdPoints: List<StatPoint> = emptyList(),
    val matrices: Map<String, MatrixData> = mapOf(
        "MatA" to MatrixData(2, 2, listOf(1.0, 0.0, 0.0, 1.0)),
        "MatB" to MatrixData(2, 2, listOf(1.0, 2.0, 3.0, 4.0)),
        "MatC" to MatrixData(2, 2, listOf(0.0, 0.0, 0.0, 0.0))
    ),
    val vectors: Map<String, Vector3> = mapOf(
        "VctA" to Vector3(1.0, 0.0, 0.0),
        "VctB" to Vector3(0.0, 1.0, 0.0),
        "VctC" to Vector3(0.0, 0.0, 1.0)
    ),
    val replayHistory: List<String> = emptyList(),
    val replayIndex: Int = -1,
    val destination: AppDestination = AppDestination.CALCULATOR,
    val landscapeTab: LandscapeTab = LandscapeTab.SCIENTIFIC,
    val activeSheet: ScientificSheet = ScientificSheet.NONE,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val currentLocalTime: LocalTime = LocalTime.now(),
    val history: List<HistoryEntity> = emptyList()
) {
    val isDarkTheme: Boolean
        get() = ThemeSchedule.isNightThemeActive(themeMode, currentLocalTime)

    val charCount: Int
        get() = expression.length

    val maxLength: Int
        get() = ExpressionParser.MAX_EXPRESSION_LENGTH

    val hasMemory: Boolean
        get() = memoryValue.compareTo(BigDecimal.ZERO) != 0
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HistoryRepository = HistoryRepository(
        AppDatabase.getInstance(application).historyDao()
    )

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeLast100().collect { entries ->
                _uiState.update { it.copy(history = entries) }
            }
        }
    }

    fun refreshClock() {
        _uiState.update { it.copy(currentLocalTime = LocalTime.now()) }
    }

    fun toggleThemeOverride() {
        _uiState.update { state ->
            val nextMode = if (state.isDarkTheme) ThemeMode.MANUAL_DAY else ThemeMode.MANUAL_NIGHT
            state.copy(themeMode = nextMode)
        }
    }

    fun resetThemeToAuto() {
        _uiState.update {
            it.copy(
                themeMode = ThemeMode.AUTO,
                currentLocalTime = LocalTime.now()
            )
        }
    }

    fun toggleDestination() {
        _uiState.update {
            it.copy(
                destination = if (it.destination == AppDestination.CALCULATOR) {
                    AppDestination.CONVERTER
                } else {
                    AppDestination.CALCULATOR
                }
            )
        }
    }

    fun setLandscapeTab(tab: LandscapeTab) {
        _uiState.update { it.copy(landscapeTab = tab) }
    }

    fun openSheet(sheet: ScientificSheet) {
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ScientificSheet.NONE) }
    }

    fun setCalcMode(mode: CalcMode) {
        _uiState.update {
            it.copy(
                calcMode = mode,
                activeSheet = when (mode) {
                    CalcMode.EQN -> ScientificSheet.EQUATION
                    CalcMode.MAT, CalcMode.VCT -> ScientificSheet.MATRIX_VECTOR
                    CalcMode.SD, CalcMode.REG -> ScientificSheet.STATISTICS
                    else -> ScientificSheet.NONE
                },
                shiftActive = false,
                alphaActive = false
            )
        }
    }

    fun setRegType(type: RegType) {
        _uiState.update { it.copy(regType = type, calcMode = CalcMode.REG) }
    }

    fun cycleAngleUnit() {
        _uiState.update { state ->
            val next = when (state.angleUnit) {
                AngleUnit.DEG -> AngleUnit.RAD
                AngleUnit.RAD -> AngleUnit.GRA
                AngleUnit.GRA -> AngleUnit.DEG
            }
            val updated = state.copy(angleUnit = next)
            updated.copy(previewResult = ExpressionParser.evaluatePreview(updated.expression, buildEvalContext(updated)))
        }
    }

    fun setDisplayFormat(format: DisplayFormat) {
        _uiState.update { state ->
            val updated = state.copy(
                displayFormat = format,
                engShift = 0,
                fractionMode = FractionMode.NONE,
                dmsActive = false,
                activeSheet = ScientificSheet.NONE
            )
            reformatLastResult(updated)
        }
    }

    fun toggleShift() {
        _uiState.update {
            it.copy(
                shiftActive = !it.shiftActive,
                alphaActive = false,
                stoActive = false,
                rclActive = false
            )
        }
    }

    fun toggleAlpha() {
        _uiState.update {
            it.copy(
                alphaActive = !it.alphaActive,
                shiftActive = false,
                stoActive = false,
                rclActive = false
            )
        }
    }

    fun toggleHyp() {
        _uiState.update { it.copy(hypActive = !it.hypActive) }
    }

    fun toggleSto() {
        _uiState.update {
            it.copy(
                stoActive = !it.stoActive,
                rclActive = false,
                shiftActive = false,
                alphaActive = false
            )
        }
    }

    fun toggleRcl() {
        _uiState.update {
            it.copy(
                rclActive = !it.rclActive,
                stoActive = false,
                shiftActive = false,
                alphaActive = false
            )
        }
    }

    fun moveCursorLeft() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val nextPos = (state.cursorPosition - 1).coerceAtLeast(0)
            state.copy(cursorPosition = nextPos, justEvaluated = false)
        }
    }

    fun moveCursorRight() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val nextPos = (state.cursorPosition + 1).coerceAtMost(state.expression.length)
            state.copy(cursorPosition = nextPos, justEvaluated = false)
        }
    }

    fun replayUp() {
        _uiState.update { state ->
            if (state.replayHistory.isEmpty()) return@update state
            val nextIdx = (state.replayIndex + 1).coerceAtMost(state.replayHistory.lastIndex)
            val expr = state.replayHistory[state.replayHistory.lastIndex - nextIdx]
            state.copy(
                expression = expr,
                cursorPosition = expr.length,
                replayIndex = nextIdx,
                justEvaluated = false,
                errorMessage = null,
                previewResult = ExpressionParser.evaluatePreview(expr, buildEvalContext(state))
            )
        }
    }

    fun replayDown() {
        _uiState.update { state ->
            if (state.replayHistory.isEmpty() || state.replayIndex <= 0) {
                return@update state.copy(replayIndex = -1)
            }
            val nextIdx = state.replayIndex - 1
            val expr = state.replayHistory[state.replayHistory.lastIndex - nextIdx]
            state.copy(
                expression = expr,
                cursorPosition = expr.length,
                replayIndex = nextIdx,
                justEvaluated = false,
                errorMessage = null,
                previewResult = ExpressionParser.evaluatePreview(expr, buildEvalContext(state))
            )
        }
    }

    fun handleVariableKey(varName: String) {
        _uiState.update { state ->
            when {
                state.stoActive -> {
                    val valueToStore = resolveCurrentScalarForMemory(state)
                    val newVars = state.variables.toMutableMap().apply { put(varName, valueToStore) }
                    val newMem = if (varName == "M") valueToStore else state.memoryValue
                    state.copy(
                        variables = newVars,
                        memoryValue = newMem,
                        stoActive = false,
                        evaluatedDisplay = "$varName ← ${NumberFormatter.formatScalar(valueToStore, state.displayFormat)}"
                    )
                }
                state.rclActive -> {
                    val recalled = state.variables[varName] ?: BigDecimal.ZERO
                    val str = NumberFormatter.formatScalar(recalled, state.displayFormat)
                    state.copy(
                        rclActive = false,
                        evaluatedDisplay = "$varName = $str",
                        lastScalarValue = recalled,
                        justEvaluated = true
                    )
                }
                else -> {
                    insertTokenInternal(state.copy(alphaActive = false), varName, resetOnEvaluated = true)
                }
            }
        }
    }

    fun appendDigit(digit: String) {
        _uiState.update { state ->
            val prepared = if (state.justEvaluated) {
                state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
            } else {
                state
            }
            insertAtCursor(prepared, digit)
        }
    }

    fun appendDecimalPoint() {
        _uiState.update { state ->
            val prepared = if (state.justEvaluated) {
                state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
            } else {
                state
            }
            val beforeCursor = prepared.expression.substring(0, prepared.cursorPosition)
            val currentSegment = beforeCursor.takeLastWhile { it.isDigit() || it == '.' }
            if (currentSegment.contains('.')) return@update state
            val token = if (currentSegment.isEmpty()) "0." else "."
            insertAtCursor(prepared, token)
        }
    }

    fun appendOperator(operator: String) {
        _uiState.update { state ->
            val prepared = if (state.justEvaluated) {
                if (state.expression.isEmpty()) {
                    state.copy(expression = "Ans", cursorPosition = 3, justEvaluated = false)
                } else {
                    state.copy(justEvaluated = false)
                }
            } else if (state.expression.isEmpty()) {
                return@update if (operator == "−" || operator == "-") {
                    insertAtCursor(state, "−")
                } else {
                    state
                }
            } else {
                state
            }

            val binaryOps = setOf("+", "−", "-", "×", "÷", "^")
            val pos = prepared.cursorPosition
            val expr = prepared.expression
            if (pos > 0 && expr[pos - 1].toString() in binaryOps) {
                if (expr.length == 1 && (expr == "−" || expr == "-")) return@update state
                val replaced = expr.substring(0, pos - 1) + operator + expr.substring(pos)
                return@update applyExpressionChange(prepared, replaced, pos)
            }
            insertAtCursor(prepared, operator)
        }
    }

    fun appendToken(token: String, resetIfJustEvaluated: Boolean = true) {
        _uiState.update { state ->
            insertTokenInternal(state, token, resetIfJustEvaluated)
        }
    }

    fun appendPostfix(symbol: String) {
        _uiState.update { state ->
            val prepared = state.copy(justEvaluated = false)
            val pos = prepared.cursorPosition
            if (pos == 0) return@update state
            val prev = prepared.expression[pos - 1]
            if (!prev.isDigit() && prev != ')' && prev != 'π' && prev != 'e' && !prev.isLetter()) {
                return@update state
            }
            insertAtCursor(prepared, symbol)
        }
    }

    fun appendSmartParenthesis() {
        _uiState.update { state ->
            val prepared = if (state.justEvaluated) {
                state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
            } else {
                state
            }
            val before = prepared.expression.substring(0, prepared.cursorPosition)
            val openCount = before.count { it == '(' }
            val closeCount = before.count { it == ')' }
            val last = before.lastOrNull()
            val canClose = openCount > closeCount &&
                last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!' || last.isLetter())
            insertAtCursor(prepared, if (canClose) ")" else "(")
        }
    }

    fun toggleSign() {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update insertAtCursor(state.copy(justEvaluated = false), "−")
            }
            val updated = if (current.startsWith("−")) {
                current.drop(1)
            } else if (current.startsWith("-")) {
                current.drop(1)
            } else if (current.all { it.isDigit() || it == '.' }) {
                "−$current"
            } else {
                "−($current)"
            }
            applyExpressionChange(state.copy(justEvaluated = false), updated, updated.length)
        }
    }

    fun backspace() {
        _uiState.update { state ->
            val expr = state.expression
            val pos = state.cursorPosition
            if (expr.isEmpty() || pos <= 0) return@update state

            val before = expr.substring(0, pos)
            val after = expr.substring(pos)
            val functionTokens = listOf(
                "asinh(", "acosh(", "atanh(",
                "conjg(", "asin(", "acos(", "atan(",
                "sinh(", "cosh(", "tanh(", "sqrt(", "cbrt(",
                "sin(", "cos(", "tan(", "log(", "ln(",
                "arg(", "rep(", "imp(", "pol(", "rec(",
                "ddx(", "abs(", "√(", "∛(", "∫(", "Ran#", "Ans"
            )
            val matched = functionTokens.firstOrNull { before.endsWith(it) }
            val dropCount = matched?.length ?: 1
            val updated = before.dropLast(dropCount) + after
            applyExpressionChange(state.copy(justEvaluated = false), updated, pos - dropCount)
        }
    }

    fun clearAll() {
        _uiState.update {
            it.copy(
                expression = "",
                cursorPosition = 0,
                evaluatedDisplay = "",
                previewResult = null,
                errorMessage = null,
                justEvaluated = false,
                engShift = 0,
                fractionMode = FractionMode.NONE,
                dmsActive = false,
                shiftActive = false,
                alphaActive = false,
                hypActive = false,
                stoActive = false,
                rclActive = false
            )
        }
    }

    fun evaluate(isScientificContext: Boolean = false) {
        val snapshot = _uiState.value
        val expr = snapshot.expression.trim()
        if (expr.isEmpty()) return

        when (val result = ExpressionParser.evaluate(expr, buildEvalContext(snapshot))) {
            is EvaluationResult.Success -> {
                val updatedVars = snapshot.variables.toMutableMap()
                if (result.coordinatePair != null) {
                    if (result.isPolarCoordinate) {
                        updatedVars["E"] = BigDecimal.valueOf(result.coordinatePair.first)
                        updatedVars["F"] = BigDecimal.valueOf(result.coordinatePair.second)
                    } else {
                        updatedVars["X"] = BigDecimal.valueOf(result.coordinatePair.first)
                        updatedVars["Y"] = BigDecimal.valueOf(result.coordinatePair.second)
                    }
                }
                val newReplay = (snapshot.replayHistory + expr).takeLast(30)

                _uiState.update {
                    it.copy(
                        evaluatedDisplay = result.formatted,
                        previewResult = null,
                        errorMessage = null,
                        justEvaluated = true,
                        lastScalarValue = result.rawDecimal,
                        lastComplexValue = result.complexValue,
                        ansScalar = result.rawDecimal,
                        ansComplex = result.complexValue ?: Complex(result.rawDecimal.toDouble(), 0.0),
                        variables = updatedVars,
                        replayHistory = newReplay,
                        replayIndex = -1,
                        engShift = 0,
                        fractionMode = FractionMode.NONE,
                        dmsActive = false,
                        shiftActive = false,
                        alphaActive = false,
                        hypActive = false
                    )
                }

                if (expr != result.formatted) {
                    val modeTag = when {
                        snapshot.calcMode != CalcMode.COMP -> snapshot.calcMode.label
                        isScientificContext -> "SCI"
                        else -> "STD"
                    }
                    viewModelScope.launch {
                        repository.record(expr, result.formatted, modeTag)
                    }
                }
            }
            is EvaluationResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorMessage = result.message,
                        justEvaluated = false,
                        shiftActive = false,
                        alphaActive = false
                    )
                }
            }
        }
    }

    fun recordCustomHistory(expression: String, result: String, modeTag: String) {
        viewModelScope.launch {
            repository.record(expression, result, modeTag)
        }
    }

    // Memory Row (Portrait MC, MR, M+, M-, MS + fx-991MS M+ / M-)
    fun memoryClear() {
        _uiState.update { state ->
            val vars = state.variables.toMutableMap().apply { put("M", BigDecimal.ZERO) }
            state.copy(memoryValue = BigDecimal.ZERO, variables = vars)
        }
    }

    fun memoryRecall() {
        _uiState.update { state ->
            val memStr = NumberFormatter.formatScalar(state.memoryValue, state.displayFormat)
            val prepared = if (state.justEvaluated) {
                state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
            } else {
                state
            }
            insertAtCursor(prepared, memStr)
        }
    }

    fun memoryStore() {
        _uiState.update { state ->
            val valToStore = resolveCurrentScalarForMemory(state)
            val vars = state.variables.toMutableMap().apply { put("M", valToStore) }
            state.copy(memoryValue = valToStore, variables = vars)
        }
    }

    fun memoryAdd() {
        _uiState.update { state ->
            val delta = resolveCurrentScalarForMemory(state)
            val next = state.memoryValue.add(delta, MathContext(18, RoundingMode.HALF_UP))
            val vars = state.variables.toMutableMap().apply { put("M", next) }
            state.copy(memoryValue = next, variables = vars)
        }
    }

    fun memorySubtract() {
        _uiState.update { state ->
            val delta = resolveCurrentScalarForMemory(state)
            val next = state.memoryValue.subtract(delta, MathContext(18, RoundingMode.HALF_UP))
            val vars = state.variables.toMutableMap().apply { put("M", next) }
            state.copy(memoryValue = next, variables = vars)
        }
    }

    // Scientific Display Toggles
    fun shiftEngineering(delta: Int) {
        _uiState.update { state ->
            val scalar = state.lastScalarValue ?: return@update state
            val nextShift = (state.engShift + delta).coerceIn(-6, 6)
            val formatted = NumberFormatter.formatScalar(scalar, state.displayFormat, nextShift)
            state.copy(
                engShift = nextShift,
                fractionMode = FractionMode.NONE,
                dmsActive = false,
                evaluatedDisplay = formatted,
                shiftActive = false
            )
        }
    }

    fun toggleStandardDecimalFraction() {
        _uiState.update { state ->
            val scalar = state.lastScalarValue ?: return@update state
            val nextMode = when (state.fractionMode) {
                FractionMode.NONE -> FractionMode.IMPROPER
                FractionMode.IMPROPER -> FractionMode.MIXED
                FractionMode.MIXED -> FractionMode.NONE
            }
            val updated = state.copy(
                fractionMode = nextMode,
                engShift = 0,
                dmsActive = false,
                shiftActive = false
            )
            reformatLastResult(updated)
        }
    }

    fun handleFractionKey() {
        val state = _uiState.value
        if (state.shiftActive) {
            // d/c toggle on result or insert separator
            if (state.justEvaluated && state.lastScalarValue != null) {
                _uiState.update { s ->
                    val nextMode = if (s.fractionMode == FractionMode.IMPROPER) FractionMode.MIXED else FractionMode.IMPROPER
                    reformatLastResult(s.copy(fractionMode = nextMode, shiftActive = false, engShift = 0, dmsActive = false))
                }
            } else {
                appendToken("⌟", resetIfJustEvaluated = false)
            }
        } else if (state.justEvaluated && state.lastScalarValue != null) {
            toggleStandardDecimalFraction()
        } else {
            appendToken("⌟", resetIfJustEvaluated = false)
        }
    }

    fun handleDmsKey() {
        val state = _uiState.value
        if (state.justEvaluated && state.lastScalarValue != null) {
            _uiState.update { s ->
                val nextDms = !s.dmsActive
                reformatLastResult(s.copy(dmsActive = nextDms, fractionMode = FractionMode.NONE, engShift = 0, shiftActive = false))
            }
        } else {
            // Insert next DMS delimiter based on preceding text before cursor
            val before = state.expression.substring(0, state.cursorPosition)
            val lastSeg = before.takeLastWhile { it.isDigit() || it == '.' || it == '°' || it == '\'' }
            val delimiter = when {
                !lastSeg.contains('°') -> "°"
                !lastSeg.contains('\'') -> "'"
                else -> "\""
            }
            appendToken(delimiter, resetIfJustEvaluated = false)
        }
    }

    fun togglePolarComplexDisplay() {
        _uiState.update { state ->
            val nextPolar = !state.polarComplexOutput
            val c = state.lastComplexValue ?: return@update state.copy(polarComplexOutput = nextPolar, shiftActive = false)
            state.copy(
                polarComplexOutput = nextPolar,
                shiftActive = false,
                evaluatedDisplay = NumberFormatter.formatComplex(c, nextPolar, state.angleUnit, state.displayFormat)
            )
        }
    }

    // Constants & Conversions
    fun insertScientificConstant(constant: ScientificConstant) {
        val formatted = NumberFormatter.formatDouble(constant.value, DisplayFormat.NORM)
        _uiState.update { state ->
            val prepared = if (state.justEvaluated) {
                state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
            } else {
                state
            }
            insertAtCursor(prepared.copy(activeSheet = ScientificSheet.NONE), formatted)
        }
    }

    fun applyUnitConversion(conversion: UnitConversion) {
        _uiState.update { state ->
            val currentVal = resolveCurrentScalarForMemory(state).toDouble()
            val converted = conversion.convert(currentVal)
            val bd = BigDecimal(converted, MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
            val formatted = NumberFormatter.formatScalar(bd, state.displayFormat)
            state.copy(
                expression = formatted,
                cursorPosition = formatted.length,
                evaluatedDisplay = "$formatted ${conversion.toUnit}",
                lastScalarValue = bd,
                ansScalar = bd,
                justEvaluated = true,
                activeSheet = ScientificSheet.NONE
            )
        }
    }

    // SD / REG Data
    fun addStatDataFromInputOrDialog(x: Double, y: Double = 0.0) {
        _uiState.update { state ->
            val updated = state.sdPoints + StatPoint(x, y)
            state.copy(
                sdPoints = updated,
                evaluatedDisplay = "n = ${updated.size}"
            )
        }
    }

    fun addCurrentValueToSdData() {
        val state = _uiState.value
        val x = resolveCurrentScalarForMemory(state).toDouble()
        addStatDataFromInputOrDialog(x, 0.0)
    }

    fun clearStatData() {
        _uiState.update { it.copy(sdPoints = emptyList(), evaluatedDisplay = "n = 0") }
    }

    fun removeStatPointAt(index: Int) {
        _uiState.update { state ->
            if (index !in state.sdPoints.indices) return@update state
            val mutable = state.sdPoints.toMutableList().apply { removeAt(index) }
            state.copy(sdPoints = mutable)
        }
    }

    // Matrix & Vector state
    fun updateMatrix(name: String, data: MatrixData) {
        _uiState.update { state ->
            val next = state.matrices.toMutableMap().apply { put(name, data) }
            state.copy(matrices = next)
        }
    }

    fun updateVector(name: String, vector: Vector3) {
        _uiState.update { state ->
            val next = state.vectors.toMutableMap().apply { put(name, vector) }
            state.copy(vectors = next)
        }
    }

    fun setResultFromSolver(display: String, scalarValue: Double? = null) {
        _uiState.update { state ->
            val bd = scalarValue?.takeIf { it.isFinite() }?.let {
                BigDecimal(it, MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
            } ?: state.ansScalar
            state.copy(
                evaluatedDisplay = display,
                lastScalarValue = bd,
                ansScalar = bd,
                justEvaluated = true,
                errorMessage = null
            )
        }
    }

    // CALC & SOLVE
    fun evaluateCalcWithVariables(overrides: Map<String, BigDecimal>) {
        _uiState.update { state ->
            val merged = state.variables.toMutableMap().apply { putAll(overrides) }
            val nextState = state.copy(variables = merged)
            when (val res = ExpressionParser.evaluate(nextState.expression, buildEvalContext(nextState))) {
                is EvaluationResult.Success -> nextState.copy(
                    evaluatedDisplay = res.formatted,
                    lastScalarValue = res.rawDecimal,
                    ansScalar = res.rawDecimal,
                    justEvaluated = true,
                    errorMessage = null,
                    activeSheet = ScientificSheet.NONE
                )
                is EvaluationResult.Error -> nextState.copy(
                    errorMessage = res.message,
                    activeSheet = ScientificSheet.NONE
                )
            }
        }
    }

    fun solveForX(initialGuess: Double) {
        val state = _uiState.value
        val raw = state.expression.trim()
        if (raw.isEmpty()) return

        // Support "LHS = RHS" as "(LHS) - (RHS)"
        val targetExpr = if (raw.contains('=')) {
            val parts = raw.split('=', limit = 2)
            "(${parts[0]}) - (${parts[1]})"
        } else {
            raw
        }

        val ctx = buildEvalContext(state)
        try {
            val root = CalculusEngine.solveNewtonRaphson(initialGuess) { x ->
                val vars = ctx.variables.toMutableMap().apply { put("X", BigDecimal.valueOf(x)) }
                when (val eval = ExpressionParser.evaluate(targetExpr, ctx.copy(variables = vars))) {
                    is EvaluationResult.Success -> eval.rawDecimal.toDouble()
                    is EvaluationResult.Error -> throw ArithmeticException(eval.message)
                }
            }
            val bd = BigDecimal(root, MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
            val formatted = NumberFormatter.formatScalar(bd, state.displayFormat)
            val newVars = state.variables.toMutableMap().apply { put("X", bd) }
            _uiState.update {
                it.copy(
                    variables = newVars,
                    evaluatedDisplay = "X = $formatted",
                    lastScalarValue = bd,
                    ansScalar = bd,
                    justEvaluated = true,
                    errorMessage = null,
                    activeSheet = ScientificSheet.NONE
                )
            }
        } catch (e: ArithmeticException) {
            _uiState.update {
                it.copy(
                    errorMessage = e.message ?: "Solve failed",
                    activeSheet = ScientificSheet.NONE
                )
            }
        }
    }

    fun importFinanceAmount(amount: String) {
        _uiState.update { state ->
            applyExpressionChange(
                state.copy(
                    landscapeTab = LandscapeTab.SCIENTIFIC,
                    justEvaluated = false
                ),
                amount,
                amount.length
            )
        }
    }

    // History sheet callbacks
    fun useHistoryExpression(expression: String) {
        _uiState.update { state ->
            applyExpressionChange(
                state.copy(
                    destination = AppDestination.CALCULATOR,
                    justEvaluated = false
                ),
                expression,
                expression.length
            )
        }
    }

    fun useHistoryResult(result: String) {
        _uiState.update { state ->
            applyExpressionChange(state.copy(justEvaluated = false), result, result.length)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearAll() }
    }

    private fun buildEvalContext(state: CalculatorUiState): EvalContext = EvalContext(
        angleUnit = state.angleUnit,
        displayFormat = state.displayFormat,
        complexMode = state.calcMode == CalcMode.CMPLX,
        ans = state.ansScalar,
        ansComplex = state.ansComplex,
        variables = state.variables,
        polarComplexOutput = state.polarComplexOutput
    )

    private fun resolveCurrentScalarForMemory(state: CalculatorUiState): BigDecimal {
        if (state.justEvaluated && state.lastScalarValue != null) {
            return state.lastScalarValue
        }
        val eval = ExpressionParser.evaluate(state.expression, buildEvalContext(state))
        return if (eval is EvaluationResult.Success) {
            eval.rawDecimal
        } else {
            state.lastScalarValue ?: BigDecimal.ZERO
        }
    }

    private fun insertTokenInternal(
        state: CalculatorUiState,
        token: String,
        resetOnEvaluated: Boolean
    ): CalculatorUiState {
        val prepared = if (state.justEvaluated && resetOnEvaluated) {
            state.copy(expression = "", cursorPosition = 0, justEvaluated = false)
        } else {
            state.copy(justEvaluated = false)
        }
        return insertAtCursor(prepared, token)
    }

    private fun insertAtCursor(state: CalculatorUiState, token: String): CalculatorUiState {
        val pos = state.cursorPosition.coerceIn(0, state.expression.length)
        val candidate = state.expression.substring(0, pos) + token + state.expression.substring(pos)
        return applyExpressionChange(state, candidate, pos + token.length)
    }

    private fun applyExpressionChange(
        state: CalculatorUiState,
        candidate: String,
        newCursor: Int
    ): CalculatorUiState {
        if (candidate.length > ExpressionParser.MAX_EXPRESSION_LENGTH) {
            return state.copy(
                errorMessage = "Max length (${ExpressionParser.MAX_EXPRESSION_LENGTH} chars) reached"
            )
        }
        return state.copy(
            expression = candidate,
            cursorPosition = newCursor.coerceIn(0, candidate.length),
            previewResult = ExpressionParser.evaluatePreview(candidate, buildEvalContext(state)),
            errorMessage = null,
            shiftActive = false,
            alphaActive = false
        )
    }

    private fun reformatLastResult(state: CalculatorUiState): CalculatorUiState {
        val scalar = state.lastScalarValue ?: return state
        val formatted = when {
            state.dmsActive -> NumberFormatter.toDmsString(scalar.toDouble())
            state.fractionMode != FractionMode.NONE -> {
                NumberFormatter.toFractionString(scalar.toDouble(), state.fractionMode)
                    ?: NumberFormatter.formatScalar(scalar, state.displayFormat, state.engShift)
            }
            else -> NumberFormatter.formatScalar(scalar, state.displayFormat, state.engShift)
        }
        return state.copy(evaluatedDisplay = formatted)
    }
}
