package `in`.satishyadav.ganakayantram.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

class FullMathAndSecurityQaTest {

    // ------------------------------------------------------------
    // 1. Precision & Order of Operations
    // ------------------------------------------------------------

    @Test
    fun bigDecimalPrecision_handlesFloatingPointEdgeAnd15DigitNumbers() {
        val dec = ExpressionParser.evaluate("0.1 + 0.2") as EvaluationResult.Success
        assertEquals("0.3", dec.formatted)

        val large1 = ExpressionParser.evaluate("123456789012345 + 1") as EvaluationResult.Success
        assertEquals("123456789012346", large1.formatted)

        val large2 = ExpressionParser.evaluate("999999999999999 − 123456789012345") as EvaluationResult.Success
        assertEquals("876543210987654", large2.formatted)
    }

    @Test
    fun nestedParenthesesAndImplicitMultiplication_followStandardOrder() {
        val nested = ExpressionParser.evaluate("((2 + 3) × (4 + (5 − 1))) ÷ 2") as EvaluationResult.Success
        assertEquals("20", nested.formatted)

        val implicitParens = ExpressionParser.evaluate("3(4+5)") as EvaluationResult.Success
        assertEquals("27", implicitParens.formatted)

        val twoPi = ExpressionParser.evaluate("2π") as EvaluationResult.Success
        assertEquals(2.0 * PI, twoPi.rawDecimal.toDouble(), 1e-9)
    }

    // ------------------------------------------------------------
    // 2. Casio fx-991MS Scientific Functions
    // ------------------------------------------------------------

    @Test
    fun trigInDegRadGra_andInverseDomainErrors_workCorrectly() {
        val sinDeg = ExpressionParser.evaluate("sin(30)", AngleUnit.DEG) as EvaluationResult.Success
        assertEquals("0.5", sinDeg.formatted)

        val cosRad = ExpressionParser.evaluate("cos(π)", AngleUnit.RAD) as EvaluationResult.Success
        assertEquals("-1", cosRad.formatted)

        val sinGra = ExpressionParser.evaluate("sin(50)", AngleUnit.GRA) as EvaluationResult.Success
        assertEquals(sqrt(2.0) / 2.0, sinGra.rawDecimal.toDouble(), 1e-9)

        val tanGra = ExpressionParser.evaluate("tan(50)", AngleUnit.GRA) as EvaluationResult.Success
        assertEquals("1", tanGra.formatted)

        assertTrue(ExpressionParser.evaluate("asin(2)", AngleUnit.DEG) is EvaluationResult.Error)
        assertTrue(ExpressionParser.evaluate("acos(-1.5)", AngleUnit.RAD) is EvaluationResult.Error)
    }

    @Test
    fun factorialsAndCombinatorics_handleBoundaryAndErrors() {
        val f0 = ExpressionParser.evaluate("0!") as EvaluationResult.Success
        assertEquals("1", f0.formatted)

        val f170 = ExpressionParser.evaluate("170!")
        assertTrue(f170 is EvaluationResult.Success)

        assertTrue(ExpressionParser.evaluate("(−3)!") is EvaluationResult.Error)
        assertTrue(ExpressionParser.evaluate("2.5!") is EvaluationResult.Error)
        assertTrue(ExpressionParser.evaluate("171!") is EvaluationResult.Error)

        val perm = ExpressionParser.evaluate("10P3") as EvaluationResult.Success
        assertEquals("720", perm.formatted)

        val comb = ExpressionParser.evaluate("10C3") as EvaluationResult.Success
        assertEquals("120", comb.formatted)

        assertTrue(ExpressionParser.evaluate("5C8") is EvaluationResult.Error)
    }

