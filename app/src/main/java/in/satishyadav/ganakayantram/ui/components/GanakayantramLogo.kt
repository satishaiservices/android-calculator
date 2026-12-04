package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.satishyadav.ganakayantram.ui.theme.LocalCalculatorKeyColors

/**
 * Top-bar mini logo matching the adaptive launcher icon's geometric abacus/calculator grid emblem.
 */
@Composable
fun GanakayantramMiniLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val keyColors = LocalCalculatorKeyColors.current
    val containerColor = if (keyColors.isDark) keyColors.operatorContainer else MaterialTheme.colorScheme.primary
    val strokeAndBeadColor = if (keyColors.isDark) MaterialTheme.colorScheme.primary else Color(0xFFFAF5F0)
    val accentColor = keyColors.accentLogo

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Rounded badge background
        drawRoundRect(
            color = containerColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.24f, h * 0.24f)
        )

        // Inner abacus/calculator frame
        val pad = w * 0.17f
        val frameSize = w - (pad * 2f)
        drawRoundRect(
            color = strokeAndBeadColor,
            topLeft = Offset(pad, pad),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(w * 0.10f, h * 0.10f),
            style = Stroke(width = w * 0.065f)
        )

        // Divider beam
        val beamY = h * 0.39f
        drawLine(
            color = strokeAndBeadColor,
            start = Offset(pad + w * 0.03f, beamY),
            end = Offset(w - pad - w * 0.03f, beamY),
            strokeWidth = w * 0.05f
        )

        // Readout indicator pill in display window
        drawRoundRect(
            color = strokeAndBeadColor,
            topLeft = Offset(w * 0.50f, h * 0.255f),
            size = Size(w * 0.23f, h * 0.065f),
            cornerRadius = CornerRadius(w * 0.03f, h * 0.03f)
        )

        // Bead / key matrix
        val r = w * 0.056f
        val row1Y = h * 0.525f
        val row2Y = h * 0.70f
        val col1X = w * 0.34f
        val col2X = w * 0.50f
        val col3X = w * 0.67f

        drawCircle(color = strokeAndBeadColor, radius = r, center = Offset(col1X, row1Y))
        drawCircle(color = strokeAndBeadColor, radius = r, center = Offset(col2X, row1Y))
        drawCircle(color = strokeAndBeadColor, radius = r, center = Offset(col3X, row1Y))

        drawCircle(color = strokeAndBeadColor, radius = r, center = Offset(col1X, row2Y))
        drawCircle(color = strokeAndBeadColor, radius = r, center = Offset(col2X, row2Y))

        // Burnished Copper / Warm Amber equals pill
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.59f, row2Y - r * 0.95f),
            size = Size(w * 0.17f, r * 1.9f),
            cornerRadius = CornerRadius(r * 0.7f, r * 0.7f)
        )
    }
}
