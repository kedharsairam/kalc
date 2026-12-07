package com.kraft.calculator.domain

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/**
 * Arbitrary-precision calculator engine.
 *
 * All arithmetic is performed with [BigDecimal] at [MC] (100 significant
 * digits). Exact integer operations (factorials, combinatorics, integer
 * powers) keep every digit. Transcendental functions use BigDecimal algorithms:
 * range reduction with Taylor/atanh series and Newton iteration, at 112 working
 * digits so the final 100-digit result is accurate.
 */
object CalculatorEngine {

    // 100 significant digits: exact enough for every display purpose while
    // still keeping division/pow/transcendental results well beyond Double.
    private val MC = MathContext(100, RoundingMode.HALF_EVEN)
    private val WORK = MathContext(MC.precision + 12, RoundingMode.HALF_EVEN)

    private val ZERO: BigDecimal = BigDecimal.ZERO
    private val ONE: BigDecimal = BigDecimal.ONE
    private val TWO: BigDecimal = BigDecimal("2")
    private val THREE: BigDecimal = BigDecimal("3")
    private val SIXTY: BigDecimal = BigDecimal("60")
    private val HUNDRED: BigDecimal = BigDecimal("100")
    private val TEN: BigDecimal = BigDecimal.TEN
    private val ONE_E10: BigDecimal = BigDecimal("1e10")
    private val ONE_E_NEG6: BigDecimal = BigDecimal("1e-6")
    private val ENG_HIGH: BigDecimal = BigDecimal("1e3")
    private val ENG_LOW: BigDecimal = BigDecimal("1e-3")
    private val EPS: BigDecimal = BigDecimal("1e-14")
    private val MAX_INT_BI: BigInteger = BigInteger.valueOf(Int.MAX_VALUE.toLong())
    private val MIN_INT_BI: BigInteger = BigInteger.valueOf(Int.MIN_VALUE.toLong())
    private val FULL_TURN_DEG: BigDecimal = BigDecimal("360")
    private val FULL_TURN_GRAD: BigDecimal = BigDecimal("400")
    private val RAD_PER_DEG_DIV: BigDecimal = BigDecimal("180")
    private val RAD_PER_GRAD_DIV: BigDecimal = BigDecimal("200")

    private val PI_BD = BigDecimal(
        "3.141592653589793238462643383279502884197169399375105820974944592307" +
            "816406286208998628034825342117067982148086513282306647093844609550582" +
            "23172535940812848111745028410270193852110555964462294895493038196"
    )
    private val E_BD = BigDecimal(
        "2.718281828459045235360287471352662497757247093699959574966967627724" +
            "0766303535475945713821785251664274274663919320030599218174135966290" +
            "435729003342952605956307381323286279434907632332382988075319525101901"
    )
    private val TAU_BD: BigDecimal = PI_BD.multiply(TWO, MC)
    private val LN10 = BigDecimal(
        "2.302585092994045684017991454684364207601101488628772976033327900967" +
            "572609677352480235997205089598298341967784042"
    )

    // ---------------------------------------------------------------------------
    // Token types for Shunting-Yard
    // ---------------------------------------------------------------------------
    private enum class TokenType { NUMBER, BINARY_OP, PREFIX_OP, POSTFIX_OP, LEFT_PAREN, RIGHT_PAREN }

    private data class Token(
        val type: TokenType,
        val value: String,
        val number: BigDecimal? = null,
        val precedence: Int = 0,
        val isRightAssociative: Boolean = false,
    )

    // ---------------------------------------------------------------------------
    // Constants
    // ---------------------------------------------------------------------------
    private val binaryOps = mapOf(
        "+" to 2, "−" to 2, "×" to 3, "÷" to 3, "^" to 4, "√" to 4
    )
    private val rightAssocOps = setOf("^", "√")
    private val unaryPrefixOps = setOf(
        "√", "∛", "sin", "cos", "tan", "asin", "acos", "atan",
        "ln", "log", "exp", "abs", "sin⁻¹", "cos⁻¹", "tan⁻¹",
        "10^", "e^", "sinh", "cosh", "tanh", "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
    )
    private val unaryPostfixOps = setOf("²", "³", "!", "⁻¹")
    private val identBinaryOps = setOf("nCr", "nPr")
    private val constants = mapOf(
        "π" to PI_BD, "e" to E_BD, "τ" to TAU_BD
    )

