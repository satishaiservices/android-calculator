package `in`.satishyadav.ganakayantram.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.satishyadav.ganakayantram.data.local.CalculationHistoryEntity
import `in`.satishyadav.ganakayantram.data.local.GanakayantramDatabase
import `in`.satishyadav.ganakayantram.data.repository.HistoryRepository
import `in`.satishyadav.ganakayantram.domain.AngleUnit
import `in`.satishyadav.ganakayantram.domain.EvaluationResult
import `in`.satishyadav.ganakayantram.domain.ExpressionParser
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.ui.theme.ThemeSchedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String? = null,
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val isScientificExpanded: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val currentLocalTime: LocalTime = LocalTime.now(),
    val history: List<CalculationHistoryEntity> = emptyList()
) {
    val isDarkTheme: Boolean
        get() = ThemeSchedule.isNightThemeActive(themeMode, currentLocalTime)

    val charCount: Int
        get() = expression.length

    val maxLength: Int
        get() = ExpressionParser.MAX_EXPRESSION_LENGTH
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HistoryRepository = HistoryRepository(
        GanakayantramDatabase.getInstance(application).calculationHistoryDao()
    )

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeRecent(50).collect { entries ->
                _uiState.update { it.copy(history = entries) }
            }
        }
    }

    fun refreshClock() {
        _uiState.update { it.copy(currentLocalTime = LocalTime.now()) }
    }

    fun toggleThemeOverride() {
        _uiState.update { state ->
            val currentlyDark = state.isDarkTheme
            val nextMode = if (currentlyDark) ThemeMode.MANUAL_DAY else ThemeMode.MANUAL_NIGHT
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

    fun toggleScientific() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun toggleAngleUnit() {
        _uiState.update { state ->
            val nextUnit = if (state.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
            state.copy(
                angleUnit = nextUnit,
                previewResult = ExpressionParser.evaluatePreview(state.expression, nextUnit)
            )
        }
    }

    fun appendDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            updateExpression(state, base + digit, justEvaluated = false)
        }
    }

    fun appendDecimalPoint() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            val currentSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (currentSegment.contains('.')) {
                return@update state
            }
            val addition = if (currentSegment.isEmpty()) "0." else "."
            updateExpression(state, base + addition, justEvaluated = false)
        }
    }

    fun appendOperator(operator: String) {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update if (operator == "−" || operator == "-") {
                    updateExpression(state, "−", justEvaluated = false)
                } else {
                    state
                }
            }

            val binaryOps = setOf("+", "−", "-", "×", "÷", "^")
            val lastChar = current.last().toString()
            val updated = if (lastChar in binaryOps) {
                if (current.length == 1 && (lastChar == "−" || lastChar == "-")) {
                    return@update state
                }
                current.dropLast(1) + operator
            } else if (current.endsWith("(") && operator != "−" && operator != "-") {
                return@update state
            } else {
                current + operator
            }
            updateExpression(state, updated, justEvaluated = false)
        }
    }

    fun appendPostfix(symbol: String) {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) return@update state
            val last = current.last()
            if (!last.isDigit() && last != ')' && last != 'π' && last != 'e') {
                return@update state
            }
            updateExpression(state, current + symbol, justEvaluated = false)
        }
    }

    fun appendFunction(fnWithParen: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            updateExpression(state, base + fnWithParen, justEvaluated = false)
        }
    }

    fun appendConstant(constant: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            updateExpression(state, base + constant, justEvaluated = false)
        }
    }

    fun appendSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val canClose = openCount > closeCount &&
                last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!')
            val token = if (canClose) ")" else "("
            updateExpression(state, base + token, justEvaluated = false)
        }
    }

    fun toggleSign() {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update updateExpression(state, "−", justEvaluated = false)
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
            updateExpression(state, updated, justEvaluated = false)
        }
    }

    fun backspace() {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) return@update state
            val functionTokens = listOf("asin(", "acos(", "atan(", "sqrt(", "sin(", "cos(", "tan(", "log(", "ln(", "√(")
            val matchedFn = functionTokens.firstOrNull { current.endsWith(it) }
            val updated = if (matchedFn != null) {
                current.dropLast(matchedFn.length)
            } else {
                current.dropLast(1)
            }
            updateExpression(state, updated, justEvaluated = false)
        }
    }

    fun clearAll() {
        _uiState.update {
            it.copy(
                expression = "",
                previewResult = null,
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun evaluate() {
        val snapshot = _uiState.value
        val expr = snapshot.expression.trim()
        if (expr.isEmpty()) return

        when (val result = ExpressionParser.evaluate(expr, snapshot.angleUnit)) {
            is EvaluationResult.Success -> {
                _uiState.update {
                    it.copy(
                        expression = result.formatted,
                        previewResult = null,
                        errorMessage = null,
                        justEvaluated = true
                    )
                }
                if (expr != result.formatted) {
                    viewModelScope.launch {
                        repository.record(expr, result.formatted)
                    }
                }
            }
            is EvaluationResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorMessage = result.message,
                        justEvaluated = false
                    )
                }
            }
        }
    }

    fun useHistoryExpression(expression: String) {
        _uiState.update { state ->
            updateExpression(state, expression, justEvaluated = false)
        }
    }

    fun useHistoryResult(result: String) {
        _uiState.update { state ->
            updateExpression(state, result, justEvaluated = true)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    private fun updateExpression(
        state: CalculatorUiState,
        candidate: String,
        justEvaluated: Boolean
    ): CalculatorUiState {
        if (candidate.length > ExpressionParser.MAX_EXPRESSION_LENGTH) {
            return state.copy(
                errorMessage = "Max length (${ExpressionParser.MAX_EXPRESSION_LENGTH} chars) reached"
            )
        }
        return state.copy(
            expression = candidate,
            previewResult = ExpressionParser.evaluatePreview(candidate, state.angleUnit),
            errorMessage = null,
            justEvaluated = justEvaluated
        )
    }
}
