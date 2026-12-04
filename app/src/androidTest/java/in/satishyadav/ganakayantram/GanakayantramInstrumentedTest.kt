package `in`.satishyadav.ganakayantram

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GanakayantramInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunches_evaluatesExpression_andOpensAboutAndHistory() {
        composeRule.onNodeWithText("Gaṇakayantram").assertIsDisplayed()

        composeRule.onNodeWithText("9").performClick()
        composeRule.onNodeWithText("×").performClick()
        composeRule.onNodeWithText("6").performClick()
        composeRule.onNodeWithText("=").performClick()
        composeRule.onNodeWithText("54").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Calculation History").performClick()
        composeRule.onNodeWithText("Calculation History").assertIsDisplayed()
        composeRule.onNodeWithText("9×6").assertIsDisplayed()
        composeRule.onNodeWithText("Clear All History").performClick()
        composeRule.onNodeWithText("Cancel").performClick()
    }

    @Test
    fun aboutModal_opensAndDisplaysCreatorBio() {
        composeRule.onNodeWithContentDescription("About Gaṇakayantram").performClick()
        composeRule.onNodeWithText("Taboola and MSN", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("- Email: hello@satishyadav.in").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
    }
}
