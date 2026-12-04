package `in`.satishyadav.ganakayantram.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong

object NumberFormatter {

    fun formatScalar(
        value: BigDecimal,
        displayFormat: DisplayFormat = DisplayFormat.NORM,
        engShift: Int = 0
    ): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        if (engShift != 0) {
            return formatEngineering(normalized.toDouble(), engShift)
        }

        return when (displayFormat) {
            is DisplayFormat.NORM -> formatNorm(normalized)
            is DisplayFormat.FIX -> formatFix(normalized, displayFormat.places)
            is DisplayFormat.SCI -> formatSci(normalized, displayFormat.sigDigits)
        }
    }

    fun formatDouble(
        value: Double,
        displayFormat: DisplayFormat = DisplayFormat.NORM,
        engShift: Int = 0
    ): String {
        if (!value.isFinite()) return "Math Error"
        val clean = if (abs(value) < 1e-13) 0.0 else value
        val bd = BigDecimal(clean, MathContext(12, RoundingMode.HALF_UP))
        return formatScalar(bd, displayFormat, engShift)
    }

    fun formatComplex(
        c: Complex,
        polar: Boolean = false,
        angleUnit: AngleUnit = AngleUnit.DEG,
        displayFormat: DisplayFormat = DisplayFormat.NORM
    ): String {
        val re = if (abs(c.re) < 1e-12) 0.0 else c.re
        val im = if (abs(c.im) < 1e-12) 0.0 else c.im
        val clean = Complex(re, im)

        if (polar) {
            val rStr = formatDouble(clean.magnitude, displayFormat)
            val thetaStr = formatDouble(clean.arg(angleUnit), displayFormat)
            return "$rStr∠$thetaStr"
        }

        if (im == 0.0) return formatDouble(re, displayFormat)
        if (re == 0.0) {
            return when (im) {
                1.0 -> "i"
                -1.0 -> "-i"
                else -> "${formatDouble(im, displayFormat)}i"
            }
        }
        val sign = if (im < 0.0) " − " else " + "
        val absIm = abs(im)
        val imStr = if (abs(absIm - 1.0) < 1e-12) "i" else "${formatDouble(absIm, displayFormat)}i"
        return "${formatDouble(re, displayFormat)}$sign$imStr"
    }

    private fun formatNorm(normalized: BigDecimal): String {
        if (normalized.compareTo(BigDecimal.ZERO) == 0) return "0"
        val absVal = normalized.abs()
        val plain = normalized.toPlainString()
        return if (plain.length > 18 || absVal >= BigDecimal("1E16") || absVal < BigDecimal("1E-9")) {
            normalized.round(MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toString()
        } else {
            plain
        }
    }

    private fun formatFix(value: BigDecimal, places: Int): String {
        val clamped = places.coerceIn(0, 9)
        return value.setScale(clamped, RoundingMode.HALF_UP).toPlainString()
    }

    private fun formatSci(value: BigDecimal, sigDigits: Int): String {
        val digits = sigDigits.coerceIn(1, 10)
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            val zeros = if (digits > 1) "." + "0".repeat(digits - 1) else ""
            return "0$zeros×10^0"
        }
        val rounded = value.round(MathContext(digits, RoundingMode.HALF_UP))
        val d = rounded.toDouble()
        if (!d.isFinite() || d == 0.0) return "0×10^0"
        val exp = floor(log10(abs(d))).toInt()
        val mantissa = rounded.movePointLeft(exp).setScale(digits - 1, RoundingMode.HALF_UP)
        return "${mantissa.toPlainString()}×10^$exp"
    }

    private fun formatEngineering(value: Double, shiftSteps: Int): String {
        if (value == 0.0) return "0×10^0"
        val baseExp = floor(log10(abs(value)) / 3.0).toInt() * 3
        val targetExp = baseExp + (shiftSteps * 3)
        val mantissa = value / 10.0.pow(targetExp)
        val mantissaStr = formatNorm(BigDecimal(mantissa, MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros())
        return "$mantissaStr×10^$targetExp"
    }

    /**
     * Converts a decimal value into a simplified rational fraction p/q (max denominator 9999)
     * using continued fractions, matching Casio fx-991MS a b/c & d/c modes.
     */
    fun toFractionString(value: Double, mode: FractionMode, maxDenom: Int = 9999): String? {
        if (!value.isFinite() || mode == FractionMode.NONE) return null
        val sign = if (value < 0) "-" else ""
        val absVal = abs(value)
        val whole = floor(absVal).toLong()
        val frac = absVal - whole

        if (frac < 1e-10) return "$sign$whole"

        var h1 = 1L
        var h2 = 0L
        var k1 = 0L
        var k2 = 1L
        var b = frac
        var iterations = 0
        while (iterations < 32) {
            iterations++
            val a = floor(b).toLong()
            val auxH = a * h1 + h2
            val auxK = a * k1 + k2
            if (auxK > maxDenom) break
            h2 = h1
            h1 = auxH
            k2 = k1
            k1 = auxK
            val rem = b - a
            if (rem < 1e-11) break
            b = 1.0 / rem
        }

        if (k1 <= 1L) {
            val roundedWhole = whole + h1
            return "$sign$roundedWhole"
        }

        // Verify approximation error is small enough to be meaningful
        val approx = whole + h1.toDouble() / k1.toDouble()
        if (abs(approx - absVal) > 1e-6) return null

        return when (mode) {
            FractionMode.MIXED -> if (whole == 0L) "$sign$h1/$k1" else "$sign$whole $h1/$k1"
            FractionMode.IMPROPER -> {
                val num = whole * k1 + h1
                "$sign$num/$k1"
            }
            FractionMode.NONE -> null
        }
    }

    /**
     * Converts decimal degrees to sexagesimal DMS (Degrees°Minutes'Seconds").
     */
    fun toDmsString(decimalDegrees: Double): String {
        if (!decimalDegrees.isFinite()) return "Math Error"
        val sign = if (decimalDegrees < 0) "-" else ""
        val absDeg = abs(decimalDegrees)
        var d = floor(absDeg).toLong()
        val remMin = (absDeg - d) * 60.0
        var m = floor(remMin).toLong()
        var s = (remMin - m) * 60.0
        val sRounded = (s * 100.0).roundToLong() / 100.0
        s = sRounded
        if (s >= 60.0) {
            s -= 60.0
            m += 1
        }
        if (m >= 60L) {
            m -= 60L
            d += 1
        }
        val secStr = if (abs(s - s.roundToLong()) < 1e-6) {
            s.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.2f", s).trimEnd('0').trimEnd('.')
        }
        return "$sign${d}°${m}'${secStr}\""
    }
}
