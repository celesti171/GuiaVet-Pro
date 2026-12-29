package br.com.guiavetpro

import java.math.BigDecimal

/** Consulta matemática à bula específica, não uma prescrição. */
object CatalogDoseCalculator {
    fun weight(input: String): BigDecimal {
        val raw = input.trim().replace(',', '.')
        require(raw.matches(Regex("[0-9]{1,4}(\\.[0-9]{1,2})?"))) {
            "Informe o peso em kg, com até duas casas decimais."
        }
        val weight = raw.toBigDecimal()
        require(weight > BigDecimal.ZERO) { "O peso deve ser maior que zero." }
        return weight
    }

    fun colossoMl(weight: BigDecimal): BigDecimal {
        require(weight > BigDecimal.ZERO) { "O peso deve ser maior que zero." }
        // Bula Ourofino: 10 mL por 100 kg, limitada a 50 mL.
        return weight.movePointLeft(1).min(BigDecimal("50")).stripTrailingZeros()
    }

    fun defenzaMg(weight: BigDecimal): Int {
        require(weight >= BigDecimal("2") && weight <= BigDecimal("56")) {
            "Fora da faixa desta calculadora (2 a 56 kg). Consulte o veterinário e a tabela da bula."
        }
        // Tabela oficial da MSD: limite superior inclusivo em cada faixa.
        return when {
            weight <= BigDecimal("4.5") -> 45
            weight <= BigDecimal("10") -> 100
            weight <= BigDecimal("20") -> 200
            weight <= BigDecimal("40") -> 400
            else -> 560
        }
    }
}
