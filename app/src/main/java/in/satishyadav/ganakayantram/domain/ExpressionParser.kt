package `in`.satishyadav.ganakayantram.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh
import kotlin.random.Random

sealed interface EvaluationResult {
    data class Success(
        val formatted: String,
        val rawDecimal: BigDecimal,
        val complexValue: Complex? = null,
        val coordinatePair: Pair<Double, Double>? = null,
        val isPolarCoordinate: Boolean = false
    ) : EvaluationResult

    data class Error(val message: String) : EvaluationResult
}

data class EvalContext(
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val displayFormat: DisplayFormat = DisplayFormat.NORM,
    val complexMode: Boolean = false,
    val ans: BigDecimal = BigDecimal.ZERO,
    val ansComplex: Complex = Complex.ZERO,
    val variables: Map<String, BigDecimal> = emptyMap(),
    val polarComplexOutput: Boolean = false
)

/**
 * Hardened recursive-descent mathematical expression parser and evaluator.
 *
 * Security & stability guardrails:
 * - Enforces [MAX_EXPRESSION_LENGTH] (256 chars) to prevent large-input CPU/memory abuse.
 * - Enforces [MAX_RECURSION_DEPTH] (64 frames) to prevent stack-overflow DoS on deeply nested expressions.
 * - Bounds exponentiation, combinatorics, and factorial inputs to prevent algorithmic hang or memory exhaustion.
 */
object ExpressionParser {

    const val MAX_EXPRESSION_LENGTH = 256
    const val MAX_RECURSION_DEPTH = 64
    private const val MAX_FACTORIAL_INPUT = 170
    private const val MAX_EXPONENT_ABS = 1000.0

    private val HIGH_PRECISION = MathContext(24, RoundingMode.HALF_UP)
    private val DISPLAY_PRECISION = MathContext(16, RoundingMode.HALF_UP)
    private val DOUBLE_PRECISION = MathContext(12, RoundingMode.HALF_UP)

    private val VARIABLE_NAMES = setOf("A", "B", "C", "D", "E", "F", "X", "Y", "M")
    private val FUNCTION_NAMES = setOf(
        "sin", "cos", "tan", "asin", "acos", "atan",
        "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
        "ln", "log", "sqrt", "cbrt", "abs",
        "arg", "conjg", "rep", "imp",
        "npr", "ncr", "pol", "rec", "root",
        "int", "ddx"
    )

