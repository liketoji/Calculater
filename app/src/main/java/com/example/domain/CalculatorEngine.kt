package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

/**
 * Exact BigDecimal recursive-descent calculator engine.
 * Canonical internal expression symbols:
 *   digits '0'..'9', decimal '.', plus '+', minus '−', multiply '×', divide '÷',
 *   percent '%', parentheses '(' and ')'.
 */
object CalculatorEngine {

    const val PLUS = '+'
    const val MINUS = '−'
    const val MULTIPLY = '×'
    const val DIVIDE = '÷'
    const val PERCENT = '%'
    const val OPEN_PAREN = '('
    const val CLOSE_PAREN = ')'
    const val DECIMAL = '.'

    private val MATH_CTX = MathContext(34, RoundingMode.HALF_UP)
    private val HUNDRED = BigDecimal("100")
    private val MAX_ABS_VALUE = BigDecimal("1E+100")
    private val SCI_HIGH_THRESHOLD = BigDecimal("1E+12")
    private val SCI_LOW_THRESHOLD = BigDecimal("1E-7")
    private const val MAX_EXPRESSION_LENGTH = 120
    private const val MAX_DISPLAY_FRACTION_AUTO = 10

    fun isOperator(ch: Char): Boolean =
        ch == PLUS || ch == MINUS || ch == MULTIPLY || ch == DIVIDE

    fun isHighPrecedence(ch: Char): Boolean =
        ch == MULTIPLY || ch == DIVIDE

    fun appendDigit(expr: String, digit: Char): String {
        if (expr.length >= MAX_EXPRESSION_LENGTH) return expr
        if (digit !in '0'..'9') return expr

        val last = expr.lastOrNull()
        val withImplicitMul = if (last == CLOSE_PAREN || last == PERCENT) {
            "$expr$MULTIPLY"
        } else {
            expr
        }

        val currentSegment = extractLastNumberSegment(withImplicitMul)
        // Avoid awkward leading zeros like "00" or "05" -> replace with "5"
        if (currentSegment == "0" && !currentSegment.contains(DECIMAL)) {
            return if (digit == '0') {
                withImplicitMul
            } else {
                withImplicitMul.dropLast(1) + digit
            }
        }
        return withImplicitMul + digit
    }

    fun appendDecimal(expr: String): String {
        if (expr.length >= MAX_EXPRESSION_LENGTH) return expr
        val last = expr.lastOrNull()
        if (last == null || isOperator(last) || last == OPEN_PAREN) {
            return "${expr}0$DECIMAL"
        }
        if (last == CLOSE_PAREN || last == PERCENT) {
            return "${expr}${MULTIPLY}0$DECIMAL"
        }
        val currentSegment = extractLastNumberSegment(expr)
        if (currentSegment.contains(DECIMAL)) return expr
        return expr + DECIMAL
    }

    fun appendOperator(expr: String, op: Char): String {
        if (!isOperator(op)) return expr
        if (expr.isEmpty()) {
            // Only allow starting with minus for negative numbers
            return if (op == MINUS) "$MINUS" else ""
        }
        val last = expr.last()
        if (last == OPEN_PAREN) {
            return if (op == MINUS) "$expr$MINUS" else expr
        }
        if (expr == "$MINUS") {
            return if (op == MINUS) expr else ""
        }
        // Prevent replacing "(−" with another binary operator
        if (last == MINUS && expr.length >= 2 && expr[expr.length - 2] == OPEN_PAREN) {
            return expr
        }
        if (isOperator(last)) {
            return if (expr.length >= MAX_EXPRESSION_LENGTH) expr else expr.dropLast(1) + op
        }
        if (expr.length >= MAX_EXPRESSION_LENGTH) return expr
        val trimmed = if (last == DECIMAL) expr.dropLast(1) else expr
        return trimmed + op
    }

    fun appendPercent(expr: String): String {
        if (expr.isEmpty() || expr.length >= MAX_EXPRESSION_LENGTH) return expr
        val last = expr.last()
        if (last.isDigit() || last == CLOSE_PAREN || last == PERCENT) {
            return expr + PERCENT
        }
        if (last == DECIMAL && expr.length >= 2 && expr[expr.length - 2].isDigit()) {
            return expr.dropLast(1) + PERCENT
        }
        return expr
    }

