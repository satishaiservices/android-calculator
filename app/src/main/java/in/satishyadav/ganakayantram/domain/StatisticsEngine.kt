package `in`.satishyadav.ganakayantram.domain

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

data class StatPoint(val x: Double, val y: Double = 0.0)

data class SingleVarStats(
    val n: Int,
    val sumX: Double,
    val sumX2: Double,
    val meanX: Double,
    val popStdDevX: Double,
    val sampleStdDevX: Double?
)

data class RegressionResult(
    val regType: RegType,
    val n: Int,
    val a: Double,
    val b: Double,
    val c: Double? = null,
    val r: Double? = null,
    val sumX: Double,
    val sumX2: Double,
    val meanX: Double,
    val popStdDevX: Double,
    val sampleStdDevX: Double?,
    val sumY: Double,
    val sumY2: Double,
    val sumXY: Double,
    val meanY: Double,
    val popStdDevY: Double,
    val sampleStdDevY: Double?
) {
    fun predictY(x: Double): Double? = when (regType) {
        RegType.LINEAR -> a + b * x
        RegType.LOGARITHMIC -> if (x > 0.0) a + b * ln(x) else null
        RegType.EXPONENTIAL -> a * exp(b * x)
        RegType.POWER -> if (x > 0.0) a * x.pow(b) else null
        RegType.INVERSE -> if (abs(x) > 1e-12) a + b / x else null
        RegType.QUADRATIC -> a + b * x + (c ?: 0.0) * x * x
    }
}

object StatisticsEngine {

    private const val EPS = 1e-12

    fun computeSingleVar(points: List<StatPoint>): SingleVarStats? {
        if (points.isEmpty()) return null
        val n = points.size
        val sumX = points.sumOf { it.x }
        val sumX2 = points.sumOf { it.x * it.x }
        val meanX = sumX / n
        val varPop = ((sumX2 / n) - meanX * meanX).coerceAtLeast(0.0)
        val popStd = sqrt(varPop)
        val sampleStd = if (n > 1) {
            val s2 = (points.sumOf { (it.x - meanX) * (it.x - meanX) } / (n - 1)).coerceAtLeast(0.0)
            sqrt(s2)
        } else null

        return SingleVarStats(
            n = n,
            sumX = sumX,
            sumX2 = sumX2,
            meanX = meanX,
            popStdDevX = popStd,
            sampleStdDevX = sampleStd
        )
    }

    fun computeRegression(points: List<StatPoint>, regType: RegType): RegressionResult? {
        if (points.size < 2) return null
        if (regType == RegType.QUADRATIC && points.size < 3) return null

        val xStats = computeSingleVar(points) ?: return null
        val n = points.size
        val sumY = points.sumOf { it.y }
        val sumY2 = points.sumOf { it.y * it.y }
        val sumXY = points.sumOf { it.x * it.y }
        val meanY = sumY / n
        val popStdY = sqrt(((sumY2 / n) - meanY * meanY).coerceAtLeast(0.0))
        val sampleStdY = sqrt((points.sumOf { (it.y - meanY) * (it.y - meanY) } / (n - 1)).coerceAtLeast(0.0))

        if (regType == RegType.QUADRATIC) {
            val s0 = n.toDouble()
            val s1 = points.sumOf { it.x }
            val s2 = points.sumOf { it.x * it.x }
            val s3 = points.sumOf { it.x * it.x * it.x }
            val s4 = points.sumOf { it.x * it.x * it.x * it.x }
            val sy0 = sumY
            val sy1 = sumXY
            val sy2 = points.sumOf { it.x * it.x * it.y }

            val sol = EquationSolver.solveLinear3(
                rows = arrayOf(
                    doubleArrayOf(s0, s1, s2),
                    doubleArrayOf(s1, s2, s3),
                    doubleArrayOf(s2, s3, s4)
                ),
                rhs = doubleArrayOf(sy0, sy1, sy2)
            )
            if (sol !is EqnSolution.Linear3) return null

            val ssTot = points.sumOf { (it.y - meanY) * (it.y - meanY) }
            val ssRes = points.sumOf {
                val pred = sol.x + sol.y * it.x + sol.z * it.x * it.x
                (it.y - pred) * (it.y - pred)
            }
            val rSquared = if (ssTot > EPS) (1.0 - ssRes / ssTot).coerceIn(0.0, 1.0) else 1.0

            return RegressionResult(
                regType = regType,
                n = n,
                a = sol.x,
                b = sol.y,
                c = sol.z,
                r = sqrt(rSquared),
                sumX = xStats.sumX,
                sumX2 = xStats.sumX2,
                meanX = xStats.meanX,
                popStdDevX = xStats.popStdDevX,
                sampleStdDevX = xStats.sampleStdDevX,
                sumY = sumY,
                sumY2 = sumY2,
                sumXY = sumXY,
                meanY = meanY,
                popStdDevY = popStdY,
                sampleStdDevY = sampleStdY
            )
        }

        // Transform (x, y) into linearized (u, v)
        val uv = ArrayList<Pair<Double, Double>>(n)
        for (p in points) {
            val mapped = when (regType) {
                RegType.LINEAR -> p.x to p.y
                RegType.LOGARITHMIC -> {
                    if (p.x <= 0.0) return null
                    ln(p.x) to p.y
                }
                RegType.EXPONENTIAL -> {
                    if (p.y <= 0.0) return null
                    p.x to ln(p.y)
                }
                RegType.POWER -> {
                    if (p.x <= 0.0 || p.y <= 0.0) return null
                    ln(p.x) to ln(p.y)
                }
                RegType.INVERSE -> {
                    if (abs(p.x) < EPS) return null
                    (1.0 / p.x) to p.y
                }
                RegType.QUADRATIC -> error("Handled above")
            }
            uv.add(mapped)
        }

        val su = uv.sumOf { it.first }
        val sv = uv.sumOf { it.second }
        val su2 = uv.sumOf { it.first * it.first }
        val sv2 = uv.sumOf { it.second * it.second }
        val suv = uv.sumOf { it.first * it.second }

        val denomU = n * su2 - su * su
        if (abs(denomU) < EPS) return null
        val b = (n * suv - su * sv) / denomU
        val aLin = (sv - b * su) / n

        val denomV = n * sv2 - sv * sv
        val r = if (denomU > 0.0 && denomV > 0.0) {
            (n * suv - su * sv) / sqrt(denomU * denomV)
        } else 0.0

        val a = when (regType) {
            RegType.EXPONENTIAL, RegType.POWER -> exp(aLin)
            else -> aLin
        }

        return RegressionResult(
            regType = regType,
            n = n,
            a = a,
            b = b,
            c = null,
            r = r,
            sumX = xStats.sumX,
            sumX2 = xStats.sumX2,
            meanX = xStats.meanX,
            popStdDevX = xStats.popStdDevX,
            sampleStdDevX = xStats.sampleStdDevX,
            sumY = sumY,
            sumY2 = sumY2,
            sumXY = sumXY,
            meanY = meanY,
            popStdDevY = popStdY,
            sampleStdDevY = sampleStdY
        )
    }
}
