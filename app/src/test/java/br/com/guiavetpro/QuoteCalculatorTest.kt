package br.com.guiavetpro

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class QuoteCalculatorTest {
    private fun d(s: String) = BigDecimal(s)
    @Test fun areaWithWaste() {
        val r = QuoteCalculator.calculate(QuoteMode.AREA, d("1.8"), d("10"), d("18.50"), d("10"), d("0"))
        assertEquals(d("19.80"), r.quantity)
        assertEquals(d("366.30"), r.total)
    }
    @Test fun linearWithExtras() {
        val r = QuoteCalculator.calculate(QuoteMode.LINEAR, d("0"), d("10"), d("5"), d("10"), d("12"))
        assertEquals(d("11.00"), r.quantity)
        assertEquals(d("67.00"), r.total)
    }
    @Test fun rollsRoundUp() {
        val r = QuoteCalculator.calculate(QuoteMode.ROLL, d("0"), d("3"), d("100"), d("10"), d("15"))
        assertEquals(d("4"), r.quantity)
        assertEquals(d("415.00"), r.total)
    }
    @Test fun decimalComma() { assertEquals(d("18.50"), QuoteCalculator.decimal("18,50")) }
    @Test(expected = IllegalArgumentException::class)
    fun wasteOutOfRange() {
        QuoteCalculator.calculate(QuoteMode.AREA, d("1"), d("1"), d("1"), d("101"), d("0"))
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegative() { QuoteCalculator.decimal("-1") }
}
