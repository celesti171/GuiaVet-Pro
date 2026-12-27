package br.com.guiavetpro

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import org.json.JSONObject
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class CalculadoraActivity : ScreenActivity() {
    private var editing = false
    private val locale = Locale("pt", "BR")
    private val currency = NumberFormat.getCurrencyInstance(locale)
    private val quantityFormat = NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 2 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showQuotes()
    }
    @Deprecated("Compatibilidade com Android 6+")
    override fun onBackPressed() {
        if (editing) showQuotes() else super.onBackPressed()
    }

    private fun result(record: JSONObject): QuoteResult =
        QuoteCalculator.calculate(
            QuoteMode.valueOf(record.getString("mode")),
            QuoteCalculator.decimal(record.getString("width")),
            QuoteCalculator.decimal(record.getString("length")),
            QuoteCalculator.decimal(record.getString("price")),
            QuoteCalculator.decimal(record.getString("waste")),
            QuoteCalculator.decimal(record.getString("extra"))
        )

    private fun showQuotes() {
        editing = false
        page("Calculadora de telas")
        add(content, button("+ Novo orçamento") { form(null) })
        add(content, text("Orçamentos salvos", 20, ink, true), 22)
        val all = db.list(DatabaseHelper.QUOTE)
        if (all.isEmpty()) {
            val empty = card()
            add(empty, text("Nenhum orçamento salvo", 16, ink, true))
            add(empty, text("Crie um cálculo para guardar e compartilhar.", 14, muted), 6)
        }
        all.forEach { item ->
            val c = card()
            val mode = QuoteMode.valueOf(item.getString("mode"))
            val r = result(item)
            add(c, text(item.optString("name"), 19, ink, true))
            add(c, text(mode.label + "  ·  " + quantityFormat.format(r.quantity) + " " + mode.unit, 14, muted), 6)
            add(c, text(currency.format(r.total), 24, green, true), 8)
            actions(c, button("Editar", false) { form(item) }, button("WhatsApp") { share(item) })
            add(c, button("Excluir", false) {
                confirm("Excluir orçamento?", "Esta exclusão é permanente.") {
                    db.delete(DatabaseHelper.QUOTE, item.getString("id"))
                    showQuotes()
                }
            }, 8)
        }
    }

    private fun share(record: JSONObject) {
        val m = QuoteMode.valueOf(record.getString("mode"))
        val r = result(record)
        val dimensions = if (m == QuoteMode.AREA) "Largura: ${record.getString("width")} m\n" else ""
        val message = "Orçamento • GuiaVet Pro\n" +
            "${record.getString("name")}\nModo: ${m.label}\n" + dimensions +
            "Comprimento/quantidade: ${record.getString("length")}\n" +
            "Sobra: ${record.getString("waste")}%\n" +
            "Preço unitário: ${currency.format(BigDecimal(record.getString("price")))}\n" +
            "Extras: ${currency.format(BigDecimal(record.getString("extra")))}\n" +
            "Quantidade final: ${quantityFormat.format(r.quantity)} ${m.unit}\nTotal: ${currency.format(r.total)}"
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, message) }
        try {
            startActivity(Intent(send).setPackage("com.whatsapp"))
        } catch (_: ActivityNotFoundException) {
            try { startActivity(Intent(send).setPackage("com.whatsapp.w4b")) }
            catch (_: ActivityNotFoundException) { startActivity(Intent.createChooser(send, "Compartilhar orçamento")) }
        }
    }

    private fun form(existing: JSONObject?) {
        editing = true
        page(if (existing == null) "Novo orçamento" else "Editar orçamento", back = { showQuotes() })
        val c = card(top = 0)
        add(c, text("Dados da tela", 19, ink, true))
        val name = field(c, "Tipo / nome *", existing?.optString("name") ?: "", maxLength = 200)
        val initialMode = QuoteMode.entries.indexOfFirst { it.name == existing?.optString("mode") }.coerceAtLeast(0)
        val mode = choice(c, "Modo de cálculo", QuoteMode.entries.map { it.label }, initialMode)
        val widthBox = android.widget.LinearLayout(this).apply { orientation = android.widget.LinearLayout.VERTICAL }
        add(c, widthBox)
        val width = field(widthBox, "Largura / altura (m)", existing?.optString("width") ?: "1,8", numeric = true, maxLength = 16)
        val length = field(c, "Comprimento (m) / quantidade (un)", existing?.optString("length") ?: "10", numeric = true, maxLength = 16)
        val price = field(c, "Preço unitário (R$)", existing?.optString("price") ?: "18,50", numeric = true, maxLength = 16)
        val waste = field(c, "Sobra (%)", existing?.optString("waste") ?: "10", numeric = true, maxLength = 16)
        val extra = field(c, "Custos extras (R$)", existing?.optString("extra") ?: "0", numeric = true, maxLength = 16)
        val output = card()
        add(output, text("Estimativa", 13, muted, true))
        val qty = text("Qtd: 0", 16, ink, true)
        val total = text("R$ 0,00", 30, green, true)
        add(output, qty, 6); add(output, total, 4)
        val hint = text("", 13, muted)
        add(output, hint, 8)

        fun record(): JSONObject {
            val m = QuoteMode.entries[mode.selectedItemPosition]
            return JSONObject().apply {
                put("id", existing?.optString("id") ?: "")
                put("name", name.text.toString().trim())
                put("mode", m.name)
                put("width", if (m == QuoteMode.AREA) QuoteCalculator.decimal(width.text.toString()).toPlainString() else "0")
                put("length", QuoteCalculator.decimal(length.text.toString()).toPlainString())
                put("price", QuoteCalculator.decimal(price.text.toString()).toPlainString())
                put("waste", QuoteCalculator.decimal(waste.text.toString()).toPlainString())
                put("extra", QuoteCalculator.decimal(extra.text.toString()).toPlainString())
            }
        }
        fun refresh(showErrors: Boolean = false) {
            val m = QuoteMode.entries[mode.selectedItemPosition]
            widthBox.visibility = if (m == QuoteMode.AREA) View.VISIBLE else View.GONE
            hint.text = when (m) {
                QuoteMode.AREA -> "Largura × comprimento + sobra."
                QuoteMode.LINEAR -> "Comprimento + sobra."
                QuoteMode.ROLL -> "Quantidade + sobra, arredondada para rolos inteiros."
            }
            try {
                val r = result(record())
                qty.text = "Qtd: ${quantityFormat.format(r.quantity)} ${m.unit}"
                total.text = currency.format(r.total)
            } catch (e: IllegalArgumentException) {
                qty.text = "Qtd: —"; total.text = "R$ —"
                if (showErrors) notice(e.message ?: "Verifique os valores.")
            }
        }
        mode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { refresh() }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh() }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        }
        listOf(width, length, price, waste, extra).forEach { it.addTextChangedListener(watcher) }
        add(content, button("Calcular") { refresh(true) }, 12)
        add(content, button("Salvar orçamento") {
            try {
                val item = record()
                require(item.getString("name").isNotBlank()) { "Informe o tipo ou nome da tela." }
                result(item)
                db.save(DatabaseHelper.QUOTE, item)
                notice("Orçamento salvo.")
                showQuotes()
            } catch (e: Exception) { notice(e.message ?: "Não foi possível salvar.") }
        }, 8)
        refresh()
    }
}
