package `in`.satishyadav.ganakayantram.domain

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.sqrt

data class MatrixData(
    val rows: Int,
    val cols: Int,
    val values: List<Double>
) {
    init {
        require(rows in 1..3 && cols in 1..3) { "Matrix dimensions must be 1..3" }
        require(values.size == rows * cols) { "Expected ${rows * cols} elements" }
    }

    operator fun get(r: Int, c: Int): Double = values[r * cols + c]

    fun transpose(): MatrixData {
        val out = MutableList(rows * cols) { 0.0 }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                out[c * rows + r] = this[r, c]
            }
        }
        return MatrixData(cols, rows, out)
    }

    operator fun plus(other: MatrixData): MatrixData {
        require(rows == other.rows && cols == other.cols) { "Dimension mismatch for addition" }
        return MatrixData(rows, cols, values.zip(other.values) { a, b -> a + b })
    }

    operator fun minus(other: MatrixData): MatrixData {
        require(rows == other.rows && cols == other.cols) { "Dimension mismatch for subtraction" }
        return MatrixData(rows, cols, values.zip(other.values) { a, b -> a - b })
    }

    fun scale(scalar: Double): MatrixData =
        MatrixData(rows, cols, values.map { it * scalar })

    operator fun times(other: MatrixData): MatrixData {
        require(cols == other.rows) { "Dimension mismatch for multiplication" }
        val out = MutableList(rows * other.cols) { 0.0 }
        for (r in 0 until rows) {
            for (c in 0 until other.cols) {
                var sum = 0.0
                for (k in 0 until cols) {
                    sum += this[r, k] * other[k, c]
                }
                out[r * other.cols + c] = sum
            }
        }
        return MatrixData(rows, other.cols, out)
    }

    fun determinant(): Double {
        require(rows == cols) { "Determinant requires square matrix" }
        return when (rows) {
            1 -> this[0, 0]
            2 -> this[0, 0] * this[1, 1] - this[0, 1] * this[1, 0]
            3 -> {
                val a = this[0, 0] * (this[1, 1] * this[2, 2] - this[1, 2] * this[2, 1])
                val b = this[0, 1] * (this[1, 0] * this[2, 2] - this[1, 2] * this[2, 0])
                val c = this[0, 2] * (this[1, 0] * this[2, 1] - this[1, 1] * this[2, 0])
                a - b + c
            }
            else -> error("Unsupported matrix size")
        }
    }

    fun inverse(): MatrixData {
        val det = determinant()
        require(abs(det) > 1e-12) { "Matrix is singular (det = 0)" }
        return when (rows) {
            1 -> MatrixData(1, 1, listOf(1.0 / det))
            2 -> MatrixData(
                2, 2,
                listOf(
                    this[1, 1] / det, -this[0, 1] / det,
                    -this[1, 0] / det, this[0, 0] / det
                )
            )
            3 -> {
                val c00 = (this[1, 1] * this[2, 2] - this[1, 2] * this[2, 1]) / det
                val c01 = -(this[0, 1] * this[2, 2] - this[0, 2] * this[2, 1]) / det
                val c02 = (this[0, 1] * this[1, 2] - this[0, 2] * this[1, 1]) / det
                val c10 = -(this[1, 0] * this[2, 2] - this[1, 2] * this[2, 0]) / det
                val c11 = (this[0, 0] * this[2, 2] - this[0, 2] * this[2, 0]) / det
                val c12 = -(this[0, 0] * this[1, 2] - this[0, 2] * this[1, 0]) / det
                val c20 = (this[1, 0] * this[2, 1] - this[1, 1] * this[2, 0]) / det
                val c21 = -(this[0, 0] * this[2, 1] - this[0, 1] * this[2, 0]) / det
                val c22 = (this[0, 0] * this[1, 1] - this[0, 1] * this[1, 0]) / det
                MatrixData(3, 3, listOf(c00, c01, c02, c10, c11, c12, c20, c21, c22))
            }
            else -> error("Unsupported matrix size")
        }
    }

    companion object {
        fun zero(rows: Int, cols: Int): MatrixData =
            MatrixData(rows, cols, List(rows * cols) { 0.0 })
    }
}

data class Vector3(val x: Double, val y: Double, val z: Double) {
    val magnitude: Double get() = sqrt(x * x + y * y + z * z)

    operator fun plus(other: Vector3) = Vector3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vector3) = Vector3(x - other.x, y - other.y, z - other.z)
    fun scale(scalar: Double) = Vector3(x * scalar, y * scalar, z * scalar)

    fun dot(other: Vector3): Double = x * other.x + y * other.y + z * other.z

    fun cross(other: Vector3): Vector3 = Vector3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun angleBetween(other: Vector3, angleUnit: AngleUnit): Double {
        val denom = magnitude * other.magnitude
        require(denom > 1e-12) { "Zero vector has undefined angle" }
        val cosTheta = (dot(other) / denom).coerceIn(-1.0, 1.0)
        return Complex.fromRadians(acos(cosTheta), angleUnit)
    }

    companion object {
        val ZERO = Vector3(0.0, 0.0, 0.0)
    }
}
