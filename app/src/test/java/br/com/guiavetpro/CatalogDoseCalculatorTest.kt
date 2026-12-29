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

    @Test fun ivermectinProductsHaveIndependentRules() {
        val products = listOf(CatalogProduct.IVERMAX_GOLD, CatalogProduct.IVOMEC_GOLD,
            CatalogProduct.IVOMEC_INJETAVEL, CatalogProduct.IVERMIC, CatalogProduct.IVERMIN,
            CatalogProduct.BIOMECTINA, CatalogProduct.IVERMIC_SUPREMME, CatalogProduct.IVERMIC_AD3E)
        products.forEach { product ->
            val rule = product.rules.single { it.species == "Bovinos" }
            assertEquals("1 mL para cada 50 kg", rule.formula.description)
            assertEquals("6", (rule.formula as DoseFormula.Volume).amount(w("300")).toPlainString())
            org.junit.Assert.assertTrue(product.hasReference)
            org.junit.Assert.assertFalse(product.rules.any { it.species == "Equinos" })
        }
        assertEquals(8, products.size)
    }

    @Test fun speciesSpecificFormula() {
        val product = CatalogProduct.IVERMIC_AD3E
        val swine = product.rules.single { it.species == "Suínos" }.formula as DoseFormula.Volume
        val bovine = product.rules.single { it.species == "Bovinos" }.formula as DoseFormula.Volume
        assertEquals("1", swine.amount(w("33")).toPlainString())
        assertEquals("0.66", bovine.amount(w("33")).toPlainString())
        assertEquals("1.5151", swine.amount(w("50")).toPlainString())
        assertEquals(listOf("Bovinos"), CatalogProduct.IVOMEC_INJETAVEL.rules.map { it.species })
    }

    @Test fun unverifiedProductBlocked() {
        org.junit.Assert.assertTrue(CatalogProduct.REALPET.rules.isEmpty())
        org.junit.Assert.assertTrue(CatalogProduct.values().filter { it.hasReference }.all { it.rules.isNotEmpty() })
    }
    @Test(expected = IllegalArgumentException::class) fun rejectsUnderAge() {
        CatalogProduct.COLOSSO.rules.single().calculate(w("100"), 2)
    }
}
