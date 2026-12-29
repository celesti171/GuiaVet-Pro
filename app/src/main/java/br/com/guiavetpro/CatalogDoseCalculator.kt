package br.com.guiavetpro

import java.math.BigDecimal
import java.math.RoundingMode

/** Regras de consulta matemática da bula, por produto e espécie. Não prescreve tratamentos. */
sealed class DoseFormula {
    abstract val description: String
    abstract fun result(weight: BigDecimal): String

    data class Volume(val ml: BigDecimal, val baseKg: BigDecimal, val maxMl: BigDecimal? = null) : DoseFormula() {
        init { require(ml > BigDecimal.ZERO && baseKg > BigDecimal.ZERO && (maxMl == null || maxMl > BigDecimal.ZERO)) }
        override val description: String get() =
            "${format(ml)} mL para cada ${format(baseKg)} kg" +
                (maxMl?.let { " • máximo total: ${format(it)} mL" } ?: "")

        fun amount(weight: BigDecimal): BigDecimal {
            require(weight > BigDecimal.ZERO && weight < BigDecimal("10000")) { "Informe um peso válido." }
            val calculated = weight.multiply(ml).divide(baseKg, 4, RoundingMode.DOWN)
            val amount = maxMl?.let { calculated.min(it) } ?: calculated
            require(amount > BigDecimal.ZERO) { "Volume abaixo da precisão desta consulta. Consulte um veterinário." }
            return amount.stripTrailingZeros()
        }
        override fun result(weight: BigDecimal): String {
            val value = amount(weight)
            val exact = maxMl?.let { weight.multiply(ml) >= it.multiply(baseKg) } == true || value.multiply(baseKg).compareTo(weight.multiply(ml)) == 0
            return "Volume matemático ${if (exact) "de referência" else "aproximado (truncado)"}: ${format(value)} mL"
        }
    }

    object DefenzaTable : DoseFormula() {
        override val description = "1 comprimido na apresentação correspondente à faixa de peso da bula (2 a 56 kg)."
        fun strength(weight: BigDecimal): Int {
            require(weight >= BigDecimal("2") && weight <= BigDecimal("56")) {
                "Peso fora da faixa desta calculadora. Confira a bula e consulte o médico-veterinário."
            }
            return when {
                weight <= BigDecimal("4.5") -> 45
                weight <= BigDecimal("10") -> 100
                weight <= BigDecimal("20") -> 200
                weight <= BigDecimal("40") -> 400
                else -> 560
            }
        }
        override fun result(weight: BigDecimal) = "Apresentação de referência: 1 comprimido de ${strength(weight)} mg"
    }

    companion object {
        fun format(n: BigDecimal) = n.stripTrailingZeros().toPlainString().replace('.', ',')
    }
}

data class DoseRule(
    val species: String,
    val formula: DoseFormula,
    val route: String,
    val minAge: Int? = null,
    val ageUnit: String = "",
    val confirmations: List<String> = emptyList()
) {
    fun calculate(weight: BigDecimal, age: Int?): String {
        if (minAge != null) require(age != null && age >= minAge) { "Idade mínima: $minAge $ageUnit." }
        return formula.result(weight)
    }
}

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

    fun volume(ml: String, baseKg: String, maxMl: String? = null) =
        DoseFormula.Volume(BigDecimal(ml), BigDecimal(baseKg), maxMl?.let { BigDecimal(it) })

    // Métodos preservados para os testes de regressão da versão anterior.
    fun colossoMl(weight: BigDecimal) = volume("10", "100", "50").amount(weight)
    fun defenzaMg(weight: BigDecimal) = DoseFormula.DefenzaTable.strength(weight)
}
