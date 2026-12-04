package `in`.satishyadav.ganakayantram.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.math.PI
import kotlin.math.abs

class ScientificEnginesTest {

    @Test
    fun scientificFunctions_hyperbolicGradiansCombinatoricsAndRoots_work() {
        // Gradians: sin(100 GRA) == 1
        val gra = ExpressionParser.evaluate("sin(100)", AngleUnit.GRA) as EvaluationResult.Success
        assertEquals("1", gra.formatted)

        // Hyperbolic: cosh(0) == 1, sinh(0) == 0
        val hyp = ExpressionParser.evaluate("cosh(0) + sinh(0)") as EvaluationResult.Success
        assertEquals("1", hyp.formatted)

        // Combinatorics: 5P2 == 20, 5C2 == 10
        val perm = ExpressionParser.evaluate("5P2 + 5C2") as EvaluationResult.Success
        assertEquals("30", perm.formatted)

        // Cube root & nth root: ∛(27) + 4ˣ√16 == 5
        val roots = ExpressionParser.evaluate("∛(27) + 4ˣ√16") as EvaluationResult.Success
        assertEquals("5", roots.formatted)
    }

    @Test
    fun fractionsAndDmsLiteralsAndFormatting_work() {
        // Mixed fraction literal 1⌟1⌟2 + 1⌟4 == 1.75 -> improper 7/4, mixed 1 3/4
        val res = ExpressionParser.evaluate("1⌟1⌟2 + 1⌟4") as EvaluationResult.Success
        assertEquals("1.75", res.formatted)
        assertEquals("7/4", NumberFormatter.toFractionString(res.rawDecimal.toDouble(), FractionMode.IMPROPER))
        assertEquals("1 3/4", NumberFormatter.toFractionString(res.rawDecimal.toDouble(), FractionMode.MIXED))

        // DMS literal 12°30'36" == 12.51
        val dmsEval = ExpressionParser.evaluate("12°30'36\"") as EvaluationResult.Success
        assertEquals("12.51", dmsEval.formatted)
        assertEquals("12°30'36\"", NumberFormatter.toDmsString(12.51))
    }

    @Test
    fun complexMode_rectangularPolarAndFunctions_work() {
        val ctx = EvalContext(angleUnit = AngleUnit.DEG, complexMode = true)
        val prod = ExpressionParser.evaluate("(3 + 4i) × (1 − 2i)", ctx) as EvaluationResult.Success
        assertEquals("11 − 2i", prod.formatted)

        val polar = ExpressionParser.evaluate("2∠90", ctx) as EvaluationResult.Success
        assertEquals("2i", polar.formatted)

        val conj = ExpressionParser.evaluate("conjg(3 + 4i)", ctx) as EvaluationResult.Success
        assertEquals("3 − 4i", conj.formatted)

        val arg = ExpressionParser.evaluate("arg(1 + i)", ctx) as EvaluationResult.Success
        assertEquals("45", arg.formatted)
    }

    @Test
    fun polAndRecConversions_produceExactCoordinates() {
        val pol = ExpressionParser.evaluate("Pol(3, 4)", AngleUnit.DEG) as EvaluationResult.Success
        assertNotNull(pol.coordinatePair)
        assertEquals(5.0, pol.coordinatePair!!.first, 1e-9)

        val rec = ExpressionParser.evaluate("Rec(2, 60)", AngleUnit.DEG) as EvaluationResult.Success
        assertNotNull(rec.coordinatePair)
        assertEquals(1.0, rec.coordinatePair!!.first, 1e-9)
        assertEquals(kotlin.math.sqrt(3.0), rec.coordinatePair!!.second, 1e-9)
    }

    @Test
    fun equationSolver_handlesLinearQuadraticAndCubic() {
        val lin2 = EquationSolver.solveLinear2(2.0, 1.0, 5.0, 1.0, -1.0, 1.0) as EqnSolution.Linear2
        assertEquals(2.0, lin2.x, 1e-9)
        assertEquals(1.0, lin2.y, 1e-9)

        val lin3 = EquationSolver.solveLinear3(
            arrayOf(
                doubleArrayOf(1.0, 1.0, 1.0),
                doubleArrayOf(0.0, 2.0, 5.0),
                doubleArrayOf(2.0, 5.0, -1.0)
            ),
            doubleArrayOf(6.0, -4.0, 27.0)
        ) as EqnSolution.Linear3
        assertEquals(5.0, lin3.x, 1e-9)
        assertEquals(3.0, lin3.y, 1e-9)
        assertEquals(-2.0, lin3.z, 1e-9)

        val quadComplex = EquationSolver.solveQuadratic(1.0, 0.0, 4.0) as EqnSolution.PolynomialRoots
        assertEquals(2, quadComplex.roots.size)
        assertEquals(0.0, quadComplex.roots[0].re, 1e-9)
        assertEquals(2.0, abs(quadComplex.roots[0].im), 1e-9)

        val cubic = EquationSolver.solveCubic(1.0, -6.0, 11.0, -6.0) as EqnSolution.PolynomialRoots
        val realParts = cubic.roots.map { it.re }.sorted()
        assertEquals(1.0, realParts[0], 1e-7)
        assertEquals(2.0, realParts[1], 1e-7)
        assertEquals(3.0, realParts[2], 1e-7)
    }

