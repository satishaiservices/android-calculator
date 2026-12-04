package `in`.satishyadav.ganakayantram.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionParserTest {

    @Test
    fun exactDecimalArithmetic_avoidsBinaryFloatDrift() {
        val result = ExpressionParser.evaluate("0.1 + 0.2")
        assertTrue(result is EvaluationResult.Success)
        assertEquals("0.3", (result as EvaluationResult.Success).formatted)
    }

    @Test
    fun operatorPrecedenceAndExponentiation_areMathematicallyCorrect() {
        val r1 = ExpressionParser.evaluate("2 + 3 × 4") as EvaluationResult.Success
        assertEquals("14", r1.formatted)

        val r2 = ExpressionParser.evaluate("−5^2") as EvaluationResult.Success
        assertEquals("-25", r2.formatted)

        val r3 = ExpressionParser.evaluate("(−5)^2") as EvaluationResult.Success
        assertEquals("25", r3.formatted)

        val r4 = ExpressionParser.evaluate("2^3^2") as EvaluationResult.Success
        assertEquals("512", r4.formatted)
    }

    @Test
    fun implicitMultiplicationAndScientificFunctions_evaluateCleanly() {
        val r1 = ExpressionParser.evaluate("2(3 + 4)") as EvaluationResult.Success
        assertEquals("14", r1.formatted)

        val r2 = ExpressionParser.evaluate("sin(30)", AngleUnit.DEG) as EvaluationResult.Success
        assertEquals("0.5", r2.formatted)

        val r3 = ExpressionParser.evaluate("cos(90)", AngleUnit.DEG) as EvaluationResult.Success
        assertEquals("0", r3.formatted)

        val r4 = ExpressionParser.evaluate("√(81) + 5!") as EvaluationResult.Success
        assertEquals("129", r4.formatted)

        val r5 = ExpressionParser.evaluate("200 × 15%") as EvaluationResult.Success
        assertEquals("30", r5.formatted)
    }

    @Test
    fun divisionByZero_returnsCleanError() {
        val result = ExpressionParser.evaluate("42 ÷ 0")
        assertTrue(result is EvaluationResult.Error)
        assertEquals("Division by zero", (result as EvaluationResult.Error).message)
    }

    @Test
    fun inputLengthCap_rejectsExpressionsOver256Chars() {
        val valid256 = "1+".repeat(127) + "10"
        assertEquals(256, valid256.length)
        assertTrue(ExpressionParser.evaluate(valid256) is EvaluationResult.Success)

        val overLimit257 = "1+".repeat(128) + "1"
        assertEquals(257, overLimit257.length)
        val rejected = ExpressionParser.evaluate(overLimit257)
        assertTrue(rejected is EvaluationResult.Error)
    }

    @Test
    fun recursionDepthGuard_preventsStackOverflowOnDeepNesting() {
        val depth = 70
        val deeplyNested = "(".repeat(depth) + "1" + ")".repeat(depth)
        val result = ExpressionParser.evaluate(deeplyNested)
        assertTrue(result is EvaluationResult.Error)
    }

    @Test
    fun exponentAndFactorialBounds_rejectAbusiveInputs() {
        assertTrue(ExpressionParser.evaluate("2^999999") is EvaluationResult.Error)
        assertTrue(ExpressionParser.evaluate("999!") is EvaluationResult.Error)
    }

    @Test
    fun preview_returnsNullForPlainNumberAndValueForExpression() {
        assertNull(ExpressionParser.evaluatePreview("42"))
        assertEquals("7", ExpressionParser.evaluatePreview("3+4"))
    }
}
