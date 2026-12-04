package `in`.satishyadav.ganakayantram.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.sqrt

sealed interface EqnSolution {
    data class Linear2(val x: Double, val y: Double) : EqnSolution
    data class Linear3(val x: Double, val y: Double, val z: Double) : EqnSolution
    data class PolynomialRoots(val roots: List<Complex>) : EqnSolution
    data class Error(val message: String) : EqnSolution
}

object EquationSolver {

    private const val EPS = 1e-12

    /**
     * Solves:
     * a1*x + b1*y = c1
     * a2*x + b2*y = c2
     */
    fun solveLinear2(
        a1: Double, b1: Double, c1: Double,
        a2: Double, b2: Double, c2: Double
    ): EqnSolution {
        val det = a1 * b2 - a2 * b1
        if (abs(det) < EPS) return EqnSolution.Error("No unique solution (det = 0)")
        val x = (c1 * b2 - c2 * b1) / det
        val y = (a1 * c2 - a2 * c1) / det
        return EqnSolution.Linear2(x, y)
    }

    /**
     * Solves a 3x3 linear system A*x = b via Gaussian elimination with partial pivoting.
     */
    fun solveLinear3(
        rows: Array<DoubleArray>,
        rhs: DoubleArray
    ): EqnSolution {
        require(rows.size == 3 && rhs.size == 3)
        val a = Array(3) { r -> doubleArrayOf(rows[r][0], rows[r][1], rows[r][2], rhs[r]) }

        for (col in 0 until 3) {
            var pivot = col
            for (r in col + 1 until 3) {
                if (abs(a[r][col]) > abs(a[pivot][col])) pivot = r
            }
            if (abs(a[pivot][col]) < EPS) {
                return EqnSolution.Error("No unique solution (singular system)")
            }
            if (pivot != col) {
                val tmp = a[col]
                a[col] = a[pivot]
                a[pivot] = tmp
            }
            val div = a[col][col]
            for (c in col..3) a[col][c] /= div
            for (r in 0 until 3) {
                if (r != col) {
                    val factor = a[r][col]
                    for (c in col..3) a[r][c] -= factor * a[col][c]
                }
            }
        }
        return EqnSolution.Linear3(a[0][3], a[1][3], a[2][3])
    }

    /**
     * Solves a*x^2 + b*x + c = 0 (real and complex roots).
     */
    fun solveQuadratic(a: Double, b: Double, c: Double): EqnSolution {
        if (abs(a) < EPS) {
            if (abs(b) < EPS) return EqnSolution.Error("Invalid equation (a = 0, b = 0)")
            return EqnSolution.PolynomialRoots(listOf(Complex(-c / b, 0.0)))
        }
        val disc = b * b - 4.0 * a * c
        return if (disc >= 0.0) {
            val sqrtD = sqrt(disc)
            val x1 = (-b + sqrtD) / (2.0 * a)
            val x2 = (-b - sqrtD) / (2.0 * a)
            EqnSolution.PolynomialRoots(listOf(Complex(x1, 0.0), Complex(x2, 0.0)))
        } else {
            val realPart = -b / (2.0 * a)
            val imagPart = sqrt(-disc) / (2.0 * a)
            EqnSolution.PolynomialRoots(
                listOf(
                    Complex(realPart, imagPart),
                    Complex(realPart, -imagPart)
                )
            )
        }
    }

    /**
     * Solves a*x^3 + b*x^2 + c*x + d = 0 using Cardano / trigonometric depressed cubic.
     */
    fun solveCubic(a: Double, b: Double, c: Double, d: Double): EqnSolution {
        if (abs(a) < EPS) return solveQuadratic(b, c, d)

        val p = b / a
        val q = c / a
        val r = d / a

        val shift = -p / 3.0
        val depressedP = q - (p * p) / 3.0
        val depressedQ = (2.0 * p * p * p) / 27.0 - (p * q) / 3.0 + r

        val disc = (depressedQ * depressedQ) / 4.0 + (depressedP * depressedP * depressedP) / 27.0

        val roots = if (disc > EPS) {
            val sqrtDisc = sqrt(disc)
            val u = cbrt(-depressedQ / 2.0 + sqrtDisc)
            val v = cbrt(-depressedQ / 2.0 - sqrtDisc)
            val realRoot = u + v + shift
            val rePart = -(u + v) / 2.0 + shift
            val imPart = (sqrt(3.0) / 2.0) * (u - v)
            listOf(
                Complex(realRoot, 0.0),
                Complex(rePart, abs(imPart)),
                Complex(rePart, -abs(imPart))
            )
        } else if (abs(disc) <= EPS) {
            if (abs(depressedQ) < EPS) {
                listOf(Complex(shift, 0.0), Complex(shift, 0.0), Complex(shift, 0.0))
            } else {
                val u = cbrt(-depressedQ / 2.0)
                listOf(
                    Complex(2.0 * u + shift, 0.0),
                    Complex(-u + shift, 0.0),
                    Complex(-u + shift, 0.0)
                )
            }
        } else {
            // Three distinct real roots (casus irreducibilis)
            val rho = 2.0 * sqrt(-depressedP / 3.0)
            val cosArg = ((-depressedQ / 2.0) / sqrt((-depressedP / 3.0) * (-depressedP / 3.0) * (-depressedP / 3.0)))
                .coerceIn(-1.0, 1.0)
            val phi = acos(cosArg)
            listOf(
                Complex(rho * cos(phi / 3.0) + shift, 0.0),
                Complex(rho * cos((phi + 2.0 * PI) / 3.0) + shift, 0.0),
                Complex(rho * cos((phi + 4.0 * PI) / 3.0) + shift, 0.0)
            )
        }
        return EqnSolution.PolynomialRoots(roots)
    }
}