    @Test
    fun complexArithmeticAndPolarConversion_workCorrectly() {
        val rectCtx = EvalContext(angleUnit = AngleUnit.DEG, complexMode = true)
        val prod = ExpressionParser.evaluate("(3+4i)*(1−2i)", rectCtx) as EvaluationResult.Success
        assertEquals("11 − 2i", prod.formatted)

        val polarCtx = EvalContext(angleUnit = AngleUnit.DEG, complexMode = true, polarComplexOutput = true)
        val toPolar = ExpressionParser.evaluate("3+4i", polarCtx) as EvaluationResult.Success
        assertEquals(5.0, toPolar.complexValue!!.magnitude, 1e-9)
        assertTrue(toPolar.formatted.startsWith("5∠"))
    }

    @Test
    fun quadraticAndCubicSolvers_handleRealAndComplexRoots() {
        val qReal = EquationSolver.solveQuadratic(1.0, -5.0, 6.0) as EqnSolution.PolynomialRoots
        val qRoots = qReal.roots.map { it.re }.sorted()
        assertEquals(2.0, qRoots[0], 1e-9)
        assertEquals(3.0, qRoots[1], 1e-9)

        val qComplex = EquationSolver.solveQuadratic(1.0, 2.0, 5.0) as EqnSolution.PolynomialRoots
        assertEquals(-1.0, qComplex.roots[0].re, 1e-9)
        assertEquals(2.0, abs(qComplex.roots[0].im), 1e-9)

        // x^3 - 1 = 0 -> 1 real root (1) and 2 complex conjugate roots (-0.5 ± i*sqrt(3)/2)
        val cubicComplex = EquationSolver.solveCubic(1.0, 0.0, 0.0, -1.0) as EqnSolution.PolynomialRoots
        assertEquals(3, cubicComplex.roots.size)
        val realRoot = cubicComplex.roots.first { abs(it.im) < 1e-7 }
        assertEquals(1.0, realRoot.re, 1e-7)
        val complexRoots = cubicComplex.roots.filter { abs(it.im) >= 1e-7 }
        assertEquals(2, complexRoots.size)
        assertEquals(-0.5, complexRoots[0].re, 1e-7)
        assertEquals(sqrt(3.0) / 2.0, abs(complexRoots[0].im), 1e-7)
    }

    @Test
    fun matrix2x2And3x3_determinantInverseAndSingularHandling_work() {
        val m2 = MatrixData(2, 2, listOf(4.0, 7.0, 2.0, 6.0))
        assertEquals(10.0, m2.determinant(), 1e-9)
        val m2Inv = m2.inverse()
        assertEquals(0.6, m2Inv[0, 0], 1e-9)

        val m3 = MatrixData(
            3, 3,
            listOf(
                1.0, 2.0, 3.0,
                0.0, 1.0, 4.0,
                5.0, 6.0, 0.0
            )
        )
        assertEquals(1.0, m3.determinant(), 1e-9)
        val identity = m3 * m3.inverse()
        assertEquals(1.0, identity[0, 0], 1e-9)
        assertEquals(1.0, identity[1, 1], 1e-9)
        assertEquals(1.0, identity[2, 2], 1e-9)
        assertEquals(0.0, identity[0, 1], 1e-9)

        // Singular matrix Det = 0 graceful handling
        val singular = MatrixData(2, 2, listOf(1.0, 2.0, 2.0, 4.0))
        assertEquals(0.0, singular.determinant(), 1e-9)
        val invResult = runCatching { singular.inverse() }
        assertTrue(invResult.isFailure)
    }

    @Test
    fun vectorDotCross_andNumericalIntegralAndDerivative_work() {
        val a = Vector3(2.0, -3.0, 1.0)
        val b = Vector3(1.0, 4.0, -2.0)
        assertEquals(-12.0, a.dot(b), 1e-9)
        assertEquals(Vector3(2.0, 5.0, 11.0), a.cross(b))

        val integral = ExpressionParser.evaluate("∫(sin(X), 0, π)", AngleUnit.RAD) as EvaluationResult.Success
        assertEquals(2.0, integral.rawDecimal.toDouble(), 1e-6)

        val deriv = ExpressionParser.evaluate("ddx(X^3, 2)", AngleUnit.RAD) as EvaluationResult.Success
        assertEquals(12.0, deriv.rawDecimal.toDouble(), 1e-6)
    }