    private class ParserException(message: String) : RuntimeException(message)

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Identifier(val name: String) : Token
        data class Variable(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object Comma : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object ImaginaryI : Token
    }

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG
    ): EvaluationResult = evaluate(expression, EvalContext(angleUnit = angleUnit))

    fun evaluate(
        expression: String,
        context: EvalContext
    ): EvaluationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult.Error("Empty expression")
        }
        if (trimmed.length > MAX_EXPRESSION_LENGTH) {
            return EvaluationResult.Error("Max length ($MAX_EXPRESSION_LENGTH chars) exceeded")
        }

        return try {
            if (context.complexMode) {
                evaluateComplexInternal(trimmed, context)
            } else {
                evaluateRealInternal(trimmed, context)
            }
        } catch (e: ParserException) {
            EvaluationResult.Error(e.message ?: "Invalid expression")
        } catch (_: ArithmeticException) {
            EvaluationResult.Error("Math error")
        } catch (_: StackOverflowError) {
            EvaluationResult.Error("Expression too complex")
        }
    }

    fun evaluatePreview(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG
    ): String? = evaluatePreview(expression, EvalContext(angleUnit = angleUnit))

    fun evaluatePreview(
        expression: String,
        context: EvalContext
    ): String? {
        val trimmed = expression.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_EXPRESSION_LENGTH) return null
        if (trimmed.contains("Ran#", ignoreCase = true) ||
            trimmed.contains("∫(") ||
            trimmed.contains("ddx(", ignoreCase = true)
        ) {
            return null
        }

        val tokens = try {
            tokenize(trimmed)
        } catch (_: ParserException) {
            return null
        }
        val hasOperation = tokens.any {
            it is Token.Operator || it is Token.Identifier || it is Token.Variable || it is Token.ImaginaryI
        }
        if (!hasOperation) return null

        return when (val eval = evaluate(trimmed, context)) {
            is EvaluationResult.Success -> eval.formatted
            is EvaluationResult.Error -> null
        }
    }

    fun extractVariables(expression: String): List<String> {
        val tokens = try {
            tokenize(expression)
        } catch (_: ParserException) {
            return emptyList()
        }
        return tokens.filterIsInstance<Token.Variable>()
            .map { it.name }
            .filter { it in VARIABLE_NAMES }
            .distinct()
    }

    private fun evaluateRealInternal(trimmed: String, context: EvalContext): EvaluationResult {
        val tokens = tokenize(trimmed)
        if (tokens.isEmpty()) return EvaluationResult.Error("Empty expression")
        if (tokens.any { it is Token.ImaginaryI }) {
            return evaluateComplexInternal(trimmed, context.copy(complexMode = true))
        }

        val parser = RealEvaluator(tokens, context)
        val outcome = parser.parse()
        if (outcome.coordPair != null) {
            val (first, second) = outcome.coordPair
            val label = if (outcome.isPolar) {
                "r=${NumberFormatter.formatDouble(first, context.displayFormat)}, θ=${NumberFormatter.formatDouble(second, context.displayFormat)}"
            } else {
                "x=${NumberFormatter.formatDouble(first, context.displayFormat)}, y=${NumberFormatter.formatDouble(second, context.displayFormat)}"
            }
            val bd = BigDecimal(first, DISPLAY_PRECISION)
            return EvaluationResult.Success(
                formatted = label,
                rawDecimal = sanitizeNumber(bd),
                coordinatePair = outcome.coordPair,
                isPolarCoordinate = outcome.isPolar
            )
        }

        val sanitized = sanitizeNumber(outcome.value)
        return EvaluationResult.Success(
            formatted = NumberFormatter.formatScalar(sanitized, context.displayFormat),
            rawDecimal = sanitized
        )
    }

    private fun evaluateComplexInternal(trimmed: String, context: EvalContext): EvaluationResult {
        val tokens = tokenize(trimmed)
        if (tokens.isEmpty()) return EvaluationResult.Error("Empty expression")
        val parser = ComplexEvaluator(tokens, context)
        val c = parser.parse()
        if (!c.re.isFinite() || !c.im.isFinite()) {
            return EvaluationResult.Error("Math error")
        }
        val formatted = NumberFormatter.formatComplex(
            c = c,
            polar = context.polarComplexOutput,
            angleUnit = context.angleUnit,
            displayFormat = context.displayFormat
        )
        val mag = BigDecimal(c.re, DISPLAY_PRECISION)
        return EvaluationResult.Success(
            formatted = formatted,
            rawDecimal = sanitizeNumber(mag),
            complexValue = c
        )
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
                    val numStart = i
                    val token = readNumberOrDmsOrFraction(input, numStart)
                    raw.add(token.first)
                    i = token.second
                }
                ch == 'π' -> {
                    raw.add(Token.Identifier("pi"))
                    i++
                }
                ch == '√' -> {
                    raw.add(Token.Identifier("sqrt"))
                    i++
                }
                ch == '∛' -> {
                    raw.add(Token.Identifier("cbrt"))
                    i++
                }
                ch == '∫' -> {
                    raw.add(Token.Identifier("int"))
                    i++
                }
                ch == '∠' -> {
                    raw.add(Token.Operator('∠'))
                    i++
                }
                input.startsWith("\uD835\uDC0F", i) -> {
                    raw.add(Token.Operator('P'))
                    i += 2
                }
                input.startsWith("\uD835\uDC02", i) -> {
                    raw.add(Token.Operator('C'))
                    i += 2
                }
                ch == 'ⁿ' && i + 1 < n && input[i + 1] == '√' -> {
                    raw.add(Token.Operator('R'))
                    i += 2
                }
                ch == 'ˣ' && i + 1 < n && input[i + 1] == '√' -> {
                    raw.add(Token.Operator('R'))
                    i += 2
                }
                ch == ',' -> {
                    raw.add(Token.Comma)
                    i++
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
                ch.isLetter() -> {
                    val start = i
                    while (i < n && (input[i].isLetter() || input[i] == '#')) i++
                    val word = input.substring(start, i)
                    val lower = word.lowercase()
                    when {
                        word == "i" -> raw.add(Token.ImaginaryI)
                        word == "e" -> raw.add(Token.Identifier("e"))
                        lower == "pi" -> raw.add(Token.Identifier("pi"))
                        lower == "ans" -> raw.add(Token.Variable("ANS"))
                        lower == "ran#" || lower == "ran" -> raw.add(Token.Identifier("ran"))
                        word == "C" && isPrecededByValue(raw) && isFollowedByDigitOrParen(input, i) -> {
                            raw.add(Token.Operator('C'))
                        }
                        word.length == 1 && word in VARIABLE_NAMES -> raw.add(Token.Variable(word))
                        word == "x" -> raw.add(Token.Variable("X"))
                        word == "y" -> raw.add(Token.Variable("Y"))
                        lower in FUNCTION_NAMES -> raw.add(Token.Identifier(lower))
                        word == "P" -> raw.add(Token.Operator('P'))
                        word == "C" -> raw.add(Token.Operator('C'))
                        else -> throw ParserException("Unknown symbol: $word")
                    }
                }
                else -> throw ParserException("Unsupported character: $ch")
            }
        }

        return insertImplicitMultiplication(raw)
    }

    private fun readNumberOrDmsOrFraction(input: String, startIndex: Int): Pair<Token, Int> {
        val n = input.length
        fun readPlainDecimal(from: Int): Pair<BigDecimal, Int> {
            var i = from
            var dotCount = 0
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
            val numStr = input.substring(from, i)
            if (numStr == ".") throw ParserException("Invalid number")
            val bd = numStr.toBigDecimalOrNull() ?: throw ParserException("Invalid number")
            return bd to i
        }

        val (firstNum, afterFirst) = readPlainDecimal(startIndex)
        var i = afterFirst

        // Mixed or simple fraction literal: a⌟b or a⌟b⌟c
        if (i < n && input[i] == '⌟') {
            i++
            if (i >= n || (!input[i].isDigit() && input[i] != '.')) {
                throw ParserException("Invalid fraction")
            }
            val (secondNum, afterSecond) = readPlainDecimal(i)
            i = afterSecond
            if (i < n && input[i] == '⌟') {
                i++
                if (i >= n || (!input[i].isDigit() && input[i] != '.')) {
                    throw ParserException("Invalid mixed fraction")
                }
                val (thirdNum, afterThird) = readPlainDecimal(i)
                i = afterThird
                if (thirdNum.compareTo(BigDecimal.ZERO) == 0) throw ParserException("Division by zero")
                val frac = secondNum.divide(thirdNum, HIGH_PRECISION)
                return Token.Number(firstNum.add(frac, HIGH_PRECISION)) to i
            } else {
                if (secondNum.compareTo(BigDecimal.ZERO) == 0) throw ParserException("Division by zero")
                return Token.Number(firstNum.divide(secondNum, HIGH_PRECISION)) to i
            }
        }

        // Sexagesimal DMS literal: d°m's"
        if (i < n && input[i] == '°') {
            i++
            var minutes = BigDecimal.ZERO
            var seconds = BigDecimal.ZERO
            if (i < n && (input[i].isDigit() || input[i] == '.')) {
                val (mVal, afterM) = readPlainDecimal(i)
                minutes = mVal
                i = afterM
                if (i < n && (input[i] == '\'' || input[i] == '′')) i++
                if (i < n && (input[i].isDigit() || input[i] == '.')) {
                    val (sVal, afterS) = readPlainDecimal(i)
                    seconds = sVal
                    i = afterS
                    if (i < n && (input[i] == '"' || input[i] == '″')) i++
                }
            }
            val total = firstNum
                .add(minutes.divide(BigDecimal(60), HIGH_PRECISION), HIGH_PRECISION)
                .add(seconds.divide(BigDecimal(3600), HIGH_PRECISION), HIGH_PRECISION)
            return Token.Number(total) to i
        }

        return Token.Number(firstNum) to i
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = ArrayList<Token>(tokens.size + 4)
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.Variable ||
                    prev is Token.ImaginaryI ||
                    prev is Token.RightParen ||
                    (prev is Token.Operator && (prev.symbol == '%' || prev.symbol == '!')) ||
                    (prev is Token.Identifier && isConstant(prev.name))
                val currStartsValue = current is Token.Number ||
                    current is Token.Variable ||
                    current is Token.ImaginaryI ||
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

    private fun isPrecededByValue(tokens: List<Token>): Boolean {
        val prev = tokens.lastOrNull() ?: return false
        return prev is Token.Number || prev is Token.RightParen || prev is Token.Variable
    }

    private fun isFollowedByDigitOrParen(input: String, startIndex: Int): Boolean {
        var idx = startIndex
        while (idx < input.length && input[idx].isWhitespace()) idx++
        val next = input.getOrNull(idx) ?: return false
        return next.isDigit() || next == '('
    }

    private fun isConstant(name: String): Boolean = name == "pi" || name == "e" || name == "ran"

    private data class RealOutcome(
        val value: BigDecimal,
        val coordPair: Pair<Double, Double>? = null,
        val isPolar: Boolean = false
    )

    private class RealEvaluator(
        private val tokens: List<Token>,
        private val context: EvalContext
    ) {
        private var pos = 0

        fun parse(): RealOutcome {
            val firstToken = peek()
            if (firstToken is Token.Identifier && (firstToken.name == "pol" || firstToken.name == "rec")) {
                val isPol = firstToken.name == "pol"
                consume()
                val args = parseArgList(depth = 1, expectedMin = 2, expectedMax = 2)
                if (pos == tokens.size) {
                    val x = args[0].toDouble()
                    val y = args[1].toDouble()
                    val pair = if (isPol) {
                        val r = hypot(x, y)
                        val theta = Complex(x, y).arg(context.angleUnit)
                        r to theta
                    } else {
                        val c = Complex.fromPolar(x, y, context.angleUnit)
                        c.re to c.im
                    }
                    return RealOutcome(BigDecimal(pair.first, DISPLAY_PRECISION), pair, isPol)
                }
                // If used inside a larger expression, reset and parse normally
                pos = 0
            }

            val value = parseExpression(depth = 0)
            if (pos < tokens.size) {
                throw ParserException("Unexpected syntax")
            }
            return RealOutcome(value)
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
            var left = parseCombinatoricsOrRoot(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseCombinatoricsOrRoot(depth + 1)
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

        private fun parseCombinatoricsOrRoot(depth: Int): BigDecimal {
            checkDepth(depth)
            var left = parseUnary(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                when (op) {
                    'P' -> {
                        consume()
                        val right = parseUnary(depth + 1)
                        left = computePermComb(left, right, isCombination = false)
                    }
                    'C' -> {
                        consume()
                        val right = parseUnary(depth + 1)
                        left = computePermComb(left, right, isCombination = true)
                    }
                    'R' -> {
                        consume()
                        val right = parseUnary(depth + 1)
                        left = computeNthRoot(left, right)
                    }
                    else -> return left
                }
            }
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

        private fun parsePower(depth: Int): BigDecimal {
            checkDepth(depth)
            val base = parsePostfix(depth + 1)
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '^') {
                consume()
                val exponent = parseUnary(depth + 1)
                return computePower(base, exponent)
            }
            return base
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
                is Token.Variable -> {
                    consume()
                    if (token.name == "ANS") {
                        context.ans
                    } else {
                        context.variables[token.name] ?: BigDecimal.ZERO
                    }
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
                        "pi" -> BigDecimal(PI, HIGH_PRECISION)
                        "e" -> BigDecimal(Math.E, HIGH_PRECISION)
                        "ran" -> BigDecimal(Random.nextDouble(), DISPLAY_PRECISION)
                        "int" -> parseIntegral(depth + 1)
                        "ddx" -> parseDerivative(depth + 1)
                        "npr", "ncr", "pol", "rec", "root" -> {
                            val args = parseArgList(depth + 1, 2, 2)
                            when (token.name) {
                                "npr" -> computePermComb(args[0], args[1], isCombination = false)
                                "ncr" -> computePermComb(args[0], args[1], isCombination = true)
                                "root" -> computeNthRoot(args[0], args[1])
                                "pol" -> BigDecimal(hypot(args[0].toDouble(), args[1].toDouble()), DISPLAY_PRECISION)
                                else -> BigDecimal(Complex.fromPolar(args[0].toDouble(), args[1].toDouble(), context.angleUnit).re, DISPLAY_PRECISION)
                            }
                        }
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

        private fun parseArgList(depth: Int, expectedMin: Int, expectedMax: Int): List<BigDecimal> {
            checkDepth(depth)
            if (peek() != Token.LeftParen) throw ParserException("Expected '('")
            consume()
            val args = mutableListOf<BigDecimal>()
            args.add(parseExpression(depth + 1))
            while (peek() == Token.Comma) {
                consume()
                args.add(parseExpression(depth + 1))
            }
            if (peek() != Token.RightParen) throw ParserException("Expected ')'")
            consume()
            if (args.size !in expectedMin..expectedMax) {
                throw ParserException("Invalid argument count")
            }
            return args
        }

        private fun captureRawSubTokensUntilCommaOrParen(): List<Token> {
            val captured = mutableListOf<Token>()
            var parenBalance = 0
            while (pos < tokens.size) {
                val t = peek()!!
                if (parenBalance == 0 && (t == Token.Comma || t == Token.RightParen)) {
                    break
                }
                if (t == Token.LeftParen) parenBalance++
                if (t == Token.RightParen) parenBalance--
                captured.add(consume())
            }
            return captured
        }

        private fun parseIntegral(depth: Int): BigDecimal {
            checkDepth(depth)
            if (peek() != Token.LeftParen) throw ParserException("Expected '('")
            consume()
            val bodyTokens = captureRawSubTokensUntilCommaOrParen()
            if (bodyTokens.isEmpty() || peek() != Token.Comma) throw ParserException("Use ∫(expr, a, b)")
            consume()
            val a = parseExpression(depth + 1).toDouble()
            if (peek() != Token.Comma) throw ParserException("Use ∫(expr, a, b)")
            consume()
            val b = parseExpression(depth + 1).toDouble()
            if (peek() != Token.RightParen) throw ParserException("Expected ')'")
            consume()

            val result = CalculusEngine.integrateSimpson(a, b) { x ->
                val vars = context.variables.toMutableMap().apply { put("X", BigDecimal.valueOf(x)) }
                RealEvaluator(bodyTokens, context.copy(variables = vars)).parse().value.toDouble()
            }
            return BigDecimal(result, DISPLAY_PRECISION)
        }

        private fun parseDerivative(depth: Int): BigDecimal {
            checkDepth(depth)
            if (peek() != Token.LeftParen) throw ParserException("Expected '('")
            consume()
            val bodyTokens = captureRawSubTokensUntilCommaOrParen()
            if (bodyTokens.isEmpty() || peek() != Token.Comma) throw ParserException("Use ddx(expr, a)")
            consume()
            val point = parseExpression(depth + 1).toDouble()
            if (peek() != Token.RightParen) throw ParserException("Expected ')'")
            consume()

            val result = CalculusEngine.derivative(point) { x ->
                val vars = context.variables.toMutableMap().apply { put("X", BigDecimal.valueOf(x)) }
                RealEvaluator(bodyTokens, context.copy(variables = vars)).parse().value.toDouble()
            }
            return BigDecimal(result, DISPLAY_PRECISION)
        }

        private fun applyFunction(name: String, arg: BigDecimal): BigDecimal {
            val d = arg.toDouble()
            if (!d.isFinite()) throw ParserException("Value out of range")

            val resultDouble = when (name) {
                "sqrt" -> {
                    if (d < 0.0) throw ParserException("Negative square root")
                    sqrt(d)
                }
                "cbrt" -> cbrt(d)
                "abs" -> return arg.abs()
                "ln" -> {
                    if (d <= 0.0) throw ParserException("Domain error")
                    ln(d)
                }
                "log" -> {
                    if (d <= 0.0) throw ParserException("Domain error")
                    log10(d)
                }
                "sin" -> snapZero(sin(Complex.toRadians(d, context.angleUnit)))
                "cos" -> snapZero(cos(Complex.toRadians(d, context.angleUnit)))
                "tan" -> {
                    val rad = Complex.toRadians(d, context.angleUnit)
                    if (snapZero(cos(rad)) == 0.0) throw ParserException("Undefined tan")
                    snapZero(tan(rad))
                }
                "asin" -> {
                    if (d < -1.0 || d > 1.0) throw ParserException("Domain error")
                    Complex.fromRadians(asin(d), context.angleUnit)
                }
                "acos" -> {
                    if (d < -1.0 || d > 1.0) throw ParserException("Domain error")
                    Complex.fromRadians(acos(d), context.angleUnit)
                }
                "atan" -> Complex.fromRadians(atan(d), context.angleUnit)
                "sinh" -> sinh(d)
                "cosh" -> cosh(d)
                "tanh" -> tanh(d)
                "asinh" -> asinh(d)
                "acosh" -> {
                    if (d < 1.0) throw ParserException("Domain error")
                    acosh(d)
                }
                "atanh" -> {
                    if (d <= -1.0 || d >= 1.0) throw ParserException("Domain error")
                    atanh(d)
                }
                "rep" -> d
                "imp" -> 0.0
                "conjg" -> d
                "arg" -> if (d >= 0.0) 0.0 else Complex.fromRadians(PI, context.angleUnit)
                else -> throw ParserException("Unknown function: $name")
            }

            if (!resultDouble.isFinite()) throw ParserException("Value out of range")
            return BigDecimal(resultDouble, DOUBLE_PRECISION)
        }

        private fun snapZero(value: Double): Double = if (abs(value) < 1e-12) 0.0 else value

        private fun computeNthRoot(nVal: BigDecimal, radicand: BigDecimal): BigDecimal {
            val n = nVal.toDouble()
            val x = radicand.toDouble()
            if (n == 0.0) throw ParserException("Division by zero")
            val res = if (x < 0.0) {
                val nInt = n.roundToLong()
                if (abs(n - nInt) < 1e-9 && abs(nInt % 2L) == 1L) {
                    -((-x).pow(1.0 / n))
                } else {
                    throw ParserException("Complex result")
                }
            } else {
                x.pow(1.0 / n)
            }
            if (!res.isFinite()) throw ParserException("Value out of range")
            return BigDecimal(res, DISPLAY_PRECISION)
        }

        private fun computePermComb(nVal: BigDecimal, rVal: BigDecimal, isCombination: Boolean): BigDecimal {
            val nD = nVal.toDouble()
            val rD = rVal.toDouble()
            val nInt = nD.roundToLong()
            val rInt = rD.roundToLong()
            if (!nD.isFinite() || !rD.isFinite() ||
                abs(nD - nInt) > 1e-9 || abs(rD - rInt) > 1e-9 ||
                nInt < 0 || rInt < 0 || rInt > nInt || nInt > MAX_FACTORIAL_INPUT
            ) {
                throw ParserException("Invalid nPr/nCr domain")
            }
            val rEff = if (isCombination && rInt > nInt - rInt) nInt - rInt else rInt
            var acc = BigDecimal.ONE
            for (k in 0 until rEff.toInt()) {
                acc = acc.multiply(BigDecimal(nInt - k), HIGH_PRECISION)
                if (isCombination) {
                    acc = acc.divide(BigDecimal(k + 1), HIGH_PRECISION)
                }
            }
            return acc
        }

        private fun computePower(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            val expDouble = exponent.toDouble()
            if (!expDouble.isFinite() || abs(expDouble) > MAX_EXPONENT_ABS) {
                throw ParserException("Exponent out of range")
            }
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
            if (baseDouble < 0.0 && !isExactInt) throw ParserException("Complex result")
            if (baseDouble == 0.0 && expDouble < 0.0) throw ParserException("Division by zero")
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

    private class ComplexEvaluator(
        private val tokens: List<Token>,
        private val context: EvalContext
    ) {
        private var pos = 0

        fun parse(): Complex {
            val v = parseExpression(depth = 0)
            if (pos < tokens.size) throw ParserException("Unexpected syntax")
            return v
        }

        private fun checkDepth(depth: Int) {
            if (depth > MAX_RECURSION_DEPTH) {
                throw ParserException("Max nesting depth ($MAX_RECURSION_DEPTH) exceeded")
            }
        }

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        private fun parseExpression(depth: Int): Complex {
            checkDepth(depth)
            var left = parseTerm(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm(depth + 1)
                    left = if (op == '+') left + right else left - right
                } else break
            }
            return left
        }

        private fun parseTerm(depth: Int): Complex {
            checkDepth(depth)
            var left = parseUnary(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseUnary(depth + 1)
                    left = if (op == '*') left * right else left / right
                } else break
            }
            return left
        }

        private fun parseUnary(depth: Int): Complex {
            checkDepth(depth)
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '+' || op == '-') {
                consume()
                val operand = parseUnary(depth + 1)
                return if (op == '-') Complex(-operand.re, -operand.im) else operand
            }
            return parsePolarAndPower(depth + 1)
        }

        private fun parsePolarAndPower(depth: Int): Complex {
            checkDepth(depth)
            var base = parsePostfix(depth + 1)
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                when (op) {
                    '∠' -> {
                        consume()
                        val angle = parseUnary(depth + 1)
                        if (abs(base.im) > 1e-12 || abs(angle.im) > 1e-12) {
                            throw ParserException("Polar expects real r∠θ")
                        }
                        base = Complex.fromPolar(base.re, angle.re, context.angleUnit)
                    }
                    '^' -> {
                        consume()
                        val exponent = parseUnary(depth + 1)
                        if (abs(exponent.re) > MAX_EXPONENT_ABS || abs(exponent.im) > MAX_EXPONENT_ABS) {
                            throw ParserException("Exponent out of range")
                        }
                        base = if (abs(exponent.im) < 1e-12 && abs(exponent.re - exponent.re.roundToLong()) < 1e-9) {
                            base.pow(exponent.re.roundToLong().toInt())
                        } else {
                            base.powComplex(exponent)
                        }
                    }
                    else -> return base
                }
            }
        }

        private fun parsePostfix(depth: Int): Complex {
            checkDepth(depth)
            var value = parsePrimary(depth + 1)
            while ((peek() as? Token.Operator)?.symbol == '%') {
                consume()
                value = Complex(value.re / 100.0, value.im / 100.0)
            }
            return value
        }

        private fun parsePrimary(depth: Int): Complex {
            checkDepth(depth)
            val token = peek() ?: throw ParserException("Incomplete expression")
            return when (token) {
                is Token.Number -> {
                    consume()
                    Complex(token.value.toDouble(), 0.0)
                }
                Token.ImaginaryI -> {
                    consume()
                    Complex.I
                }
                is Token.Variable -> {
                    consume()
                    if (token.name == "ANS") {
                        context.ansComplex
                    } else {
                        Complex(context.variables[token.name]?.toDouble() ?: 0.0, 0.0)
                    }
                }
                Token.LeftParen -> {
                    consume()
                    val inner = parseExpression(depth + 1)
                    if (peek() != Token.RightParen) throw ParserException("Missing closing parenthesis")
                    consume()
                    inner
                }
                is Token.Identifier -> {
                    consume()
                    when (token.name) {
                        "pi" -> Complex(PI, 0.0)
                        "e" -> Complex(Math.E, 0.0)
                        else -> {
                            val arg = if (peek() == Token.LeftParen) {
                                consume()
                                val inner = parseExpression(depth + 1)
                                if (peek() != Token.RightParen) throw ParserException("Missing closing parenthesis")
                                consume()
                                inner
                            } else {
                                parseUnary(depth + 1)
                            }
                            applyComplexFunction(token.name, arg)
                        }
                    }
                }
                else -> throw ParserException("Unexpected syntax")
            }
        }

        private fun applyComplexFunction(name: String, z: Complex): Complex = when (name) {
            "abs" -> Complex(z.magnitude, 0.0)
            "arg" -> Complex(z.arg(context.angleUnit), 0.0)
            "conjg" -> z.conjg()
            "rep" -> Complex(z.re, 0.0)
            "imp" -> Complex(z.im, 0.0)
            "sqrt" -> z.sqrtComplex()
            "ln" -> z.lnComplex()
            "log" -> {
                val lnZ = z.lnComplex()
                val ln10 = ln(10.0)
                Complex(lnZ.re / ln10, lnZ.im / ln10)
            }
            else -> throw ParserException("Unsupported in CMPLX: $name")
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

    fun formatForDisplay(value: BigDecimal): String =
        NumberFormatter.formatScalar(value, DisplayFormat.NORM)
}
