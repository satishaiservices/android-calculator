package `in`.satishyadav.ganakayantram.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

enum class AngleUnit {
    DEG,
    RAD,
    GRA
}

sealed interface DisplayFormat {
    data object NORM : DisplayFormat
    data class FIX(val places: Int) : DisplayFormat
    data class SCI(val sigDigits: Int) : DisplayFormat
}

enum class CalcMode(val label: String) {
    COMP("COMP"),
    CMPLX("CMPLX"),
    SD("SD"),
    REG("REG"),
    EQN("EQN"),
    MAT("MAT"),
    VCT("VCT")
}

enum class RegType(val label: String, val formula: String) {
    LINEAR("Lin", "y = A + Bx"),
    LOGARITHMIC("Log", "y = A + B ln(x)"),
    EXPONENTIAL("Exp", "y = A·e^(Bx)"),
    POWER("Pwr", "y = A·x^B"),
    INVERSE("Inv", "y = A + B/x"),
    QUADRATIC("Quad", "y = A + Bx + Cx²")
}

enum class FractionMode {
    NONE,
    MIXED,
    IMPROPER
}

data class Complex(val re: Double, val im: Double) {
    val magnitude: Double get() = hypot(re, im)

    fun arg(angleUnit: AngleUnit): Double {
        val rad = atan2(im, re)
        return fromRadians(rad, angleUnit)
    }

    fun conjg(): Complex = Complex(re, -im)

    operator fun plus(other: Complex) = Complex(re + other.re, im + other.im)
    operator fun minus(other: Complex) = Complex(re - other.re, im - other.im)
    operator fun times(other: Complex) = Complex(
        re * other.re - im * other.im,
        re * other.im + im * other.re
    )

    operator fun div(other: Complex): Complex {
        val denom = other.re * other.re + other.im * other.im
        if (denom == 0.0) throw ArithmeticException("Division by zero")
        return Complex(
            (re * other.re + im * other.im) / denom,
            (im * other.re - re * other.im) / denom
        )
    }

    fun pow(exponent: Int): Complex {
        if (exponent == 0) return ONE
        var result = ONE
        var base = this
        var exp = abs(exponent)
        while (exp > 0) {
            if (exp and 1 == 1) result *= base
            base *= base
            exp = exp ushr 1
        }
        return if (exponent < 0) ONE / result else result
    }

    fun powComplex(exponent: Complex): Complex {
        if (re == 0.0 && im == 0.0) {
            if (exponent.re == 0.0 && exponent.im == 0.0) return ONE
            if (exponent.re > 0.0 && exponent.im == 0.0) return ZERO
            throw ArithmeticException("Division by zero")
        }
        val lnZ = lnComplex()
        return (lnZ * exponent).expComplex()
    }

    fun sqrtComplex(): Complex {
        val r = magnitude
        val realPart = sqrt((r + re) / 2.0)
        val imagSign = if (im < 0.0) -1.0 else 1.0
        val imagPart = imagSign * sqrt((r - re).coerceAtLeast(0.0) / 2.0)
        return Complex(realPart, imagPart)
    }

    fun lnComplex(): Complex {
        if (re == 0.0 && im == 0.0) throw ArithmeticException("Log of zero")
        return Complex(ln(magnitude), atan2(im, re))
    }

    fun expComplex(): Complex {
        val eRe = exp(re)
        return Complex(eRe * cos(im), eRe * sin(im))
    }

    companion object {
        val ZERO = Complex(0.0, 0.0)
        val ONE = Complex(1.0, 0.0)
        val I = Complex(0.0, 1.0)

        fun fromPolar(r: Double, theta: Double, angleUnit: AngleUnit): Complex {
            val rad = toRadians(theta, angleUnit)
            return Complex(r * cos(rad), r * sin(rad))
        }

        fun toRadians(value: Double, angleUnit: AngleUnit): Double = when (angleUnit) {
            AngleUnit.DEG -> value * PI / 180.0
            AngleUnit.RAD -> value
            AngleUnit.GRA -> value * PI / 200.0
        }

        fun fromRadians(rad: Double, angleUnit: AngleUnit): Double = when (angleUnit) {
            AngleUnit.DEG -> rad * 180.0 / PI
            AngleUnit.RAD -> rad
            AngleUnit.GRA -> rad * 200.0 / PI
        }
    }
}
