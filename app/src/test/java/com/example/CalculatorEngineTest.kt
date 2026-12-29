package com.example

import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.domain.DecimalPrecision
import com.example.domain.EvalResult
import com.example.domain.NumberFormatStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculatorEngineTest {

    private fun evalRaw(expr: String): String {
        val result = CalculatorEngine.evaluate(expr)
        assertTrue("Expected success for '$expr' but got $result", result is EvalResult.Success)
        return (result as EvalResult.Success).rawString
    }

    @Test
    fun avoidsFloatingPointErrors() {
        assertEquals("0.3", evalRaw("0.1+0.2"))
        assertEquals("1", evalRaw("0.1+0.2+0.7"))
        assertEquals("0.06", evalRaw("0.2×0.3"))
    }

    @Test
    fun respectsOperatorPrecedence() {
        assertEquals("14", evalRaw("2+3×4"))
        assertEquals("20", evalRaw("(2+3)×4"))
        assertEquals("5", evalRaw("10−10÷2"))
    }

    @Test
    fun handlesSmartPercentages() {
        assertEquals("0.5", evalRaw("50%"))
        assertEquals("110", evalRaw("100+10%"))
        assertEquals("150", evalRaw("200−25%"))
        assertEquals("30", evalRaw("200×15%"))
        assertEquals("132", evalRaw("(100+20)+10%"))
    }

    @Test
    fun handlesImplicitMultiplicationAndAutoClose() {
        assertEquals("6", evalRaw("2(3)"))
        assertEquals("12", evalRaw("(2+1)(4)"))
        assertEquals("5", evalRaw("(2+3"))
    }

    @Test
    fun handlesDivideByZeroGracefully() {
        val result = CalculatorEngine.evaluate("12÷0")
        assertEquals(EvalResult.Error(CalcErrorType.DIVIDE_BY_ZERO), result)
    }

    @Test
    fun handlesLivePreviewTrimming() {
        val preview = CalculatorEngine.evaluatePreview("25+75×")
        assertTrue(preview is EvalResult.Success)
        assertEquals("100", (preview as EvalResult.Success).rawString)

        assertNull(CalculatorEngine.evaluatePreview("1234"))
        assertNull(CalculatorEngine.evaluatePreview(""))
    }

    @Test
    fun formatsMultiLocaleNumbers() {
        val value = BigDecimal("1234567.89")
        assertEquals(
            "1,234,567.89",
            CalculatorEngine.formatResult(value, NumberFormatStyle.US_COMMA_DOT, DecimalPrecision.AUTO)
        )
        assertEquals(
            "1 234 567.89",
            CalculatorEngine.formatResult(value, NumberFormatStyle.SPACE_DOT, DecimalPrecision.AUTO)
        )
        assertEquals(
            "1.234.567,89",
            CalculatorEngine.formatResult(value, NumberFormatStyle.EU_DOT_COMMA, DecimalPrecision.AUTO)
        )
        assertEquals(
            "1234567.89",
            CalculatorEngine.formatResult(value, NumberFormatStyle.PLAIN, DecimalPrecision.AUTO)
        )
    }

    @Test
    fun capsDecimalPrecisionProperly() {
        val result = (CalculatorEngine.evaluate("1÷3") as EvalResult.Success).value
        assertEquals(
            "0.33",
            CalculatorEngine.formatResult(result, NumberFormatStyle.US_COMMA_DOT, DecimalPrecision.TWO)
        )
        assertEquals(
            "0.3333",
            CalculatorEngine.formatResult(result, NumberFormatStyle.US_COMMA_DOT, DecimalPrecision.FOUR)
        )
    }

    @Test
    fun handlesSignToggleAndParenthesesSmartly() {
        assertEquals("−42", CalculatorEngine.toggleSign("42"))
        assertEquals("42", CalculatorEngine.toggleSign("−42"))
        assertEquals("5+(−3", CalculatorEngine.toggleSign("5+3"))
        assertEquals("5+3", CalculatorEngine.toggleSign("5+(−3"))

        assertEquals("(", CalculatorEngine.toggleParenthesis(""))
        assertEquals("(2+3)", CalculatorEngine.toggleParenthesis("(2+3"))
        assertEquals("2×(", CalculatorEngine.toggleParenthesis("2"))
    }
}
