package `in`.satishyadav.ganakayantram.domain

import kotlin.math.abs
import kotlin.math.max

object CalculusEngine {

    /**
     * 5-point central numerical derivative d/dx f(x) at x = point.
     */
    fun derivative(
        point: Double,
        evaluator: (Double) -> Double
    ): Double {
        val h = max(1e-5, abs(point) * 1e-5)
        val f1 = evaluator(point + h)
        val f2 = evaluator(point - h)
        val f3 = evaluator(point + 2.0 * h)
        val f4 = evaluator(point - 2.0 * h)
        val res = (-f3 + 8.0 * f1 - 8.0 * f2 + f4) / (12.0 * h)
        if (!res.isFinite()) throw ArithmeticException("Derivative undefined")
        return res
    }

    /**
     * Composite Simpson's rule definite integral of f(x) over [a, b].
     */
    fun integrateSimpson(
        a: Double,
        b: Double,
        panels: Int = 200,
        evaluator: (Double) -> Double
    ): Double {
        if (a == b) return 0.0
        val n = if (panels % 2 == 0) panels else panels + 1
        val h = (b - a) / n
        var sum = evaluator(a) + evaluator(b)
        for (i in 1 until n) {
            val x = a + i * h
            val weight = if (i % 2 == 0) 2.0 else 4.0
            sum += weight * evaluator(x)
        }
        val res = (h / 3.0) * sum
        if (!res.isFinite()) throw ArithmeticException("Integral undefined")
        return res
    }

    /**
     * Newton-Raphson numerical solver for f(x) = 0 starting at initialGuess.
     */
    fun solveNewtonRaphson(
        initialGuess: Double,
        maxIterations: Int = 100,
        tolerance: Double = 1e-10,
        evaluator: (Double) -> Double
    ): Double {
        var x = initialGuess
        for (iter in 0 until maxIterations) {
            val fx = evaluator(x)
            if (!fx.isFinite()) throw ArithmeticException("Function undefined near $x")
            if (abs(fx) < tolerance) return x

            val dfx = derivative(x, evaluator)
            if (abs(dfx) < 1e-14) {
                // Small perturbation to escape flat stationary point
                x += 1e-4
                continue
            }

            var step = fx / dfx
            // Damping safeguard for steep steps
            if (abs(step) > 1e4) step = step.coerceIn(-1e4, 1e4)
            val nextX = x - step
            if (!nextX.isFinite()) throw ArithmeticException("Diverged")
            if (abs(nextX - x) < tolerance && abs(evaluator(nextX)) < 1e-6) {
                return nextX
            }
            x = nextX
        }
        val finalFx = evaluator(x)
        if (abs(finalFx) < 1e-5) return x
        throw ArithmeticException("No root found near guess")
    }
}