    fun toggleParenthesis(expr: String): String {
        if (expr.length >= MAX_EXPRESSION_LENGTH) return expr
        val openCount = expr.count { it == OPEN_PAREN }
        val closeCount = expr.count { it == CLOSE_PAREN }
        val balance = openCount - closeCount
        val last = expr.lastOrNull()

        return when {
            last == null || isOperator(last) || last == OPEN_PAREN -> {
                "$expr$OPEN_PAREN"
            }
            balance > 0 && (last.isDigit() || last == CLOSE_PAREN || last == PERCENT || last == DECIMAL) -> {
                val base = if (last == DECIMAL) expr.dropLast(1) else expr
                "$base$CLOSE_PAREN"
            }
            else -> {
                val base = if (last == DECIMAL) expr.dropLast(1) else expr
                "$base$MULTIPLY$OPEN_PAREN"
            }
        }
    }

    fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "$MINUS"
        if (expr == "$MINUS") return ""

        // If the expression is just a simple negative number like "−42.5"
        if (expr.startsWith(MINUS) && expr.drop(1).all { it.isDigit() || it == DECIMAL }) {
            return expr.drop(1)
        }
        // If expression ends with a parenthesized negative number like "(−42.5"
        val lastNegGroup = Regex("\\($MINUS(\\d*\\.?\\d*)$").find(expr)
        if (lastNegGroup != null) {
            return expr.substring(0, lastNegGroup.range.first) + lastNegGroup.groupValues[1]
        }
        // If expression ends with a closed parenthesized negative number like "(−42.5)"
        val lastClosedNeg = Regex("\\($MINUS(\\d+\\.?\\d*)\\)$").find(expr)
        if (lastClosedNeg != null) {
            return expr.substring(0, lastClosedNeg.range.first) + lastClosedNeg.groupValues[1]
        }

        val last = expr.last()
        if (isOperator(last) || last == OPEN_PAREN) {
            return if (expr.length + 2 <= MAX_EXPRESSION_LENGTH) "$expr$OPEN_PAREN$MINUS" else expr
        }