    // ------------------------------------------------------------
    // 3. India Financial & Unit/Base Converters
    // ------------------------------------------------------------

    @Test
    fun gstForwardAndReverse_acrossAll5Slabs_andEmiAccuracy() {
        val slabs = listOf(3, 5, 12, 18, 28)
        for (rate in slabs) {
            val added = IndiaFinanceEngine.calculateGst(BigDecimal("1000"), rate, isAddGst = true)
            assertEquals(added.igst, added.cgst.add(added.sgst))
            assertEquals(added.totalAmount, added.baseAmount.add(added.igst))

            val removed = IndiaFinanceEngine.calculateGst(added.totalAmount, rate, isAddGst = false)
            assertEquals(BigDecimal("1000.00"), removed.baseAmount)
            assertEquals(added.igst, removed.igst)
        }

        // EMI: 5,00,000 at 8.5% p.a. for 60 months -> ~10258.27
        val emi = IndiaFinanceEngine.calculateEmi(BigDecimal("500000"), BigDecimal("8.5"), 60)
        assertEquals(BigDecimal("10258.27"), emi.monthlyEmi)

        // Zero-interest EMI fallback
        val zeroEmi = IndiaFinanceEngine.calculateEmi(BigDecimal("12000"), BigDecimal.ZERO, 12)
        assertEquals(BigDecimal("1000.00"), zeroEmi.monthlyEmi)
        assertEquals(BigDecimal("0.00"), zeroEmi.totalInterest)
    }

    @Test
    fun temperatureMinus40And64BitBitwiseOps_areAccurate() {
        val c = UnitConverterEngine.temperatureUnits.first { it.id == "C" }
        val f = UnitConverterEngine.temperatureUnits.first { it.id == "F" }
        val minus40 = UnitConverterEngine.convert(BigDecimal("-40"), c, f, ConverterCategory.TEMPERATURE)
        assertEquals("-40", UnitConverterEngine.formatConverted(minus40))

        // 64-bit QWORD operations
        val a = 0x0F0F_0F0F_0F0F_0F0FL
        val b = 0x00FF_00FF_00FF_00FFL
        assertEquals("F0F0F0F0F0F0F0F", ProgrammerBaseEngine.formatInBase(a, NumberBase.HEX, BitWidth.QWORD_64))
        assertEquals(0x000F_000F_000F_000FL, ProgrammerBaseEngine.applyBinaryOp(a, b, BitwiseOp.AND, BitWidth.QWORD_64))
        assertEquals(0x0FFF_0FFF_0FFF_0FFFL, ProgrammerBaseEngine.applyBinaryOp(a, b, BitwiseOp.OR, BitWidth.QWORD_64))
        assertEquals(0x0FF0_0FF0_0FF0_0FF0L, ProgrammerBaseEngine.applyBinaryOp(a, b, BitwiseOp.XOR, BitWidth.QWORD_64))
        assertEquals(a.inv(), ProgrammerBaseEngine.applyUnaryNot(a, BitWidth.QWORD_64))
        assertEquals(a shl 4, ProgrammerBaseEngine.applyBinaryOp(a, 4L, BitwiseOp.SHL, BitWidth.QWORD_64))
    }

    // ------------------------------------------------------------
    // 4. Security & Crash Resilience
    // ------------------------------------------------------------

    @Test
    fun malformedInputsAnd500CharOverflow_neverThrowUnhandledExceptions() {
        val malformedInputs = listOf(
            "1/0",
            "",
            "   ",
            "5+×",
            "5+",
            "×5",
            "((1+2",
            "1+2)",
            "()",
            "1..2 + 3",
            "(".repeat(80) + "1" + ")".repeat(80),
            "1+".repeat(250) // 500 characters
        )

        for (bad in malformedInputs) {
            val res = ExpressionParser.evaluate(bad)
            assertFalse("Expected Error for '$bad'", res is EvaluationResult.Success)
        }
    }
}
