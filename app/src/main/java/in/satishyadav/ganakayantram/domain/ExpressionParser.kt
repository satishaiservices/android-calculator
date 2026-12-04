package `in`.satishyadav.ganakayantram.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit {
    DEG,
    RAD
}

sealed interface EvaluationResult {
    data class Success(val formatted: String, val rawDecimal: BigDecimal) : EvaluationResult
    data class Error(val message: String) : EvaluationResult
}

/**
 * Hardened recursive-descent mathematical expression parser and evaluator.
 *
 * Security & stability guardrails:
 * - Enforces [MAX_EXPRESSION_LENGTH] (256 chars) to prevent large-input CPU/memory abuse.
 * - Enforces [MAX_RECURSION_DEPTH] (64 frames) to prevent stack-overflow DoS on deeply nested expressions.
 * - Bounds exponentiation and factorial arguments to prevent algorithmic hang or memory exhaustion.
 */
object ExpressionParser {

    const val MAX_EXPRESSION_LENGTH = 256
    const val MAX_RECURSION_DEPTH = 64
    private const val MAX_FACTORIAL_INPUT = 170
    private const val MAX_EXPONENT_ABS = 1000.0

    private val HIGH_PRECISION = MathContext(20, RoundingMode.HALF_UP)
    private val DISPLAY_PRECISION = MathContext(12, RoundingMode.HALF_UP)

    private class ParserException(message: String) : RuntimeException(message)

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Identifier(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object LeftParen : Token
        data object RightParen : Token
    }

    fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): EvaluationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult.Error("Empty expression")
        }
        if (trimmed.length > MAX_EXPRESSION_LENGTH) {
            return EvaluationResult.Error("Max length ($MAX_EXPRESSION_LENGTH chars) exceeded")
        }

        return try {
            val tokens = tokenize(trimmed)
            if (tokens.isEmpty()) {
                return EvaluationResult.Error("Empty expression")
            }
            val parser = RecursiveDescentEvaluator(tokens, angleUnit)
            val result = parser.parse()
            val sanitized = sanitizeNumber(result)
            EvaluationResult.Success(
                formatted = formatForDisplay(sanitized),
                rawDecimal = sanitized
            )
        } catch (e: ParserException) {
            EvaluationResult.Error(e.message ?: "Invalid expression")
        } catch (_: ArithmeticException) {
            EvaluationResult.Error("Math error")
        } catch (_: StackOverflowError) {
            EvaluationResult.Error("Expression too complex")
        }
    }

    /**
     * Returns a live preview result only when the expression contains at least one
     * operator, function, or constant and evaluates cleanly without errors.
     */
    fun evaluatePreview(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): String? {
        val trimmed = expression.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_EXPRESSION_LENGTH) return null
        val tokens = try {
            tokenize(trimmed)
        } catch (_: ParserException) {
            return null
        }
        val hasOperation = tokens.any {
            it is Token.Operator || it is Token.Identifier
        }
        if (!hasOperation) return null

        return when (val eval = evaluate(trimmed, angleUnit)) {
            is EvaluationResult.Success -> eval.formatted
            is EvaluationResult.Error -> null
        }
    }

    private fun tokenize(input: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = if (ch == '.') 1 else 0
                    i++
                    while (i < n) {
                        val c = input[i]
                        if (c.isDigit()) {
                            i++
                        } else if (c == '.') {
                            dotCount++
                            if (dotCount > 1) throw ParserException("Invalid decimal number")
                            i++
                        } else if ((c == 'E' || c == 'e') && i + 1 < n &&
                            (input[i + 1].isDigit() || input[i + 1] == '+' || input[i + 1] == '-')
                        ) {
                            i++
                            if (input[i] == '+' || input[i] == '-') i++
                            val expStart = i
                            while (i < n && input[i].isDigit()) i++
                            if (i == expStart) throw ParserException("Invalid exponent")
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i)
                    if (numStr == ".") throw ParserException("Invalid number")
                    val bd = numStr.toBigDecimalOrNull()
                        ?: throw ParserException("Invalid number")
                    raw.add(Token.Number(bd))
                }
                ch == 'π' -> {
                    raw.add(Token.Identifier("pi"))
                    i++
                }
                ch == '√' -> {
                    raw.add(Token.Identifier("sqrt"))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < n && input[i].isLetter()) i++
                    raw.add(Token.Identifier(input.substring(start, i).lowercase()))
                }
                ch == '(' -> {
                    raw.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    raw.add(Token.RightParen)
                    i++
                }
                ch == '+' || ch == '-' || ch == '−' || ch == '*' || ch == '×' ||
                    ch == '/' || ch == '÷' || ch == '^' || ch == '%' || ch == '!' -> {
                    val normalized = when (ch) {
                        '−' -> '-'
                        '×' -> '*'
                        '÷' -> '/'
                        else -> ch
                    }
                    raw.add(Token.Operator(normalized))
                    i++
                }
                ch == ',' -> {
                    // Ignore grouping commas if pasted
                    i++
                }
                else -> throw ParserException("Unsupported character: $ch")
            }
        }

        return insertImplicitMultiplication(raw)
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = ArrayList<Token>(tokens.size + 4)
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.RightParen ||
                    (prev is Token.Operator && (prev.symbol == '%' || prev.symbol == '!')) ||
                    (prev is Token.Identifier && isConstant(prev.name))
                val currStartsValue = current is Token.Number ||
                    current is Token.LeftParen ||
                    current is Token.Identifier
                if (prevEndsValue && currStartsValue) {
                    out.add(Token.Operator('*'))
                }
            }
            out.add(current)
        }
        return out
    }

    private fun isConstant(name: String): Boolean = name == "pi" || name == "e"

    private class RecursiveDescentEvaluator(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit
    ) {
        private var pos = 0

        fun parse(): BigDecimal {
            val value = parseExpression(depth = 0)
            if (pos < tokens.size) {
                throw ParserException("Unexpected syntax")
            }
            return value
        }

        private fun checkDepth(depth: Int) {
            if (depth > MAX_RECURSION_DEPTH) {
                throw ParserException("Max nesting depth ($MAX_RECURSION_DEPTH) exceeded")
            }
        }

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        private fun parseExpression(depth: Int): BigDecimal {
            checkDepth(depth)
            var left = parseTerm(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm(depth + 1)
                    left = if (op == '+') {
                        left.add(right, HIGH_PRECISION)
                    } else {
                        left.subtract(right, HIGH_PRECISION)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(depth: Int): BigDecimal {
            checkDepth(depth)
            var left = parsePower(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parsePower(depth + 1)
                    left = if (op == '*') {
                        left.multiply(right, HIGH_PRECISION)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ParserException("Division by zero")
                        }
                        left.divide(right, HIGH_PRECISION)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parsePower(depth: Int): BigDecimal {
            checkDepth(depth)
            val base = parsePostfix(depth + 1)
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '^') {
                consume()
                // Right-associative power; allows signed exponents like 2^-3
                val exponent = parseUnary(depth + 1)
                return computePower(base, exponent)
            }
            return base
        }

        private fun parseUnary(depth: Int): BigDecimal {
            checkDepth(depth)
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '+' || op == '-') {
                consume()
                val operand = parseUnary(depth + 1)
                return if (op == '-') operand.negate() else operand
            }
            return parsePower(depth + 1)
        }

        private fun parsePostfix(depth: Int): BigDecimal {
            checkDepth(depth)
            var value = parsePrimary(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                when (op) {
                    '%' -> {
                        consume()
                        value = value.divide(BigDecimal(100), HIGH_PRECISION)
                    }
                    '!' -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(depth: Int): BigDecimal {
            checkDepth(depth)
            val token = peek() ?: throw ParserException("Incomplete expression")

            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                Token.LeftParen -> {
                    consume()
                    val inner = parseExpression(depth + 1)
                    if (peek() != Token.RightParen) {
                        throw ParserException("Missing closing parenthesis")
                    }
                    consume()
                    inner
                }
                is Token.Identifier -> {
                    consume()
                    when (token.name) {
                        "pi" -> BigDecimal(Math.PI, HIGH_PRECISION)
                        "e" -> BigDecimal(Math.E, HIGH_PRECISION)
                        else -> {
                            val arg = if (peek() == Token.LeftParen) {
                                consume()
                                val inner = parseExpression(depth + 1)
                                if (peek() != Token.RightParen) {
                                    throw ParserException("Missing closing parenthesis")
                                }
                                consume()
                                inner
                            } else {
                                parseUnary(depth + 1)
                            }
                            applyFunction(token.name, arg)
                        }
                    }
                }
                else -> throw ParserException("Unexpected syntax")
            }
        }

        private fun applyFunction(name: String, arg: BigDecimal): BigDecimal {
            val d = arg.toDouble()
            if (!d.isFinite()) throw ParserException("Value out of range")

            val resultDouble = when (name) {
                "sqrt" -> {
                    if (d < 0.0) throw ParserException("Negative square root")
                    sqrt(d)
                }
                "abs" -> return arg.abs()
                "ln" -> {
                    if (d <= 0.0) throw ParserException("Domain error")
                    ln(d)
                }
                "log" -> {
                    if (d <= 0.0) throw ParserException("Domain error")
                    log10(d)
                }
                "sin" -> {
                    val rad = toRadiansIfNeeded(d)
                    snapTrigZero(sin(rad))
                }
                "cos" -> {
                    val rad = toRadiansIfNeeded(d)
                    snapTrigZero(cos(rad))
                }
                "tan" -> {
                    val rad = toRadiansIfNeeded(d)
                    val c = snapTrigZero(cos(rad))
                    if (c == 0.0) throw ParserException("Undefined tan")
                    snapTrigZero(tan(rad))
                }
                "asin" -> {
                    if (d < -1.0 || d > 1.0) throw ParserException("Domain error")
                    fromRadiansIfNeeded(asin(d))
                }
                "acos" -> {
                    if (d < -1.0 || d > 1.0) throw ParserException("Domain error")
                    fromRadiansIfNeeded(acos(d))
                }
                "atan" -> fromRadiansIfNeeded(atan(d))
                else -> throw ParserException("Unknown function: $name")
            }

            if (!resultDouble.isFinite()) throw ParserException("Value out of range")
            return BigDecimal(resultDouble, DISPLAY_PRECISION)
        }

        private fun toRadiansIfNeeded(value: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toRadians(value) else value

        private fun fromRadiansIfNeeded(rad: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toDegrees(rad) else rad

        private fun snapTrigZero(value: Double): Double =
            if (abs(value) < 1e-12) 0.0 else value

        private fun computePower(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            val expDouble = exponent.toDouble()
            if (!expDouble.isFinite() || abs(expDouble) > MAX_EXPONENT_ABS) {
                throw ParserException("Exponent out of range")
            }

            // Use exact BigDecimal power for small integer exponents
            val isExactInt = try {
                exponent.stripTrailingZeros().scale() <= 0
            } catch (_: ArithmeticException) {
                false
            }
            if (isExactInt) {
                val expInt = exponent.toInt()
                if (expInt in -200..200) {
                    if (base.compareTo(BigDecimal.ZERO) == 0 && expInt < 0) {
                        throw ParserException("Division by zero")
                    }
                    return base.pow(expInt, HIGH_PRECISION)
                }
            }

            val baseDouble = base.toDouble()
            if (baseDouble < 0.0 && !isExactInt) {
                throw ParserException("Complex result")
            }
            if (baseDouble == 0.0 && expDouble < 0.0) {
                throw ParserException("Division by zero")
            }
            val result = baseDouble.pow(expDouble)
            if (!result.isFinite()) throw ParserException("Value out of range")
            return BigDecimal(result, DISPLAY_PRECISION)
        }

        private fun computeFactorial(value: BigDecimal): BigDecimal {
            val d = value.toDouble()
            if (!d.isFinite() || d < 0.0 || d > MAX_FACTORIAL_INPUT) {
                throw ParserException("Factorial range: 0..$MAX_FACTORIAL_INPUT")
            }
            val rounded = d.roundToLong()
            if (abs(d - rounded) > 1e-9) {
                throw ParserException("Factorial requires whole number")
            }
            var acc = BigDecimal.ONE
            for (i in 2..rounded.toInt()) {
                acc = acc.multiply(BigDecimal(i), HIGH_PRECISION)
            }
            return acc
        }
    }

    private fun sanitizeNumber(value: BigDecimal): BigDecimal {
        val rounded = value.round(DISPLAY_PRECISION)
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            rounded.stripTrailingZeros()
        }
    }

    fun formatForDisplay(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }
        val plain = normalized.toPlainString()
        return if (plain.length > 16 || (normalized.abs() > BigDecimal.ZERO && normalized.abs() < BigDecimal("0.000001"))) {
            normalized.round(MathContext(10, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toString()
        } else {
            plain
        }
    }
}