        // Wrap trailing number segment in "(−number"
        val startIndex = findLastNumberStartIndex(expr)
        if (startIndex >= 0 && startIndex < expr.length) {
            val prefix = expr.substring(0, startIndex)
            val number = expr.substring(startIndex)
            if (prefix.isEmpty()) {
                return "$MINUS$number"
            }
            if (prefix.endsWith(OPEN_PAREN) && number.isNotEmpty()) {
                return "$prefix$MINUS$number"
            }
            return "$prefix$OPEN_PAREN$MINUS$number"
        }
        return expr
    }

    fun backspace(expr: String): String {
        if (expr.isEmpty()) return ""
        return expr.dropLast(1)
    }

    fun hasUnclosedParens(expr: String): Int {
        val open = expr.count { it == OPEN_PAREN }
        val close = expr.count { it == CLOSE_PAREN }
        return (open - close).coerceAtLeast(0)
    }

    /**
     * Evaluates an expression strictly (for pressing '=').
     */
    fun evaluate(expression: String): EvalResult {
        val cleaned = normalizeForEval(expression, stripTrailingOperators = false)
        if (cleaned.isEmpty()) return EvalResult.Error(CalcErrorType.SYNTAX)
        if (isOperator(cleaned.last()) || cleaned.last() == OPEN_PAREN) {
            return EvalResult.Error(CalcErrorType.SYNTAX)
        }
        return runParser(cleaned)
    }

    /**
     * Evaluates a live preview while typing. Returns null if the expression is empty
     * or only a single plain number with no operator/percent/parenthesis.
     */
    fun evaluatePreview(expression: String): EvalResult? {
        if (expression.isBlank()) return null
        val cleaned = normalizeForEval(expression, stripTrailingOperators = true)
        if (cleaned.isEmpty()) return null

        // Don't clutter display with preview if user just typed a plain single number like "123"
        val hasAction = cleaned.drop(if (cleaned.startsWith(MINUS)) 1 else 0)
            .any { isOperator(it) || it == PERCENT || it == OPEN_PAREN || it == CLOSE_PAREN }
        if (!hasAction) return null

        return when (val res = runParser(cleaned)) {
            is EvalResult.Success -> res
            is EvalResult.Error -> {
                if (res.type == CalcErrorType.DIVIDE_BY_ZERO || res.type == CalcErrorType.OVERFLOW) {
                    res
                } else {
                    null
                }
            }
        }
    }

    private fun runParser(input: String): EvalResult {
        return try {
            val parser = Parser(input)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return EvalResult.Error(CalcErrorType.INVALID)
            }
            if (result.abs() >= MAX_ABS_VALUE) {
                return EvalResult.Error(CalcErrorType.OVERFLOW)
            }
            val normalized = cleanZero(result)
            EvalResult.Success(normalized, bigDecimalToPlainRaw(normalized))
        } catch (_: DivideByZeroException) {
            EvalResult.Error(CalcErrorType.DIVIDE_BY_ZERO)
        } catch (_: OverflowException) {
            EvalResult.Error(CalcErrorType.OVERFLOW)
        } catch (_: ArithmeticException) {
            EvalResult.Error(CalcErrorType.OVERFLOW)
        } catch (_: Exception) {
            EvalResult.Error(CalcErrorType.INVALID)
        }
    }

    private fun normalizeForEval(raw: String, stripTrailingOperators: Boolean): String {
        var s = raw
            .replace(" ", "")
            .replace("*", "$MULTIPLY")
            .replace("/", "$DIVIDE")
            .replace("-", "$MINUS")

        if (stripTrailingOperators) {
            while (s.isNotEmpty() && (isOperator(s.last()) || s.last() == OPEN_PAREN || s.last() == DECIMAL)) {
                s = s.dropLast(1)
            }
        }
        if (s.isEmpty()) return ""

        // Insert implicit multiplication:
        //   2( -> 2×( ,  )( -> )×( ,  )2 -> )×2 ,  %2 -> %×2 ,  %( -> %×(
        val sb = StringBuilder(s.length + 8)
        for (i in s.indices) {
            val c = s[i]
            if (i > 0) {
                val prev = s[i - 1]
                val needsMul = (prev.isDigit() && c == OPEN_PAREN) ||
                    (prev == CLOSE_PAREN && (c.isDigit() || c == OPEN_PAREN || c == DECIMAL)) ||
                    (prev == PERCENT && (c.isDigit() || c == OPEN_PAREN || c == DECIMAL))
                if (needsMul) sb.append(MULTIPLY)
            }
            sb.append(c)
        }

        // Auto-close any open parentheses
        var balance = 0
        for (c in sb) {
            if (c == OPEN_PAREN) balance++
            else if (c == CLOSE_PAREN) balance--
        }
        repeat(balance.coerceAtLeast(0)) {
            sb.append(CLOSE_PAREN)
        }
        return sb.toString()
    }

    fun bigDecimalToPlainRaw(value: BigDecimal): String {
        val clean = cleanZero(value)
        val stripped = clean.stripTrailingZeros()
        return if (stripped.compareTo(BigDecimal.ZERO) == 0) "0" else stripped.toPlainString()
    }

    private fun cleanZero(value: BigDecimal): BigDecimal {
        return if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            val rounded = value.round(MathContext(20, RoundingMode.HALF_UP)).stripTrailingZeros()
            if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded
        }
    }

    /**
     * Formats an evaluated BigDecimal string according to user's comfort preferences.
     */
    fun formatResult(
        rawValue: BigDecimal,
        format: NumberFormatStyle,
        precision: DecimalPrecision
    ): String {
        val zeroCleaned = if (rawValue.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rawValue
        val absVal = zeroCleaned.abs()

        val useScientific = absVal > BigDecimal.ZERO &&
            (absVal >= SCI_HIGH_THRESHOLD || absVal < SCI_LOW_THRESHOLD)

        if (useScientific) {
            val sci = zeroCleaned.round(MathContext(8, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toEngineeringString()
                .replace('.', format.decimalSeparator)
            return if (zeroCleaned < BigDecimal.ZERO) {
                "$MINUS${sci.removePrefix("-")}"
            } else sci
        }

        val maxScale = precision.maxFractionDigits ?: MAX_DISPLAY_FRACTION_AUTO
        val adjusted = zeroCleaned.setScale(maxScale, RoundingMode.HALF_UP)
        val plain = if (precision == DecimalPrecision.AUTO) {
            val stripped = adjusted.stripTrailingZeros()
            if (stripped.compareTo(BigDecimal.ZERO) == 0) "0" else stripped.toPlainString()
        } else {
            val formatted = adjusted.toPlainString()
            if (precision.maxFractionDigits != null && adjusted.compareTo(BigDecimal.ZERO) == 0) {
                "0"
            } else {
                // Trim trailing zeros beyond actual value only if exact integer?
                // When user explicitly picks 2, 4, or 8 decimal places, keep clean precision
                // up to that cap — or fixed for currency feel when 2 is chosen?
                // Keeping up to N decimals stripped makes 2 + 2 = 4 instead of 4.00000000 while capping 1÷3 = 0.3333!
                // Wait: for "2" specifically, showing 4.00 vs 4? Capped-stripped is friendlier for general math.
                val stripped = adjusted.stripTrailingZeros()
                if (stripped.compareTo(BigDecimal.ZERO) == 0) "0" else stripped.toPlainString()
            }
        }

        return formatNumericString(plain, format)
    }

    /**
     * Formats an in-progress typed expression cleanly (grouping integers & respecting locale decimal separator).
     */
    fun formatExpression(expr: String, format: NumberFormatStyle): String {
        if (expr.isEmpty()) return ""
        val out = StringBuilder(expr.length + 12)
        val numBuf = StringBuilder()

        fun flushNumber() {
            if (numBuf.isNotEmpty()) {
                out.append(formatNumericString(numBuf.toString(), format))
                numBuf.setLength(0)
            }
        }

        for (c in expr) {
            if (c.isDigit() || c == DECIMAL) {
                numBuf.append(c)
            } else {
                flushNumber()
                out.append(c)
            }
        }
        flushNumber()
        return out.toString()
    }

    private fun formatNumericString(raw: String, format: NumberFormatStyle): String {
        val isNeg = raw.startsWith('-') || raw.startsWith(MINUS)
        val body = if (isNeg) raw.drop(1) else raw
        val dotIndex = body.indexOf('.')
        val intPart = if (dotIndex >= 0) body.substring(0, dotIndex) else body
        val fracPart = if (dotIndex >= 0) body.substring(dotIndex + 1) else null

        val groupedInt = if (format.groupingSeparator != null && intPart.length > 3) {
            val sb = StringBuilder(intPart.length + intPart.length / 3)
            var count = 0
            for (i in intPart.length - 1 downTo 0) {
                if (count > 0 && count % 3 == 0) {
                    sb.append(format.groupingSeparator)
                }
                sb.append(intPart[i])
                count++
            }
            sb.reverse().toString()
        } else {
            intPart
        }

        return buildString {
            if (isNeg) append(MINUS)
            append(groupedInt)
            if (dotIndex >= 0) {
                append(format.decimalSeparator)
                append(fracPart ?: "")
            }
        }
    }

    private fun extractLastNumberSegment(expr: String): String {
        val start = findLastNumberStartIndex(expr)
        return if (start >= 0) expr.substring(start) else ""
    }

    private fun findLastNumberStartIndex(expr: String): Int {
        var idx = expr.length
        while (idx > 0) {
            val ch = expr[idx - 1]
            if (ch.isDigit() || ch == DECIMAL) {
                idx--
            } else {
                break
            }
        }
        return idx
    }

    /**
     * Checks if the expression is currently safe to save as a meaningful calculation
     * (i.e., contains at least one operator or percentage, not just "5 = 5").
     */
    fun isMeaningfulCalculation(expr: String): Boolean {
        val body = if (expr.startsWith(MINUS)) expr.drop(1) else expr
        return body.any { isOperator(it) || it == PERCENT }
    }

    fun safeBigDecimal(raw: String): BigDecimal? = try {
        BigDecimal(raw.replace(MINUS, '-'))
    } catch (_: Exception) {
        null
    }

    fun isWholeNumberEqual(a: BigDecimal, b: BigDecimal): Boolean {
        return abs(a.compareTo(b)) == 0
    }

    private class DivideByZeroException : RuntimeException()
    private class OverflowException : RuntimeException()

    private class TermValue(val value: BigDecimal, val wasPercent: Boolean)

    private class Parser(private val src: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= src.length

        private fun peek(): Char? = if (pos < src.length) src[pos] else null

        private fun consume(): Char = src[pos++]

        /**
         * Handles + and − with standard real-world calculator percentage semantics:
         *   A + B%  => A + (A * B / 100)
         *   A − B%  => A - (A * B / 100)
         */
        fun parseExpression(): BigDecimal {
            var left = parseTerm().value
            while (peek() == PLUS || peek() == MINUS) {
                val op = consume()
                val rightTerm = parseTerm()
                val rightVal = if (rightTerm.wasPercent) {
                    left.multiply(rightTerm.value, MATH_CTX)
                } else {
                    rightTerm.value
                }
                left = if (op == PLUS) {
                    left.add(rightVal, MATH_CTX)
                } else {
                    left.subtract(rightVal, MATH_CTX)
                }
                checkBounds(left)
            }
            return left
        }

        /**
         * Handles × and ÷.
         */
        private fun parseTerm(): TermValue {
            var leftTerm = parseFactor()
            var value = leftTerm.value
            var anyMulDiv = false
            while (peek() == MULTIPLY || peek() == DIVIDE) {
                anyMulDiv = true
                val op = consume()
                val rightTerm = parseFactor()
                value = if (op == MULTIPLY) {
                    value.multiply(rightTerm.value, MATH_CTX)
                } else {
                    if (rightTerm.value.compareTo(BigDecimal.ZERO) == 0) {
                        throw DivideByZeroException()
                    }
                    value.divide(rightTerm.value, MATH_CTX)
                }
                checkBounds(value)
            }
            return TermValue(value, wasPercent = !anyMulDiv && leftTerm.wasPercent)
        }

        /**
         * Handles unary ±, parentheses, numeric literals, and trailing '%' operators.
         */
        private fun parseFactor(): TermValue {
            var sign = 1
            while (peek() == PLUS || peek() == MINUS) {
                if (consume() == MINUS) sign = -sign
            }

            val base = when {
                peek() == OPEN_PAREN -> {
                    consume() // '('
                    val inner = parseExpression()
                    if (peek() != CLOSE_PAREN) {
                        throw IllegalArgumentException("Expected closing parenthesis")
                    }
                    consume() // ')'
                    inner
                }
                peek()?.isDigit() == true || peek() == DECIMAL -> {
                    parseNumber()
                }
                else -> throw IllegalArgumentException("Unexpected token at index $pos")
            }

            var result = if (sign < 0) base.negate() else base
            var wasPercent = false
            while (peek() == PERCENT) {
                consume()
                result = result.divide(HUNDRED, MATH_CTX)
                wasPercent = true
            }
            checkBounds(result)
            return TermValue(result, wasPercent)
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var hasDot = false
            while (peek() != null) {
                val c = peek()!!
                if (c.isDigit()) {
                    consume()
                } else if (c == DECIMAL && !hasDot) {
                    hasDot = true
                    consume()
                } else {
                    break
                }
            }
            val token = src.substring(start, pos)
            if (token.isEmpty() || token == ".") {
                throw IllegalArgumentException("Invalid number")
            }
            return BigDecimal(token)
        }

        private fun checkBounds(value: BigDecimal) {
            if (value.abs() >= MAX_ABS_VALUE) {
                throw OverflowException()
            }
        }
    }
}
