package `in`.satishyadav.ganakayantram.ui

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.boundsInWindow
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import `in`.satishyadav.ganakayantram.ui.theme.CoffeePalette
import `in`.satishyadav.ganakayantram.ui.theme.GanakayantramTheme
import `in`.satishyadav.ganakayantram.ui.theme.ThemeMode
import `in`.satishyadav.ganakayantram.ui.theme.ThemeSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w900dp-h900dp")
class GanakayantramUiQaTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun orientationSwitch_portraitToLandscape_preservesActiveCalculation() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = CalculatorViewModel(app)
        val portraitConfig = Configuration(app.resources.configuration).apply {
            orientation = Configuration.ORIENTATION_PORTRAIT
        }
        val landscapeConfig = Configuration(app.resources.configuration).apply {
            orientation = Configuration.ORIENTATION_LANDSCAPE
        }
        val activeConfig = mutableStateOf(portraitConfig)
        var hostViewRef: android.view.View? = null

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            val isLand = activeConfig.value.orientation == Configuration.ORIENTATION_LANDSCAPE
            hostViewRef = LocalView.current
            GanakayantramTheme(darkTheme = state.isDarkTheme) {
                CompositionLocalProvider(LocalConfiguration provides activeConfig.value) {
                    Box(modifier = Modifier.size(if (isLand) 891.dp else 411.dp, if (isLand) 411.dp else 891.dp)) {
                        CalculatorScreen(state = state, viewModel = viewModel)
                    }
                }
            }
        }

        // Portrait renders Standard Calculator
        composeRule.onNodeWithText("MC").assertIsDisplayed()
        composeRule.onNodeWithText("MR").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("fx-991MS Scientific").fetchSemanticsNodes().isEmpty())

        // Perform 7 + 8 = 15 in Portrait
        val key7Node = composeRule.onNodeWithTag("portrait_key_7")
        key7Node.assertIsDisplayed().assertHasClickAction()
        val key7Bounds = key7Node.fetchSemanticsNode().boundsInRoot
        val key7Win = key7Node.fetchSemanticsNode().boundsInWindow
        val rootBounds = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val dm = app.resources.displayMetrics
        key7Node.performClick()
        composeRule.waitForIdle()
        val after7Touch = viewModel.uiState.value.expression
        if (after7Touch.isEmpty()) {
            key7Node.performSemanticsAction(SemanticsActions.OnClick)
            composeRule.waitForIdle()
        }
        val after7Sem = viewModel.uiState.value.expression
        composeRule.onNodeWithTag("portrait_key_+").performClick()
        composeRule.onNodeWithTag("portrait_key_8").performClick()
        composeRule.onNodeWithTag("portrait_key_=").performClick()
        composeRule.waitForIdle()
        val ui = viewModel.uiState.value
        assertEquals(
            "Expected 15 (after7Touch='$after7Touch', after7Sem='$after7Sem', expr='${ui.expression}', err='${ui.errorMessage}', eval='${ui.evaluatedDisplay}', key7=$key7Bounds, win=$key7Win, root=$rootBounds, viewH=${hostViewRef?.height}, rootViewH=${hostViewRef?.rootView?.height}, dm=${dm.widthPixels}x${dm.heightPixels})",
            "15",
            ui.evaluatedDisplay
        )
        composeRule.onNodeWithTag("portrait_result", useUnmergedTree = true).assertExists()

        // Rotate to Landscape -> switches to fx-991MS + India Finance while retaining "15"
        composeRule.runOnIdle {
            activeConfig.value = landscapeConfig
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("fx-991MS Scientific").assertIsDisplayed()
        composeRule.onNodeWithText("India Finance (₹)").assertIsDisplayed()
        composeRule.onNodeWithText("SHIFT").assertIsDisplayed()
        composeRule.onNodeWithText("15").assertIsDisplayed()

        // Switch to India Finance tab in Landscape
        composeRule.onNodeWithText("India Finance (₹)").performClick()
        composeRule.onNodeWithText("GST (India)").assertIsDisplayed()
        composeRule.onNodeWithText("EMI / Loan").assertIsDisplayed()
    }

    @Test
    fun themeScheduleAndManualOverride_switchDayAndNightPalettesCleanly() {
        // Time-based boundaries
        assertFalse(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, LocalTime.of(6, 0)))
        assertFalse(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, LocalTime.of(17, 59)))
        assertTrue(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, LocalTime.of(18, 0)))
        assertTrue(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, LocalTime.of(5, 59)))

        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = CalculatorViewModel(app)
        var observedBg: Color = Color.Unspecified

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            GanakayantramTheme(darkTheme = state.isDarkTheme) {
                observedBg = MaterialTheme.colorScheme.background
                CalculatorScreen(state = state, viewModel = viewModel)
            }
        }

        val initialDark = viewModel.uiState.value.isDarkTheme
        assertEquals(
            if (initialDark) CoffeePalette.NightBackground else CoffeePalette.DayBackground,
            observedBg
        )

        // Click Sun/Moon manual override button in Top App Bar
        composeRule.onNodeWithContentDescription("Tap to switch to", substring = true).performClick()
        composeRule.waitForIdle()

        val afterToggleDark = viewModel.uiState.value.isDarkTheme
        assertEquals(!initialDark, afterToggleDark)
        assertEquals(
            if (afterToggleDark) CoffeePalette.NightBackground else CoffeePalette.DayBackground,
            observedBg
        )
    }

    @Test
    fun aboutModal_displaysVerbatimBioAndHandlesOfflineContactClicksGracefully() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = CalculatorViewModel(app)

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            GanakayantramTheme(darkTheme = false) {
                Box(modifier = Modifier.size(411.dp, 891.dp)) {
                    CalculatorScreen(state = state, viewModel = viewModel)
                }
            }
        }

        composeRule.onNodeWithContentDescription("About Gaṇakayantram").performClick()

        composeRule.onNodeWithText("Taboola and MSN", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("- Email: hello@satishyadav.in").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("- Website: www.satishyadav.in").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("- Phone/WhatsApp: +91-973-833-0729 (India)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("- LinkedIn: https://www.linkedin.com/in/satish-yadav-69133317a/").performScrollTo().assertIsDisplayed()

        // Clicking external links when offline / without external apps must never crash
        composeRule.onNodeWithText("- Email: hello@satishyadav.in").performScrollTo().performClick()
        composeRule.onNodeWithText("- Website: www.satishyadav.in").performScrollTo().performClick()
        composeRule.onNodeWithText("- Phone/WhatsApp: +91-973-833-0729 (India)").performScrollTo().performClick()
        composeRule.onNodeWithText("- LinkedIn: https://www.linkedin.com/in/satish-yadav-69133317a/").performScrollTo().performClick()

        composeRule.onNodeWithText("Close").performClick()
    }

    @Test
    fun converterScreen_switchesToProgrammerBaseAndConvertsHexToDecAndOct() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = CalculatorViewModel(app)

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            GanakayantramTheme(darkTheme = false) {
                Box(modifier = Modifier.size(411.dp, 891.dp)) {
                    CalculatorScreen(state = state, viewModel = viewModel)
                }
            }
        }

        composeRule.onNodeWithText("Convert").performClick()
        composeRule.onNodeWithText("Programmer Base").performScrollTo().performClick()
        composeRule.onNodeWithText("HEX").performClick()
        composeRule.onNodeWithTag("prog_key_F").performClick()
        composeRule.onNodeWithTag("prog_key_F").performClick()

        composeRule.onNodeWithText("255").assertIsDisplayed()
        composeRule.onNodeWithText("377").assertIsDisplayed()
    }
}