    // ---------------------------------------------------------------------------
    // Main evaluation entry point
    // ---------------------------------------------------------------------------
    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEGREE,
        lastResult: BigDecimal? = null,
        isEngMode: Boolean = false,
        precision: Int = 10,
        variables: Map<String, BigDecimal> = emptyMap(),
    ): String {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return "0"

        try {
            val tokens = tokenize(trimmed, lastResult, variables)
            if (tokens.isEmpty()) return "0"

            val rpn = shuntingYard(tokens)
            val result = evaluateRpn(rpn, angleMode)
            return formatNumber(result, isEngMode, precision)
        } catch (e: CalculatorException) {
            throw e
        } catch (e: Exception) {
            throw CalculatorException(e.message ?: "Syntax Error")
        }
    }

    /** Format a result string according to the user's global output-format preference. */
    fun formatOutput(value: String, outputFormat: String, precision: Int): String {
        val number = runCatching { BigDecimal(value.replace("−", "-")) }.getOrNull() ?: return value
        return when (outputFormat) {
            "SCIENTIFIC" -> {
                val sci = scientificExponent(number)
                val mantissa = number.scaleByPowerOfTen(-sci).setScale(precision.coerceAtLeast(1), RoundingMode.HALF_EVEN).stripTrailingZeros()
                "${mantissa.toPlainString()}e${sci}".replace("-", "−")
            }
            "ENGINEERING" -> formatNumber(number, true, precision)
            else -> formatNumber(number, false, precision)
        }
    }

    fun normalize(expression: String): String {
        if (expression.isEmpty()) return expression

        var open = 0
        val kept = StringBuilder()
        for (ch in expression) {
            when (ch) {
                '(' -> { open++; kept.append(ch) }
                ')' -> if (open > 0) { open--; kept.append(ch) }
                else -> kept.append(ch)
            }
        }

        var result = kept.toString()
        repeat(open) { result += ")" }

        while (result.isNotEmpty() && isOperatorChar(result.last())) {
            result = result.dropLast(1)
        }

        return result.trim()
    }

    // ---------------------------------------------------------------------------
    // Tokenization
    // ---------------------------------------------------------------------------
    private fun tokenize(
        input: String,
        lastResult: BigDecimal?,
        variables: Map<String, BigDecimal> = emptyMap(),
    ): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val len = input.length

        fun lastWasOperand(): Boolean = tokens.isNotEmpty() && (
                tokens.last().type == TokenType.NUMBER ||
                        tokens.last().type == TokenType.POSTFIX_OP ||
                        tokens.last().type == TokenType.RIGHT_PAREN
                )

        fun isDigit(ch: Char) = ch in '0'..'9'
        fun isLetter(ch: Char) = ch in 'a'..'z' || ch in 'A'..'Z'

        while (i < len) {
            val ch = input[i]

            // Whitespace
            if (ch == ' ') { i++; continue }

            // Numbers
            if (isDigit(ch) || ch == '.') {
                val numStr = buildString {
                    while (i < len && (isDigit(input[i]) || input[i] == '.')) {
                        append(input[i]); i++
                    }
                    // Scientific notation
                    if (i < len && (input[i] == 'e' || input[i] == 'E')) {
                        val next = i + 1
                        if (next < len && (isDigit(input[next]) || input[next] == '+' || input[next] == '-')) {
                            append(input[i]); i++
                            if (input[i] == '+' || input[i] == '-') { append(input[i]); i++ }
                            while (i < len && isDigit(input[i])) { append(input[i]); i++ }
                        }
                    }
                }

                val value = parseNumber(numStr)

                // DMS parsing: DD°MM′SS″
                if (i < len && input[i] == '°') {
                    i++ // consume °
                    val minuteStr = buildString {
                        while (i < len && (isDigit(input[i]) || input[i] == '.')) {
                            append(input[i]); i++
                        }
                    }
                    val minutes = parseNumberOrZero(minuteStr).coerceAtMost(BigDecimal("59"))

                    if (i < len && input[i] == '′') {
                        i++
                        val secondStr = buildString {
                            while (i < len && (isDigit(input[i]) || input[i] == '.')) {
                                append(input[i]); i++
                            }
                        }
                        val seconds = parseNumberOrZero(secondStr).coerceAtMost(BigDecimal("59.999"))
                        if (i < len && input[i] == '″') i++
                        val combined = value
                            .add(minutes.divide(SIXTY, MC), MC)
                            .add(seconds.divide(BigDecimal("3600"), MC), MC)
                        tokens.add(Token(TokenType.NUMBER, combined.toString(), combined))
                    } else {
                        val combined = value.add(minutes.divide(SIXTY, MC), MC)
                        tokens.add(Token(TokenType.NUMBER, combined.toString(), combined))
                    }
                } else {
                    tokens.add(Token(TokenType.NUMBER, numStr, value))
                }
                continue
            }

            // Constants π, τ
            if (ch == 'π' || ch == 'τ') {
                if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                tokens.add(Token(TokenType.NUMBER, ch.toString(), constants[ch.toString()]!!))
                i++
                continue
            }

            // Identifiers
            if (isLetter(ch) || ch == '_') {
                val wordStart = i
                val ident = buildString {
                    while (i < len && isLetter(input[i])) { append(input[i]); i++ }
                    // Check for ⁻¹ suffix
                    if (i + 1 < len && input[i] == '⁻' && input[i + 1] == '¹') {
                        append("⁻¹"); i += 2
                    }
                }

                // Ans variable
                if (ident == "Ans") {
                    val ans = lastResult ?: ZERO
                    if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                    tokens.add(Token(TokenType.NUMBER, "Ans", ans))
                    continue
                }

                // Ran# random
                if (ident == "Ran" && i < len && input[i] == '#') {
                    i++
                    val r = BigDecimal.valueOf(Math.random())
                    if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                    tokens.add(Token(TokenType.NUMBER, "Ran#", r))
                    continue
                }

                // Named constants
                if (constants.containsKey(ident)) {
                    if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                    tokens.add(Token(TokenType.NUMBER, ident, constants[ident]!!))
                    continue
                }

                // Inverse functions (ident ends with ⁻¹)
                if (ident.endsWith("⁻¹")) {
                    val base = ident.dropLast(2)
                    if (unaryPrefixOps.contains("$base⁻¹")) {
                        if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                        tokens.add(Token(TokenType.PREFIX_OP, "$base⁻¹"))
                        continue
                    }
                }

                // Unary prefix functions
                if (unaryPrefixOps.contains(ident)) {
                    if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                    tokens.add(Token(TokenType.PREFIX_OP, ident))
                    continue
                }

                // nCr / nPr binary ops
                if (identBinaryOps.contains(ident)) {
                    if (!lastWasOperand()) throw CalculatorException("Syntax Error")
                    tokens.add(Token(TokenType.BINARY_OP, ident, precedence = 4))
                    continue
                }

                // User variables (lowercase names, e.g. rent, tax_rate).
                if (!ident.endsWith("⁻¹") &&
                    (ident.isNotEmpty() && (ident[0] in 'a'..'z' || ident[0] == '_') ||
                            ident.isEmpty() && wordStart < len && input[wordStart] == '_')
                ) {
                    i = wordStart
                    val name = buildString {
                        while (i < len && (input[i] in 'a'..'z' || input[i] in '0'..'9' || input[i] == '_')) {
                            append(input[i]); i++
                        }
                    }
                    val value = variables[name]
                    if (value != null) {
                        if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                        tokens.add(Token(TokenType.NUMBER, name, value))
                        continue
                    }
                }

                throw CalculatorException("Unknown: $ident")
            }

            // Minus, binary or unary (accept both unicode − and hyphen -)
            if (ch == '−' || ch == '-') {
                if (!lastWasOperand()) {
                    tokens.add(Token(TokenType.PREFIX_OP, "−", precedence = 3))
                } else {
                    tokens.add(Token(TokenType.BINARY_OP, "−", precedence = 2))
                }
                i++
                continue
            }

            // DMS separators, skip if found independently
            if (ch == '°' || ch == '′' || ch == '″') { i++; continue }

            // Square root / cube root
            if (ch == '√' || ch == '∛') {
                if (ch == '√' && lastWasOperand()) {
                    tokens.add(Token(TokenType.BINARY_OP, "√", precedence = binaryOps["√"]!!, isRightAssociative = true))
                } else {
                    tokens.add(Token(TokenType.PREFIX_OP, ch.toString()))
                }
                i++
                continue
            }

            // Percent is postfix in the engine; the ViewModel handles contextual percent.
            if (ch == '%') {
                if (!lastWasOperand()) throw CalculatorException("Syntax Error")
                tokens.add(Token(TokenType.POSTFIX_OP, "percent"))
                i++
                continue
            }

            // Binary operators: +, ×, ÷, ^
            if (ch == '+' || ch == '×' || ch == '÷' || ch == '^') {
                if (!lastWasOperand()) throw CalculatorException("Syntax Error")
                tokens.add(Token(
                    TokenType.BINARY_OP, ch.toString(),
                    precedence = binaryOps[ch.toString()] ?: 2,
                    isRightAssociative = rightAssocOps.contains(ch.toString())
                ))
                i++
                continue
            }

            // Left paren
            if (ch == '(') {
                if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                tokens.add(Token(TokenType.LEFT_PAREN, "("))
                i++; continue
            }

            // Right paren
            if (ch == ')') {
                tokens.add(Token(TokenType.RIGHT_PAREN, ")"))
                i++; continue
            }

            // Postfix operators
            val isMinusOne = ch == '⁻' && i + 1 < len && input[i + 1] == '¹'
            val chStr = ch.toString()
            if (unaryPostfixOps.contains(chStr) || isMinusOne) {
                if (lastWasOperand()) {
                    tokens.add(Token(TokenType.POSTFIX_OP, if (isMinusOne) "⁻¹" else chStr))
                }
                i += if (isMinusOne) 2 else 1
                continue
            }

            // / as division
            if (ch == '/') {
                if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "÷", precedence = 3))
                i++; continue
            }

            // * as multiplication
            if (ch == '*') {
                if (lastWasOperand()) tokens.add(Token(TokenType.BINARY_OP, "×", precedence = 3))
                i++; continue
            }

            throw CalculatorException("Unexpected: $ch")
        }

        return tokens
    }

    // ---------------------------------------------------------------------------
    // Shunting-Yard → RPN
    // ---------------------------------------------------------------------------
    private fun shuntingYard(tokens: List<Token>): List<Token> {
        val output = mutableListOf<Token>()
        val opStack = mutableListOf<Token>()

        for (token in tokens) {
            when (token.type) {
                TokenType.NUMBER -> {
                    output.add(token)
                    // Function prefixes bind to the number immediately. Prefix minus stays on the
                    // stack so it can bind below ^ and postfix but above + and −.
                    while (opStack.isNotEmpty() && opStack.last().type == TokenType.PREFIX_OP &&
                        opStack.last().value != "−"
                    ) {
                        output.add(opStack.removeAt(opStack.lastIndex))
                    }
                }
                TokenType.POSTFIX_OP -> output.add(token)
                TokenType.PREFIX_OP -> opStack.add(token)
                TokenType.BINARY_OP -> {
                    fun isOp(t: Token) = t.type == TokenType.BINARY_OP ||
                        (t.type == TokenType.PREFIX_OP && t.value == "−")
                    while (opStack.isNotEmpty() && isOp(opStack.last()) &&
                        (token.precedence < opStack.last().precedence ||
                                (token.precedence == opStack.last().precedence && !token.isRightAssociative))
                    ) {
                        output.add(opStack.removeAt(opStack.lastIndex))
                    }
                    opStack.add(token)
                }
                TokenType.LEFT_PAREN -> opStack.add(token)
                TokenType.RIGHT_PAREN -> {
                    while (opStack.isNotEmpty() && opStack.last().type != TokenType.LEFT_PAREN) {
                        output.add(opStack.removeAt(opStack.lastIndex))
                    }
                    if (opStack.isEmpty() || opStack.last().type != TokenType.LEFT_PAREN) {
                        throw CalculatorException("Mismatched parentheses")
                    }
                    opStack.removeAt(opStack.lastIndex)
                    if (opStack.isNotEmpty() && opStack.last().type == TokenType.PREFIX_OP) {
                        output.add(opStack.removeAt(opStack.lastIndex))
                    }
                }
            }
        }

        while (opStack.isNotEmpty()) {
            val op = opStack.removeAt(opStack.lastIndex)
            if (op.type == TokenType.LEFT_PAREN) throw CalculatorException("Mismatched parentheses")
            output.add(op)
        }

        return output
    }

    // ---------------------------------------------------------------------------
    // RPN Evaluation, every stack entry is a BigDecimal
    // ---------------------------------------------------------------------------
    private fun evaluateRpn(rpn: List<Token>, angleMode: AngleMode): BigDecimal {
        fun toRadians(a: BigDecimal): BigDecimal = when (angleMode) {
            AngleMode.DEGREE -> a.multiply(PI_BD, MC).divide(RAD_PER_DEG_DIV, MC)
            AngleMode.RADIAN -> a
            AngleMode.GRAD -> a.multiply(PI_BD, MC).divide(RAD_PER_GRAD_DIV, MC)
        }
        fun fromRadians(a: BigDecimal): BigDecimal = when (angleMode) {
            AngleMode.DEGREE -> a.multiply(RAD_PER_DEG_DIV, MC).divide(PI_BD, MC)
            AngleMode.RADIAN -> a
            AngleMode.GRAD -> a.multiply(RAD_PER_GRAD_DIV, MC).divide(PI_BD, MC)
        }
        fun reduceAngle(a: BigDecimal): BigDecimal = when (angleMode) {
            AngleMode.DEGREE -> a.remainder(FULL_TURN_DEG)
            AngleMode.RADIAN -> a.remainder(TAU_BD)
            AngleMode.GRAD -> a.remainder(FULL_TURN_GRAD)
        }

        val stack = mutableListOf<BigDecimal>()

        for (token in rpn) {
            when (token.type) {
                TokenType.NUMBER -> {
                    stack.add(token.number ?: throw CalculatorException("Syntax Error"))
                }
                TokenType.POSTFIX_OP -> {
                    if (stack.isEmpty()) throw CalculatorException("Syntax Error")
                    val a = stack.removeAt(stack.lastIndex)
                    when (token.value) {
                        "²" -> stack.add(a.multiply(a, MC))
                        "³" -> stack.add(a.multiply(a, MC).multiply(a, MC))
                        "!" -> {
                            val n = asInteger(a)
                                ?: throw CalculatorException("Domain Error")
                            if (n.signum() < 0) throw CalculatorException("Domain Error")
                            stack.add(factorial(n))
                        }
                        "⁻¹" -> {
                            if (a.signum() == 0) throw CalculatorException("Cannot divide by zero")
                            stack.add(ONE.divide(a, MC))
                        }
                        "percent" -> stack.add(a.divide(HUNDRED, MC))
                        else -> throw CalculatorException("Unknown op")
                    }
                }
                TokenType.BINARY_OP -> {
                    if (stack.size < 2) throw CalculatorException("Syntax Error")
                    val b = stack.removeAt(stack.lastIndex)
                    val a = stack.removeAt(stack.lastIndex)
                    when (token.value) {
                        "+" -> stack.add(a.add(b, MC))
                        "−" -> stack.add(a.subtract(b, MC))
                        "×" -> stack.add(a.multiply(b, MC))
                        "÷" -> {
                            if (b.signum() == 0) throw CalculatorException("Cannot divide by zero")
                            stack.add(a.divide(b, MC))
                        }
                        "^" -> stack.add(powBig(a, b))
                        "√" -> {
                            if (a.signum() <= 0) throw CalculatorException("Domain Error")
                            if (b.signum() < 0) throw CalculatorException("Domain Error")
                            stack.add(if (b.signum() == 0) ZERO else expBig(lnBig(b).divide(a, MC)))
                        }
                        "nCr" -> {
                            val n = comboInt(a); val r = comboInt(b)
                            if (r > n) throw CalculatorException("Domain Error")
                            stack.add(nCr(n, r))
                        }
                        "nPr" -> {
                            val n = comboInt(a); val r = comboInt(b)
                            if (r > n) throw CalculatorException("Domain Error")
                            stack.add(nPr(n, r))
                        }
                        else -> throw CalculatorException("Unknown op")
                    }
                }
                TokenType.PREFIX_OP -> {
                    if (stack.isEmpty()) throw CalculatorException("Syntax Error")
                    val a = stack.removeAt(stack.lastIndex)
                    when (token.value) {
                        "−" -> stack.add(a.negate())
                        "√" -> {
                            if (a.signum() < 0) throw CalculatorException("Domain Error")
                            stack.add(sqrtBig(a))
                        }
                        "∛" -> stack.add(cbrtBig(a))
                        "sin" -> {
                            val rad = toRadians(reduceAngle(a))
                            stack.add(sinCosBig(rad).first)
                        }
                        "cos" -> {
                            val rad = toRadians(reduceAngle(a))
                            stack.add(sinCosBig(rad).second)
                        }
                        "tan" -> {
                            val rad = toRadians(reduceAngle(a))
                            stack.add(tanBig(rad))
                        }
                        "asin" -> {
                            if (a < -ONE || a > ONE) throw CalculatorException("Domain Error")
                            stack.add(fromRadians(asinBig(a)))
                        }
                        "acos" -> {
                            if (a < -ONE || a > ONE) throw CalculatorException("Domain Error")
                            val halfPi = PI_BD.divide(TWO, WORK)
                            val r = halfPi.subtract(asinBig(a), WORK)
                            stack.add(fromRadians(if (r.abs() < BigDecimal.ONE.scaleByPowerOfTen(-(MC.precision - 5))) ZERO else r))
                        }
                        "atan" -> stack.add(fromRadians(atanBig(a)))
                        "sin⁻¹" -> {
                            if (a < -ONE || a > ONE) throw CalculatorException("Domain Error")
                            stack.add(fromRadians(asinBig(a)))
                        }
                        "cos⁻¹" -> {
                            if (a < -ONE || a > ONE) throw CalculatorException("Domain Error")
                            stack.add(fromRadians(PI_BD.divide(TWO, WORK).subtract(asinBig(a), WORK)))
                        }
                        "tan⁻¹" -> stack.add(fromRadians(atanBig(a)))
                        "ln" -> {
                            if (a.signum() <= 0) throw CalculatorException("Domain Error")
                            stack.add(lnBig(a))
                        }
                        "log" -> {
                            if (a.signum() <= 0) throw CalculatorException("Domain Error")
                            stack.add(log10Big(a))
                        }
                        "exp" -> stack.add(expBig(a))
                        "abs" -> stack.add(a.abs())
                        "10^" -> stack.add(powBig(TEN, a))
                        "e^" -> stack.add(expBig(a))
                        "sinh" -> stack.add(sinhBig(a))
                        "cosh" -> stack.add(coshBig(a))
                        "tanh" -> stack.add(tanhBig(a))
                        "sinh⁻¹" -> {
                            val inner = a.add(sqrtBig(a.multiply(a, MC).add(ONE, MC)), MC)
                            stack.add(if (a.signum() >= 0) lnBig(inner)
                                      else lnBig(a.negate().add(sqrtBig(a.multiply(a, MC).add(ONE, MC)), MC)).negate())
                        }
                        "cosh⁻¹" -> {
                            if (a < ONE) throw CalculatorException("Domain Error")
                            stack.add(lnBig(a.add(sqrtBig(a.multiply(a, MC).subtract(ONE, MC)), MC)))
                        }
                        "tanh⁻¹" -> {
                            if (a <= -ONE || a >= ONE) throw CalculatorException("Domain Error")
                            stack.add(lnBig(ONE.add(a, MC).divide(ONE.subtract(a, MC), MC)).divide(TWO, MC))
                        }
                        else -> throw CalculatorException("Unknown function")
                    }
                }
                TokenType.LEFT_PAREN, TokenType.RIGHT_PAREN -> throw CalculatorException("Syntax Error")
            }
        }

        if (stack.size != 1) throw CalculatorException("Syntax Error")

        // BigDecimal has no Infinity/NaN: arbitrarily large results are kept as-is.
        return stack.first()
    }

    // ---------------------------------------------------------------------------
    // Numeric helpers, all exact where possible, BigDecimal where not
    // ---------------------------------------------------------------------------
    private fun parseNumber(s: String): BigDecimal {
        if (s.isEmpty()) throw CalculatorException("Syntax Error")
        val normalized = if (s.endsWith(".")) "${s}0" else s
        return try {
            BigDecimal(normalized)
        } catch (e: NumberFormatException) {
            throw CalculatorException("Syntax Error")
        }
    }

    private fun parseNumberOrZero(s: String): BigDecimal =
        if (s.isEmpty()) ZERO else parseNumber(s)

    private fun asInteger(v: BigDecimal): BigInteger? = try {
        v.stripTrailingZeros().toBigIntegerExact()
    } catch (e: ArithmeticException) {
        null
    }

    private fun comboInt(v: BigDecimal): Int {
        val n = asInteger(v) ?: throw CalculatorException("Domain Error")
        if (n.signum() < 0 || n > MAX_INT_BI) throw CalculatorException("Domain Error")
        return n.toInt()
    }

    /** Exponent of the most significant digit: v ≈ mantissa × 10^exp. */
    private fun scientificExponent(v: BigDecimal): Int {
        val s = v.stripTrailingZeros()
        return if (s.signum() == 0) 0 else s.precision() - 1 - s.scale()
    }

    /** v scaled into [1,10) (or 0). */
    private fun mantissaOf(v: BigDecimal): BigDecimal {
        val s = v.stripTrailingZeros()
        return if (s.signum() == 0) ZERO else s.scaleByPowerOfTen(-scientificExponent(s))
    }

    /** Natural log via atanh series with repeated square-root reduction to |m−1| < 0.01. */
    private fun lnBig(v: BigDecimal): BigDecimal {
        if (v.signum() <= 0) throw CalculatorException("Domain Error")
        val s = v.stripTrailingZeros()
        val exponent = scientificExponent(s)
        var m = mantissaOf(s)
        var reductions = 0
        while (m.subtract(ONE).abs() > BigDecimal("0.01")) {
            m = sqrtBig(m)
            reductions++
            if (reductions > 60) break
        }
        val z = m.subtract(ONE, WORK).divide(m.add(ONE, WORK), WORK)
        val z2 = z.multiply(z, WORK)
        var power = z
        var sum = z
        val limit = BigDecimal.ONE.scaleByPowerOfTen(-(WORK.precision - 4))
        var n = 1
        while (n < 2000) {
            power = power.multiply(z2, WORK)
            val term = power.divide(BigDecimal.valueOf((2L * n + 1)), WORK)
            sum = sum.add(term, WORK)
            if (term.abs() < limit) break
            n++
        }
        val lnM = sum.multiply(TWO, WORK)
            .multiply(BigDecimal.valueOf(2L).pow(reductions), WORK)
        return lnM.add(LN10.multiply(BigDecimal.valueOf(exponent.toLong()), WORK), MC)
    }

    private fun log10Big(v: BigDecimal): BigDecimal {
        if (v.signum() <= 0) throw CalculatorException("Domain Error")
        return lnBig(v).divide(LN10, MC)
    }

    /** exp via reduction to a small remainder, Taylor series, then rescaling by 10^k. */
    private fun expBig(v: BigDecimal): BigDecimal {
        if (v.signum() == 0) return ONE
        if (v.abs() > BigDecimal("100000")) throw CalculatorException("Result too large")
        val negative = v.signum() < 0
        val absolute = v.abs()
        val k = absolute.divide(LN10, WORK).setScale(0, RoundingMode.FLOOR).toBigInteger()
        var r = absolute.subtract(BigDecimal(k).multiply(LN10, WORK), WORK)
        var doublings = 0
        while (r > BigDecimal("0.125")) {
            r = r.divide(TWO, WORK)
            doublings++
        }
        var term = ONE
        var sum = ONE
        val limit = BigDecimal.ONE.scaleByPowerOfTen(-(WORK.precision - 4))
        var n = 1
        while (n < 2000) {
            term = term.multiply(r, WORK).divide(BigDecimal.valueOf(n.toLong()), WORK)
            sum = sum.add(term, WORK)
            if (term.abs() < limit) break
            n++
        }
        repeat(doublings) { sum = sum.multiply(sum, WORK) }
        val shift = when {
            k > MAX_INT_BI -> Int.MAX_VALUE
            k < MIN_INT_BI -> Int.MIN_VALUE
            else -> k.toInt()
        }
        val rawScale = sum.scale().toLong() - shift.toLong()
        val newScale = rawScale.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
        val scaled = BigDecimal(sum.unscaledValue(), newScale).round(MC)
        return if (negative) ONE.divide(scaled, MC) else scaled
    }

    private fun sinSeries(x: BigDecimal): BigDecimal {
        val x2 = x.multiply(x, WORK).negate()
        var term = x
        var sum = x
        val limit = BigDecimal.ONE.scaleByPowerOfTen(-(WORK.precision - 4))
        var n = 1
        while (n < 2000) {
            val d = BigDecimal.valueOf((2L * n) * (2L * n + 1))
            term = term.multiply(x2, WORK).divide(d, WORK)
            sum = sum.add(term, WORK)
            if (term.abs() < limit) break
            n++
        }
        return sum
    }

    private fun cosSeries(x: BigDecimal): BigDecimal {
        val x2 = x.multiply(x, WORK).negate()
        var term = ONE
        var sum = ONE
        val limit = BigDecimal.ONE.scaleByPowerOfTen(-(WORK.precision - 4))
        var n = 1
        while (n < 2000) {
            val d = BigDecimal.valueOf((2L * n - 1) * (2L * n))
            term = term.multiply(x2, WORK).divide(d, WORK)
            sum = sum.add(term, WORK)
            if (term.abs() < limit) break
            n++
        }
        return sum
    }

    /** sine and cosine of a radian value, reduced to [0, 2π) with quadrant symmetry. */
    private fun sinCosBig(x: BigDecimal): Pair<BigDecimal, BigDecimal> {
        var r = x.remainder(TAU_BD)
        if (r.signum() < 0) r = r.add(TAU_BD, WORK)
        val half = PI_BD.divide(TWO, WORK)
        return when {
            r <= half -> sinSeries(r).round(MC) to cosSeries(r).round(MC)
            r <= PI_BD -> sinSeries(PI_BD.subtract(r, WORK)).round(MC) to
                cosSeries(PI_BD.subtract(r, WORK)).round(MC).negate()
            r <= PI_BD.add(half, WORK) -> {
                val t = r.subtract(PI_BD, WORK)
                sinSeries(t).round(MC).negate() to cosSeries(t).round(MC).negate()
            }
            else -> {
                val t = TAU_BD.subtract(r, WORK)
                sinSeries(t).round(MC).negate() to cosSeries(t).round(MC)
            }
        }
    }

    private fun atanBig(v: BigDecimal): BigDecimal {
        val negative = v.signum() < 0
        val a = v.abs()
        if (a > ONE) {
            val result = PI_BD.divide(TWO, WORK)
                .subtract(atanBig(ONE.divide(a, WORK)), WORK)
            return if (negative) result.negate() else result.round(MC)
        }
        var z = a
        var doublings = 0
        while (z > BigDecimal("0.01")) {
            z = z.divide(ONE.add(sqrtBig(ONE.add(z.multiply(z, WORK), WORK)), WORK), WORK)
            doublings++
        }
        val z2 = z.multiply(z, WORK).negate()
        var power = z
        var sum = z
        val limit = BigDecimal.ONE.scaleByPowerOfTen(-(WORK.precision - 4))
        var n = 1
        while (n < 2000) {
            power = power.multiply(z2, WORK)
            val term = power.divide(BigDecimal.valueOf((2L * n + 1)), WORK)
            sum = sum.add(term, WORK)
            if (term.abs() < limit) break
            n++
        }
        var result = sum.multiply(BigDecimal.valueOf(2L).pow(doublings), WORK)
        if (negative) result = result.negate()
        return result.round(MC)
    }

    private fun asinBig(v: BigDecimal): BigDecimal {
        if (v < -ONE || v > ONE) throw CalculatorException("Domain Error")
        if (v.abs().compareTo(ONE) == 0) return PI_BD.divide(TWO, MC).multiply(v.signum().toBigDecimal(), MC)
        val denom = sqrtBig(ONE.subtract(v.multiply(v, WORK), WORK))
        return atanBig(v.divide(denom, WORK))
    }

    private fun tanBig(x: BigDecimal): BigDecimal {
        val (s, c) = sinCosBig(x)
        if (c.abs() < BigDecimal.ONE.scaleByPowerOfTen(-(MC.precision - 5))) {
            throw CalculatorException("Domain Error")
        }
        return s.divide(c, MC)
    }

    private fun sinhBig(v: BigDecimal): BigDecimal =
        expBig(v).subtract(expBig(v.negate()), MC).divide(TWO, MC)

    private fun coshBig(v: BigDecimal): BigDecimal =
        expBig(v).add(expBig(v.negate()), MC).divide(TWO, MC)

    private fun tanhBig(v: BigDecimal): BigDecimal {
        val e = expBig(v.abs().multiply(TWO, MC).negate())
        val t = ONE.subtract(e, MC).divide(ONE.add(e, MC), MC)
        return if (v.signum() < 0) t.negate() else t
    }

    /** Newton iteration on BigDecimal, exact for perfect roots, full MC precision otherwise. */
    private fun sqrtBig(v: BigDecimal): BigDecimal {
        if (v.signum() < 0) throw CalculatorException("Domain Error")
        if (v.signum() == 0) return ZERO
        val s = v.stripTrailingZeros()
        var guess = ONE.scaleByPowerOfTen(Math.floorDiv(scientificExponent(s), 2))
        repeat(24) {
            guess = guess.add(v.divide(guess, WORK), WORK).divide(TWO, WORK)
        }
        return guess.round(MC).stripTrailingZeros()
    }

    /** Real cube root, including negatives, Newton iteration on |v|. */
    private fun cbrtBig(v: BigDecimal): BigDecimal {
        if (v.signum() == 0) return ZERO
        val negative = v.signum() < 0
        val absV = v.abs()
        var guess = ONE.scaleByPowerOfTen(Math.floorDiv(scientificExponent(absV.stripTrailingZeros()), 3))
        repeat(24) {
            guess = guess.multiply(TWO, WORK)
                .add(absV.divide(guess.multiply(guess, WORK), WORK), WORK)
                .divide(THREE, WORK)
        }
        val result = guess.round(MC).stripTrailingZeros()
        return if (negative) result.negate() else result
    }

    /** Integer exponents stay exact; fractional exponents use exp(y·ln x). */
    private fun powBig(base: BigDecimal, exponent: BigDecimal): BigDecimal {
        val e = asInteger(exponent)
        if (e != null) return powInteger(base, e)
        if (base.signum() < 0) throw CalculatorException("Domain Error")
        if (base.signum() == 0) {
            if (exponent.signum() < 0) throw CalculatorException("Cannot divide by zero")
            return ZERO
        }
        return expBig(lnBig(base).multiply(exponent, MC))
    }

    private fun powInteger(base: BigDecimal, exp: BigInteger): BigDecimal {
        if (exp.signum() == 0) return ONE
        if (base.signum() == 0 && exp.signum() < 0)
            throw CalculatorException("Cannot divide by zero")
        if (exp.signum() < 0) return ONE.divide(powInteger(base, exp.negate()), MC)
        val stripped = base.stripTrailingZeros()
        if (exp > BigInteger.valueOf(10000)) {
            throw CalculatorException("Result too large")
        }
        if (stripped.scale() <= 0 && exp.bitLength() <= 30) {
            return stripped.pow(exp.toInt()) // exact, keep every digit
        }
        var result = ONE
        var b = base
        var n = exp
        while (n.signum() > 0) {
            if (n.testBit(0)) result = result.multiply(b, MC)
            n = n.shiftRight(1)
            if (n.signum() > 0) b = b.multiply(b, MC)
        }
        return result
    }

    /** No n > 170 cap: arbitrary-precision exact factorial. */
    private fun factorial(n: BigInteger): BigDecimal {
        if (n.signum() < 0) throw CalculatorException("Domain Error")
        if (n > BigInteger.valueOf(10000)) throw CalculatorException("Result too large")
        var result = BigInteger.ONE
        var i = BigInteger.ONE
        while (i <= n) {
            result *= i
            i += BigInteger.ONE
        }
        return BigDecimal(result)
    }

    private fun nCr(n: Int, r: Int): BigDecimal {
        if (r > n) return ZERO
        val rr = minOf(r, n - r)
        var result = ONE
        for (i in 1..rr) {
            result = result.multiply(BigDecimal(n - rr + i))
                .divide(BigDecimal(i), 0, RoundingMode.HALF_EVEN)
        }
        return result
    }

    private fun nPr(n: Int, r: Int): BigDecimal {
        if (r > n) return ZERO
        if (r == 0) return ONE
        var result = ONE
        for (i in n downTo n - r + 1) result = result.multiply(BigDecimal(i))
        return result
    }

    // ---------------------------------------------------------------------------
    // Formatting, BigDecimal based, with engineering and scientific notation
    // ---------------------------------------------------------------------------
    private fun formatNumber(value: BigDecimal, isEngMode: Boolean, precision: Int = 10): String {
        val p = precision.coerceAtLeast(1)
        if (value.signum() == 0) return "0"

        val absValue = value.abs()

        val formatted: String = when {
            // Engineering notation: exponent is a multiple of 3.
            isEngMode && (absValue >= ENG_HIGH || absValue < ENG_LOW) -> {
                val rounded = value.round(MathContext(p, RoundingMode.HALF_EVEN))
                var exp = scientificExponent(rounded)
                exp -= Math.floorMod(exp, 3)
                var mantissa = rounded.scaleByPowerOfTen(-exp)
                    .round(MathContext(p, RoundingMode.HALF_EVEN))
                    .stripTrailingZeros()
                if (mantissa.abs() >= ENG_HIGH) {
                    mantissa = mantissa.movePointLeft(3)
                    exp += 3
                }
                "${mantissa.toPlainString()}e$exp"
            }
            // No auto-scientific for large integers: show every digit so a long value never
            // reads as a capped "7.8e24". Only tiny fractions still use scientific, where a
            // plain decimal would be a useless string of leading zeroes.
            absValue < ONE_E_NEG6 -> {
                val parts = scientificParts(value, p)
                "${parts.first}e${parts.second}"
            }
            else -> {
                val s = value.stripTrailingZeros()
                // Integers are exact, print all of them, no rounding, no cap.
                if (s.scale() <= 0) s.toPlainString()
                // Fractions keep the requested decimal places, with no 15-digit clamp.
                else s.setScale(p, RoundingMode.HALF_EVEN).stripTrailingZeros().toPlainString()
            }
        }

        // Normalize hyphen-minus to unicode minus
        return formatted.replace('-', '−')
    }

    private fun scientificParts(value: BigDecimal, p: Int): Pair<String, Int> {
        val rounded = value.stripTrailingZeros()
            .round(MathContext(p, RoundingMode.HALF_EVEN))
            .stripTrailingZeros()
        val exp = scientificExponent(rounded)
        val digits = rounded.unscaledValue().abs().toString()
        val mantissa = if (digits.length == 1) digits else "${digits[0]}.${digits.substring(1)}"
        val sign = if (rounded.signum() < 0) "-" else ""
        return Pair(sign + mantissa, exp)
    }

    /** BigDecimal version; kept as the primary public signature. */
    fun formatAsFraction(
        value: BigDecimal,
        maxDenominator: Int = 1000,
        mixedFraction: Boolean = false,
    ): String? {
        if (value.signum() == 0) return "0"
        val negative = value.signum() < 0
        val absValue = value.abs()
        if (absValue.stripTrailingZeros().scale() <= 0) return value.toPlainString()
        if (absValue < EPS) return null

        // Continued fraction convergents, with BigInteger numerator/denominator.
        var hPrev = BigInteger.ZERO; var kPrev = BigInteger.ONE
        var h = BigInteger.ONE; var k = BigInteger.ZERO
        var x = absValue
        val limit = BigInteger.valueOf(maxDenominator.toLong())

        while (true) {
            val a = x.setScale(0, RoundingMode.FLOOR).toBigInteger()
            if (a.signum() < 0) break
            val hNext = a * h + hPrev
            val kNext = a * k + kPrev
            if (kNext > limit) break

            hPrev = kPrev.also { kPrev = k }
            h = hNext; k = kNext

            val remainder = x.subtract(BigDecimal(a))
            if (remainder.signum() == 0) break
            x = ONE.divide(remainder, MC)
            val converged = absValue.subtract(BigDecimal(h).divide(BigDecimal(k), MC)).abs() < EPS
            if (converged) break
        }

        if (k.signum() == 0) return null
        val sign = if (negative) "−" else ""
        return if (!mixedFraction || h < k) {
            "$sign$h/$k"
        } else {
            val whole = h / k
            val rem = h % k
            if (rem.signum() == 0) "$sign$whole" else "$sign$whole $rem/$k"
        }
    }

    /** Convenience overload for Double callers (ViewModel transition). */
    fun formatAsFraction(
        value: Double,
        maxDenominator: Int = 1000,
        mixedFraction: Boolean = false,
    ): String? = formatAsFraction(BigDecimal.valueOf(value), maxDenominator, mixedFraction)

    private fun isOperatorChar(ch: Char) = ch in setOf('+', '−', '×', '÷', '^', '%', '-', '/', '*')
}

class CalculatorException(message: String) : Exception(message)
