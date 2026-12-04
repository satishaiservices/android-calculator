package `in`.satishyadav.ganakayantram.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class CalculatorKeyColors(
    val keypadSurface: Color,
    val numeralContainer: Color,
    val numeralContent: Color,
    val operatorContainer: Color,
    val operatorContent: Color,
    val equalsContainer: Color,
    val equalsContent: Color,
    val utilityContainer: Color,
    val utilityContent: Color,
    val clearContainer: Color,
    val clearContent: Color,
    val accentLogo: Color,
    val isDark: Boolean
)

private val DayKeyColors = CalculatorKeyColors(
    keypadSurface = CoffeePalette.DaySurface,
    numeralContainer = CoffeePalette.DayNumeralKey,
    numeralContent = CoffeePalette.DayNumeralText,
    operatorContainer = CoffeePalette.DayOperatorKey,
    operatorContent = CoffeePalette.DayOperatorText,
    equalsContainer = CoffeePalette.DayEqualsKey,
    equalsContent = CoffeePalette.DayEqualsText,
    utilityContainer = CoffeePalette.DayUtilityKey,
    utilityContent = CoffeePalette.DayUtilityText,
    clearContainer = CoffeePalette.DayClearKey,
    clearContent = CoffeePalette.DayClearText,
    accentLogo = CoffeePalette.DayTertiary,
    isDark = false
)

private val NightKeyColors = CalculatorKeyColors(
    keypadSurface = CoffeePalette.NightSurface,
    numeralContainer = CoffeePalette.NightNumeralKey,
    numeralContent = CoffeePalette.NightNumeralText,
    operatorContainer = CoffeePalette.NightOperatorKey,
    operatorContent = CoffeePalette.NightOperatorText,
    equalsContainer = CoffeePalette.NightEqualsKey,
    equalsContent = CoffeePalette.NightEqualsText,
    utilityContainer = CoffeePalette.NightUtilityKey,
    utilityContent = CoffeePalette.NightUtilityText,
    clearContainer = CoffeePalette.NightClearKey,
    clearContent = CoffeePalette.NightClearText,
    accentLogo = CoffeePalette.NightEqualsKey,
    isDark = true
)

val LocalCalculatorKeyColors = staticCompositionLocalOf { DayKeyColors }

private val DayColorScheme = lightColorScheme(
    primary = CoffeePalette.DayPrimary,
    onPrimary = CoffeePalette.DayOnPrimary,
    secondary = CoffeePalette.DaySecondary,
    onSecondary = CoffeePalette.DayOnSecondary,
    tertiary = CoffeePalette.DayTertiary,
    onTertiary = CoffeePalette.DayOnTertiary,
    background = CoffeePalette.DayBackground,
    onBackground = CoffeePalette.DayOnBackground,
    surface = CoffeePalette.DaySurface,
    onSurface = CoffeePalette.DayOnSurface,
    surfaceVariant = CoffeePalette.DaySurfaceVariant,
    onSurfaceVariant = CoffeePalette.DayOnSurfaceVariant,
    error = CoffeePalette.DayError
)

private val NightColorScheme = darkColorScheme(
    primary = CoffeePalette.NightPrimary,
    onPrimary = CoffeePalette.NightOnPrimary,
    secondary = CoffeePalette.NightSecondary,
    onSecondary = CoffeePalette.NightOnSecondary,
    tertiary = CoffeePalette.NightTertiary,
    onTertiary = CoffeePalette.NightOnTertiary,
    background = CoffeePalette.NightBackground,
    onBackground = CoffeePalette.NightOnBackground,
    surface = CoffeePalette.NightSurface,
    onSurface = CoffeePalette.NightOnSurface,
    surfaceVariant = CoffeePalette.NightSurfaceVariant,
    onSurfaceVariant = CoffeePalette.NightOnSurfaceVariant,
    error = CoffeePalette.NightError
)

private val GanakayantramTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun GanakayantramTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NightColorScheme else DayColorScheme
    val keyColors = if (darkTheme) NightKeyColors else DayKeyColors

    CompositionLocalProvider(LocalCalculatorKeyColors provides keyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GanakayantramTypography,
            content = content
        )
    }
}
