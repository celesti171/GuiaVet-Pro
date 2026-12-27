package br.com.guiavetpro

import java.math.BigDecimal
import java.math.RoundingMode

enum class QuoteMode(val label: String, val unit: String) {
    AREA("Metro quadrado (m²)", "m²"),
    LINEAR("Metro linear (m)", "m"),
    ROLL("Rolo fechado (un)", "un")
}

data class QuoteResult(val quantity: BigDecimal, val total: BigDecimal)

object QuoteCalculator {
    fun decimal(text: String): BigDecimal {
        val normalized = text.trim().replace(',', '.')
        require(normalized.length <= 16 && normalized.matches(Regex("[0-9]+(\\.[0-9]+)?"))) {
            "Informe um número válido, sem separador de milhar."
        }
        return normalized.toBigDecimal()
    }

    fun calculate(mode: QuoteMode, width: BigDecimal, length: BigDecimal, price: BigDecimal,
                  waste: BigDecimal, extra: BigDecimal): QuoteResult {
        require(length > BigDecimal.ZERO && (mode != QuoteMode.AREA || width > BigDecimal.ZERO)) {
            "Informe dimensões ou quantidade maiores que zero."
        }
        require(price >= BigDecimal.ZERO && extra >= BigDecimal.ZERO) { "Os valores não podem ser negativos." }
        require(waste >= BigDecimal.ZERO && waste <= BigDecimal(100)) { "A sobra deve estar entre 0 e 100%." }
        val base = if (mode == QuoteMode.AREA) width * length else length
        val withWaste = base * (BigDecimal.ONE + waste.movePointLeft(2))
        val quantity = withWaste.setScale(if (mode == QuoteMode.ROLL) 0 else 2, RoundingMode.CEILING)
        return QuoteResult(quantity, (quantity * price + extra).setScale(2, RoundingMode.HALF_UP))
    }
}
