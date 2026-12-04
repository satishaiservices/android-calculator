package `in`.satishyadav.ganakayantram

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.satishyadav.ganakayantram.ui.CalculatorScreen
import `in`.satishyadav.ganakayantram.ui.CalculatorViewModel
import `in`.satishyadav.ganakayantram.ui.theme.GanakayantramTheme
import `in`.satishyadav.ganakayantram.ui.theme.ThemeSchedule
import kotlinx.coroutines.delay
import java.time.LocalTime

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check device local time immediately on launch
        viewModel.refreshClock()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Re-check device local time whenever the Activity resumes
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClock()
            }

            // Lightweight minute-tick observer aligned to minute boundaries (06:00 & 18:00)
            LaunchedEffect(Unit) {
                while (true) {
                    delay(ThemeSchedule.millisUntilNextMinuteTick(LocalTime.now()))
                    viewModel.refreshClock()
                }
            }

            SideEffect {
                val barStyle = if (state.isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            GanakayantramTheme(darkTheme = state.isDarkTheme) {
                CalculatorScreen(
                    state = state,
                    onDigit = viewModel::appendDigit,
                    onDecimal = viewModel::appendDecimalPoint,
                    onOperator = viewModel::appendOperator,
                    onPostfix = viewModel::appendPostfix,
                    onFunction = viewModel::appendFunction,
                    onConstant = viewModel::appendConstant,
                    onParenthesis = viewModel::appendSmartParenthesis,
                    onToggleSign = viewModel::toggleSign,
                    onBackspace = viewModel::backspace,
                    onClearAll = viewModel::clearAll,
                    onEvaluate = viewModel::evaluate,
                    onToggleScientific = viewModel::toggleScientific,
                    onToggleAngleUnit = viewModel::toggleAngleUnit,
                    onToggleThemeOverride = viewModel::toggleThemeOverride,
                    onResetThemeToAuto = viewModel::resetThemeToAuto,
                    onUseHistoryExpression = viewModel::useHistoryExpression,
                    onUseHistoryResult = viewModel::useHistoryResult,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onClearHistory = viewModel::clearHistory
                )
            }
        }
    }
}
