package br.com.guiavetpro

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogDoseCalculatorTest {
    private fun w(value: String) = CatalogDoseCalculator.weight(value)

    @Test fun decimalComma() { assertEquals(w("4.50"), w("4,50")) }
    @Test fun colossoVolume() {
        assertEquals("25", CatalogDoseCalculator.colossoMl(w("250")).toPlainString())
        assertEquals("32.55", CatalogDoseCalculator.colossoMl(w("325,5")).toPlainString())
    }
    @Test fun colossoMaximum() {
        assertEquals("50", CatalogDoseCalculator.colossoMl(w("500")).toPlainString())
        assertEquals("50", CatalogDoseCalculator.colossoMl(w("600")).toPlainString())
    }
    @Test fun defenzaAllBoundaries() {
        mapOf("2" to 45, "4,5" to 45, "4,51" to 100, "10" to 100, "10,01" to 200,
            "20" to 200, "20,01" to 400, "40" to 400, "40,01" to 560, "56" to 560)
            .forEach { (input, expected) -> assertEquals(expected, CatalogDoseCalculator.defenzaMg(w(input))) }
    }
    @Test(expected = IllegalArgumentException::class) fun rejectsZero() { w("0") }
    @Test(expected = IllegalArgumentException::class) fun rejectsNegative() { w("-5") }
    @Test(expected = IllegalArgumentException::class) fun rejectsInvalid() { w("NaN") }
    @Test(expected = IllegalArgumentException::class) fun rejectsTooManyDecimals() { w("4,555") }
    @Test(expected = IllegalArgumentException::class) fun defenzaTooLight() { CatalogDoseCalculator.defenzaMg(w("1,99")) }
    @Test(expected = IllegalArgumentException::class) fun defenzaTooHeavy() { CatalogDoseCalculator.defenzaMg(w("56,01")) }
    @Test(expected = IllegalArgumentException::class) fun colossoRejectsNegative() {
        CatalogDoseCalculator.colossoMl(BigDecimal("-100"))
    }
}
