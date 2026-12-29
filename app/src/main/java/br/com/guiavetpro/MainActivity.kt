package br.com.guiavetpro

import android.content.Intent
import android.graphics.Color
import android.os.Bundle

class MainActivity : ScreenActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        page("GuiaVet Pro", home = true)
        val hero = card(top = 0).apply { background = rounded(Color.rgb(20, 83, 45), 18) }
        add(hero, text("Seu guia veterinário", 26, Color.WHITE, true))
        add(hero, text("Consulte medicamentos, cálculos pela bula e orçamentos de telas.", 15, Color.rgb(220, 252, 231)), 8)
        add(content, text("Ferramentas", 19, ink, true), 24)

        val medicines = card()
        add(medicines, text("Medicamentos", 20, ink, true))
        add(medicines, text("${CatalogProduct.values().size} produtos no catálogo  •  ${db.list(DatabaseHelper.MEDICINE).size} fichas pessoais", 14, muted), 5)
        add(medicines, text("Consulte bulas, imagens e calculadoras de referência. Organize suas fichas e favoritos.", 15, muted), 6)
        add(medicines, button("Abrir medicamentos") {
            startActivity(Intent(this, MedicamentosActivity::class.java))
        }, 14)

        val doses = card()
        add(doses, text("Calculadora veterinária", 20, ink, true))
        add(doses, text("Escolha a marca e espécie para consultar o cálculo conforme a bula.", 15, muted), 6)
        add(doses, button("Calcular pela bula") {
            startActivity(Intent(this, MedicamentosActivity::class.java).putExtra("dose_only", true))
        }, 12)

        val q = card()
        add(q, text("Calculadora de telas", 20, ink, true))
        add(q, text("${db.list(DatabaseHelper.QUOTE).size} orçamentos salvos", 14, muted), 5)
        add(q, text("Calcule por metro quadrado, metro linear ou rolo fechado.", 15, muted), 6)
        add(q, button("Abrir calculadora") {
            startActivity(Intent(this, CalculadoraActivity::class.java))
        }, 14)

        val admin = card()
        add(admin, text("Administração", 20, ink, true))
        add(admin, text("Painel protegido por PIN, com backup completo e informações de versão.", 14, muted), 6)
        add(admin, button("Abrir painel administrativo", false) {
            startActivity(Intent(this, AdminActivity::class.java))
        }, 12)

        add(content, text("Dados armazenados neste aparelho. O guia não substitui avaliação veterinária.", 13, muted), 20)
    }
}