    @Test
    fun matrixAndVectorOperations_workCorrectly() {
        val m = MatrixData(2, 2, listOf(4.0, 7.0, 2.0, 6.0))
        assertEquals(10.0, m.determinant(), 1e-9)
        val inv = m.inverse()
        val prod = m * inv
        assertEquals(1.0, prod[0, 0], 1e-9)
        assertEquals(0.0, prod[0, 1], 1e-9)
        assertEquals(0.0, prod[1, 0], 1e-9)
        assertEquals(1.0, prod[1, 1], 1e-9)

        val v1 = Vector3(1.0, 0.0, 0.0)
        val v2 = Vector3(0.0, 1.0, 0.0)
        assertEquals(0.0, v1.dot(v2), 1e-9)
        assertEquals(Vector3(0.0, 0.0, 1.0), v1.cross(v2))
        assertEquals(90.0, v1.angleBetween(v2, AngleUnit.DEG), 1e-9)
    }

    @Test
    fun statisticsAndRegression_computeExactValues() {
        val pts = listOf(StatPoint(1.0, 3.0), StatPoint(2.0, 5.0), StatPoint(3.0, 7.0))
        val sd = StatisticsEngine.computeSingleVar(pts)!!
        assertEquals(3, sd.n)
        assertEquals(2.0, sd.meanX, 1e-9)

        val reg = StatisticsEngine.computeRegression(pts, RegType.LINEAR)!!
        assertEquals(1.0, reg.a, 1e-9)
        assertEquals(2.0, reg.b, 1e-9)
        assertEquals(1.0, reg.r!!, 1e-9)
    }

    @Test
    fun calculusIntegrationDerivativeAndSolve_work() {
        val integral = ExpressionParser.evaluate("∫(X^2, 0, 3)") as EvaluationResult.Success
        assertEquals(9.0, integral.rawDecimal.toDouble(), 1e-5)

        val deriv = ExpressionParser.evaluate("ddx(X^3, 2)") as EvaluationResult.Success
        assertEquals(12.0, deriv.rawDecimal.toDouble(), 1e-5)

        val root = CalculusEngine.solveNewtonRaphson(1.5) { x -> x * x - 4.0 }
        assertEquals(2.0, root, 1e-7)
    }

    @Test
    fun constantsTableHasAll40ConstantsAndFinanceCalculationsAreAccurate() {
        assertEquals(40, ScientificConstants.constants.size)
        assertTrue(ScientificConstants.conversions.isNotEmpty())

        // GST +18% on 1000 = 1180 (CGST 90, SGST 90)
        val gstAdd = IndiaFinanceEngine.calculateGst(BigDecimal("1000"), 18, isAddGst = true)
        assertEquals(BigDecimal("1000.00"), gstAdd.baseAmount)
        assertEquals(BigDecimal("90.00"), gstAdd.cgst)
        assertEquals(BigDecimal("90.00"), gstAdd.sgst)
        assertEquals(BigDecimal("1180.00"), gstAdd.totalAmount)

        // Reverse GST -18% on 1180 = base 1000
        val gstRemove = IndiaFinanceEngine.calculateGst(BigDecimal("1180"), 18, isAddGst = false)
        assertEquals(BigDecimal("1000.00"), gstRemove.baseAmount)
        assertEquals(BigDecimal("180.00"), gstRemove.igst)

        // EMI check: 100,000 at 12% p.a. for 12 months -> ~8884.88
        val emi = IndiaFinanceEngine.calculateEmi(BigDecimal("100000"), BigDecimal("12"), 12)
        assertEquals(BigDecimal("8884.88"), emi.monthlyEmi)

        // Discount & Margin
        val dm = IndiaFinanceEngine.calculateDiscountAndMargin(
            originalPrice = BigDecimal("1000"),
            discountPercent = BigDecimal("20"),
            costPrice = BigDecimal("600")
        )
        assertEquals(BigDecimal("800.00"), dm.finalPrice)
        assertEquals(BigDecimal("200.00"), dm.profitAmount)
        assertEquals(BigDecimal("25.00"), dm.marginPercent)
    }
}
