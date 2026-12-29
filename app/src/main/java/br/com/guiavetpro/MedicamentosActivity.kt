package br.com.guiavetpro

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.text.Normalizer
import java.util.Locale

class MedicamentosActivity : ScreenActivity() {
    private val doseOnly get() = intent.getBooleanExtra("dose_only", false)
    private var editing = false
    private var search = ""
    private var category = "Todas"
    private var favoritesOnly = false
    private var draftPhoto = ""
    private var photoStatus: TextView? = null
    private var photoPreview: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showList()
    }
    @Deprecated("Compatibilidade com Android 6+")
    override fun onBackPressed() {
        if (editing) showList() else super.onBackPressed()
    }

    private fun normalized(value: String) = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)

    private fun showList() {
        editing = false
        photoStatus = null
        photoPreview = null
        if (doseOnly) { showDoseList(); return }
        page("Medicamentos")
        add(content, button("+ Cadastrar medicamento") { form(null) })
        actions(content, button("Importar JSON", false) {
            pick(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "application/json" }, IMPORT)
        }, button("Exportar JSON", false) {
            pick(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "guiavet-medicamentos.json")
            }, EXPORT)
        })
        val filter = card()
        val query = field(filter, "Pesquisar", search, maxLength = 200)
        query.hint = "Nome, princípio ativo ou uso"
        val categories = listOf("Todas") + (db.list(DatabaseHelper.MEDICINE).map {
            it.optString("category").ifBlank { "Sem categoria" }
        } + CatalogProduct.values().map { it.category }).distinct().sorted().filter { it != "Todas" }
        if (category !in categories) category = "Todas"
        val spinner = choice(filter, "Categoria", categories, categories.indexOf(category))
        val favorites = CheckBox(this).apply {
            text = "Somente favoritos"; isChecked = favoritesOnly
        }
        add(filter, favorites, 6)
        val count = text("", 16, ink, true)
        add(content, count, 18)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        add(content, rows)

        fun update() {
            rows.removeAllViews()
            val items = db.list(DatabaseHelper.MEDICINE).filter {
                val searchable = normalized(listOf("name", "active", "uses").joinToString(" ") { key -> it.optString(key) })
                searchable.contains(normalized(search)) &&
                    (category == "Todas" || category == it.optString("category").ifBlank { "Sem categoria" }) &&
                    (!favoritesOnly || it.optBoolean("favorite"))
            }
            val catalog = CatalogProduct.values().filter { product ->
                !favoritesOnly && (category == "Todas" || category == product.category) &&
                    normalized(listOf(product.title, product.aliases, product.active, product.uses, product.species)
                        .joinToString(" ")).contains(normalized(search))
            }
            count.text = "${catalog.size} no catálogo  •  ${items.size} fichas pessoais"
            if (catalog.isNotEmpty()) {
                add(rows, text("Catálogo inicial", 19, ink, true), 10)
                catalog.forEach { product -> catalogCard(rows, product) }
            }
            if (items.isNotEmpty()) add(rows, text("Meus medicamentos", 19, ink, true), 18)
            if (items.isEmpty() && catalog.isEmpty()) {
                val empty = card(rows)
                add(empty, text("Nenhum medicamento encontrado", 16, ink, true))
                add(empty, text("Cadastre uma ficha ou altere os filtros.", 14, muted), 6)
            }
            items.forEach { record ->
                val c = card(rows)
                val title = (if (record.optBoolean("favorite")) "★  " else "") + record.optString("name")
                add(c, text(title, 19, ink, true))
                add(c, text(record.optString("active"), 15, green, true), 4)
                add(c, text(record.optString("category").ifBlank { "Sem categoria" }, 13, muted), 5)
                val use = text(record.optString("uses"), 14, ink).apply { maxLines = 3; ellipsize = android.text.TextUtils.TruncateAt.END }
                add(c, use, 5)
                actions(c, button("Ver ficha", false) { details(record) }, button("Editar", false) { form(record) })
                add(c, button(if (record.optBoolean("favorite")) "Remover favorito" else "Adicionar favorito", false) {
                    record.put("favorite", !record.optBoolean("favorite"))
                    db.save(DatabaseHelper.MEDICINE, record)
                    update()
                }, 8)
                add(c, button("Excluir", false) {
                    confirm("Excluir medicamento?", "A ficha e a foto local serão removidas.") {
                        db.delete(DatabaseHelper.MEDICINE, record.getString("id"))
                        showList()
                    }
                }, 8)
            }
        }

        query.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                search = s?.toString() ?: ""; update()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                category = categories[position]; update()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        favorites.setOnCheckedChangeListener { _, checked -> favoritesOnly = checked; update() }
        update()
    }

    private fun imageView(parent: LinearLayout): ImageView = ImageView(this).apply {
        adjustViewBounds = false
        scaleType = ImageView.ScaleType.FIT_CENTER
        contentDescription = "Foto do medicamento"
        setBackgroundColor(backgroundColor)
        parent.addView(this, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(180)).apply {
            topMargin = dp(12)
        })
    }

    private fun catalogCard(parent: LinearLayout, product: CatalogProduct) {
        val c = card(parent)
        add(c, text(product.status, 13, if (product == CatalogProduct.COLOSSO) green else muted, true))
        add(c, text(product.title, 20, ink, true), 6)
        add(c, text(product.active, 15, green, true), 4)
        add(c, text("${product.category}  •  ${product.species}", 14, muted), 5)
        actions(c, button("Ver ficha", false) { catalogDetails(product) }, button("Calculadora", false) { showDoseScreen(product) })
    }

    private fun catalogDetails(product: CatalogProduct) {
        editing = true
        page("Ficha do catálogo", back = { showList() })
        val hero = card(top = 0)
        add(hero, text(product.status, 13, if (product == CatalogProduct.COLOSSO) green else muted, true))
        add(hero, text(product.title, 25, ink, true), 6)
        add(hero, text(product.active, 17, green, true), 4)
        if (product.photoUrl.isNotBlank()) {
            val preview = imageView(hero)
            val status = text("Imagem oficial: ${product.photoCredit}", 12, muted)
            add(hero, status, 6)
            fun loadPhoto() {
                status.text = "Carregando imagem oficial…"
                Thread {
                    try {
                        val bitmap = PhotoTools.loadUrl(product.photoUrl)
                        runOnUiThread {
                            if (!isDestroyed && preview.isAttachedToWindow) {
                                preview.setImageBitmap(bitmap)
                                status.text = product.photoCredit
                            } else bitmap.recycle()
                        }
                    } catch (_: Exception) {
                        runOnUiThread {
                            if (!isDestroyed && preview.isAttachedToWindow) {
                                status.text = "Imagem indisponível. Requer internet. Fonte: ${product.photoCredit}."
                            }
                        }
                    }
                }.start()
            }
            add(hero, button("Carregar imagem oficial", false) { loadPhoto() }, 8)
            loadPhoto()
        } else {
            add(hero, text("Foto individual da apresentação ainda não disponível.", 14, muted), 12)
        }
        val info = card()
        listOf("Espécie" to product.species, "Categoria" to product.category, "Indicações" to product.uses,
            "Via / apresentação" to product.administration, "Cuidados" to product.warnings,
            "Carência" to product.withdrawal).forEach { (title, value) ->
            add(info, text(title, 13, muted, true), 10)
            add(info, text(value, 15, ink), 4)
        }
        if (product.hasReference) {
            add(info, text(product.sourceLabel, 13, muted), 10)
            add(info, button("Consultar fonte / bula", false) {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.sourceUrl))) }
                catch (_: ActivityNotFoundException) { notice("Nenhum navegador disponível.") }
            }, 14)
        } else {
            add(info, text("Sem bula confirmada. Não use esta ficha como recomendação clínica.", 14, muted), 12)
        }
        catalogCalculator(product)
        add(content, button("Criar ficha pessoal editável", false) {
            form(JSONObject().apply {
                put("name", product.title)
                put("active", product.active)
                put("category", product.category)
                put("species", product.species)
                put("uses", product.uses)
                put("alert", listOf(product.warnings, "Carência: ${product.withdrawal}", product.sourceUrl)
                    .filter { it.isNotBlank() }.joinToString("\n"))
                put("photoUrl", product.photoUrl)
            })
        }, 14)
    }

    private fun showDoseList() {
        editing = false
        page("Calculadora veterinária")
        add(content, text("Escolha o medicamento exato. Cada apresentação possui sua própria regra e espécies autorizadas.", 15, muted))
        val queryCard = card()
        val query = field(queryCard, "Pesquisar medicamento", maxLength = 200)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        add(content, rows)
        fun update() {
            rows.removeAllViews()
            val matches = CatalogProduct.values().filter {
                normalized(it.title + " " + it.active + " " + it.aliases).contains(normalized(query.text.toString()))
            }
            if (matches.isEmpty()) add(rows, text("Nenhum medicamento encontrado.", 15, muted), 16)
            matches.forEach { product ->
                val c = card(rows)
                add(c, text(product.title, 20, ink, true))
                add(c, text(product.active, 15, green, true), 5)
                add(c, text(product.species, 14, muted), 5)
                add(c, text(if (product.rules.isEmpty()) "Cálculo indisponível: identificação pendente."
                    else product.rules.map { it.formula.description }.distinct().joinToString(" / "), 14, ink), 8)
                add(c, button(if (product.rules.isEmpty()) "Ver pendência" else "Calcular pela bula") { showDoseScreen(product) }, 10)
            }
        }
        query.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { update() }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        update()
    }

    private fun showDoseScreen(product: CatalogProduct) {
        editing = true
        page("Calculadora pela bula", back = { showList() })
        val c = card(top = 0)
        add(c, text(product.title, 25, ink, true))
        add(c, text(product.active, 17, green, true), 4)
        add(c, text(product.status, 13, muted), 6)
        add(c, text("Cuidados", 14, muted, true), 14)
        add(c, text(product.warnings, 15, ink), 4)
        add(c, text("Carência", 14, muted, true), 12)
        add(c, text(product.withdrawal, 15, ink), 4)
        if (product.hasReference) {
            add(c, text(product.sourceLabel, 13, muted), 12)
            add(c, button("Consultar fonte / bula", false) {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.sourceUrl))) }
                catch (_: ActivityNotFoundException) { notice("Nenhum navegador disponível.") }
            }, 8)
        }
        catalogCalculator(product)
        add(content, button("Ver ficha completa", false) { catalogDetails(product) }, 10)
    }

    private fun catalogCalculator(product: CatalogProduct) {
        val c = card()
        add(c, text("Calculadora pela bula", 21, ink, true))
        if (!product.hasReference || product.rules.isEmpty()) {
            add(c, text("Bloqueada: falta confirmar fabricante, apresentação, espécie e bula.", 15, muted), 8)
            return
        }
        add(c, text("Regra específica do produto. Confira a referência antes do cálculo.", 14, muted), 6)
        val options = listOf("Selecione a espécie") + product.rules.map { it.species }
        val multiple = product.rules.size > 1
        val selector = if (multiple) choice(c, "Espécie", options) else null
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        add(c, panel, 10)

        fun renderRule(rule: DoseRule?) {
            panel.removeAllViews()
            if (rule == null) {
                add(panel, text("Selecione a espécie para carregar a regra correta.", 15, muted), 6)
                return
            }
            add(panel, text(rule.species, 15, green, true), 4)
            add(panel, text(rule.formula.description, 22, ink, true), 8)
            add(panel, text("Via de administração: ${rule.route}", 14, muted), 6)
            val weight = field(panel, "Peso do animal (kg)", numeric = true, maxLength = 7)
            weight.hint = "Ex.: 300 ou 12,5"
            val age = if (rule.minAge == null) null else field(panel, "Idade (${rule.ageUnit} completos)", numeric = true, maxLength = 4).apply {
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            val checks = (listOf("Conferi a marca, concentração, espécie, bula do lote, contraindicações e orientação veterinária.") + rule.confirmations).map { label ->
                CheckBox(this).apply { text = label; add(panel, this, 8) }
            }
            val result = text("Informe os dados e confirme as verificações.", 17, ink, true)
            add(panel, button("Calcular referência") {
                result.text = try {
                    require(checks.all { it.isChecked }) { "Confirme todas as verificações acima." }
                    val kg = CatalogDoseCalculator.weight(weight.text.toString())
                    rule.calculate(kg, age?.text?.toString()?.toIntOrNull())
                } catch (e: IllegalArgumentException) { e.message ?: "Confira os dados." }
            }, 12)
            add(panel, result, 14)
            val clear = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    result.text = "Dados alterados. Calcule novamente."
                }
                override fun afterTextChanged(s: Editable?) = Unit
            }
            weight.addTextChangedListener(clear)
            age?.addTextChangedListener(clear)
            checks.forEach { check -> check.setOnCheckedChangeListener { _, _ -> result.text = "Confirmação alterada. Calcule novamente." } }
            add(panel, text("Consulta matemática, não uma prescrição. Volumes exibidos com até 4 casas decimais; não arredonde por conta própria para administrar. Confirme a dose, via e carência com o veterinário.", 13, muted), 12)
        }
        if (selector == null) {
            renderRule(product.rules.single())
        } else {
            renderRule(null)
            selector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    renderRule(product.rules.getOrNull(position - 1))
                }
                override fun onNothingSelected(parent: AdapterView<*>?) { renderRule(null) }
            }
        }
    }

    private fun details(item: JSONObject) {
        editing = true
        page("Ficha do medicamento", back = { showList() })
        val c = card(top = 0)
        add(c, text(item.optString("name"), 25, ink, true))
        add(c, text(item.optString("active"), 18, green, true), 6)
        listOf("category" to "Categoria", "species" to "Espécies", "uses" to "Para que serve", "alert" to "Alertas / cuidados").forEach { (key, title) ->
            add(c, text(title, 13, muted, true), 16)
            add(c, text(item.optString(key).ifBlank { "Não informado" }, 16), 4)
        }
        if (item.optString("photo").isNotBlank()) {
            val image = imageView(c)
            try { image.setImageBitmap(PhotoTools.bitmap(item.optString("photo"))) }
            catch (_: Exception) { add(c, text("Foto local indisponível", 14, muted), 6) }
        } else if (item.optString("photoUrl").isNotBlank()) {
            val image = imageView(c)
            val status = text("Foto externa: use o botão para carregar.", 13, muted)
            add(c, status, 6)
            add(c, button("Carregar foto da URL", false) {
                status.text = "Carregando…"
                Thread {
                    try {
                        val bitmap = PhotoTools.loadUrl(item.optString("photoUrl"))
                        runOnUiThread { if (!isDestroyed && image.isAttachedToWindow) { image.setImageBitmap(bitmap); status.text = "Foto carregada" } }
                    } catch (_: Exception) {
                        runOnUiThread { if (!isDestroyed) status.text = "Não foi possível carregar a foto." }
                    }
                }.start()
            }, 8)
        }
        add(content, text("Informações registradas pelo usuário. Consulte um médico-veterinário para decisões sobre tratamentos.", 13, muted), 16)
        add(content, button("Editar ficha") { form(item) }, 12)
    }

    private fun form(existing: JSONObject?) {
        editing = true
        draftPhoto = existing?.optString("photo") ?: ""
        page(if (existing?.optString("id").isNullOrBlank()) "Novo medicamento" else "Editar medicamento", back = { showList() })
        val c = card(top = 0)
        add(c, text("Informações do medicamento", 19, ink, true))
        val name = field(c, "Nome comercial *", existing?.optString("name") ?: "", maxLength = 200)
        val active = field(c, "Princípio ativo *", existing?.optString("active") ?: "", maxLength = 300)
        val cat = field(c, "Categoria", existing?.optString("category") ?: "", maxLength = 100)
        cat.hint = "Ex.: antiparasitário"
        val species = field(c, "Espécies", existing?.optString("species") ?: "", maxLength = 200)
        val uses = field(c, "Para que serve *", existing?.optString("uses") ?: "", multiline = true)
        val alert = field(c, "Alertas / cuidados", existing?.optString("alert") ?: "", multiline = true)
        val photoUrl = field(c, "Foto (URL HTTPS)", existing?.optString("photoUrl") ?: "", maxLength = 2048)
        photoUrl.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        val image = imageView(c); photoPreview = image
        val status = text("", 13, muted); photoStatus = status
        add(c, status, 6)
        refreshPhoto()
        actions(c, button("Escolher foto", false) {
            pick(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "image/*" }, PHOTO)
        }, button("Remover foto", false) {
            draftPhoto = ""; photoUrl.setText(""); refreshPhoto()
        })
        val favorite = CheckBox(this).apply { text = "Marcar como favorito"; isChecked = existing?.optBoolean("favorite") ?: false }
        add(c, favorite, 10)
        add(content, button("Salvar medicamento") {
            val n = name.text.toString().trim()
            val a = active.text.toString().trim()
            val u = uses.text.toString().trim()
            val url = photoUrl.text.toString().trim()
            if (n.isBlank()) { name.error = "Campo obrigatório"; name.requestFocus(); return@button }
            if (a.isBlank()) { active.error = "Campo obrigatório"; active.requestFocus(); return@button }
            if (u.isBlank()) { uses.error = "Campo obrigatório"; uses.requestFocus(); return@button }
            if (url.isNotBlank() && !PhotoTools.validUrl(url)) { photoUrl.error = "Informe uma URL HTTPS válida"; return@button }
            try {
                db.save(DatabaseHelper.MEDICINE, JSONObject().apply {
                    put("id", existing?.optString("id") ?: "")
                    put("name", n); put("active", a); put("category", cat.text.toString().trim())
                    put("species", species.text.toString().trim()); put("uses", u)
                    put("alert", alert.text.toString().trim()); put("photoUrl", url)
                    put("photo", draftPhoto); put("favorite", favorite.isChecked)
                })
                notice("Medicamento salvo."); showList()
            } catch (e: Exception) { notice("Não foi possível salvar a ficha.") }
        }, 14)
    }

    private fun refreshPhoto() {
        val image = photoPreview ?: return
        image.setImageDrawable(null)
        if (draftPhoto.isBlank()) {
            image.visibility = View.GONE; photoStatus?.text = "Nenhum arquivo selecionado."
        } else {
            try {
                image.setImageBitmap(PhotoTools.bitmap(draftPhoto)); image.visibility = View.VISIBLE
                photoStatus?.text = "Foto local selecionada. Ela tem prioridade sobre a URL."
            } catch (_: Exception) { image.visibility = View.GONE; photoStatus?.text = "Foto inválida." }
        }
    }

    private fun pick(intent: Intent, code: Int) {
        try { startActivityForResult(intent, code) }
        catch (_: ActivityNotFoundException) { notice("Nenhum gerenciador de arquivos disponível.") }
    }

    @Deprecated("Usa o seletor de arquivos nativo compatível com Android 6+")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            when (requestCode) {
                PHOTO -> {
                    draftPhoto = contentResolver.openInputStream(uri)?.use { PhotoTools.fromFile(it) }
                        ?: throw IllegalArgumentException("Não foi possível abrir a foto.")
                    refreshPhoto()
                }
                EXPORT -> {
                    val rows = JSONArray()
                    db.list(DatabaseHelper.MEDICINE).forEach { rows.put(it) }
                    val json = JSONObject().put("version", 1).put("medicamentos", rows).toString(2)
                    val bytes = json.toByteArray(Charsets.UTF_8)
                    require(bytes.size <= BACKUP_LIMIT) { "Backup maior que 20 MB. Reduza o tamanho das fotos." }
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) }
                        ?: throw IllegalArgumentException("Não foi possível gravar o arquivo.")
                    notice("Backup exportado.")
                }
                IMPORT -> {
                    val bytes = contentResolver.openInputStream(uri)?.use { PhotoTools.readLimited(it, BACKUP_LIMIT) }
                        ?: throw IllegalArgumentException("Não foi possível ler o arquivo.")
                    val decoded = JSONTokener(bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")).nextValue()
                    val array = when (decoded) {
                        is JSONArray -> decoded
                        is JSONObject -> decoded.optJSONArray("medicamentos") ?: decoded.optJSONArray("medicines")
                            ?: throw IllegalArgumentException("O arquivo não contém medicamentos.")
                        else -> throw IllegalArgumentException("Formato JSON inválido.")
                    }
                    require(array.length() <= 2000) { "O backup deve ter no máximo 2.000 fichas." }
                    val medicines = (0 until array.length()).map { normalizeRecord(array.getJSONObject(it)) }
                    confirm("Importar ${medicines.size} fichas?", "As fichas serão adicionadas sem sobrescrever as existentes.") {
                        try { db.importMedicines(medicines); showList(); notice("Importação concluída.") }
                        catch (_: Exception) { notice("Não foi possível importar as fichas.") }
                    }
                }
            }
        } catch (e: Exception) { notice(e.message ?: "Não foi possível concluir a operação.") }
    }

    private fun normalizeRecord(item: JSONObject): JSONObject {
        fun get(vararg keys: String): String = keys.firstNotNullOfOrNull {
            if (item.has(it) && !item.isNull(it)) item.optString(it) else null
        }?.trim() ?: ""
        val name = get("name", "mName", "nome")
        val active = get("active", "mActive", "principioAtivo")
        val uses = get("uses", "mUses", "uso")
        require(name.isNotBlank() && active.isNotBlank() && uses.isNotBlank()) { "Há uma ficha sem nome, princípio ativo ou uso." }
        require(name.length <= 200 && active.length <= 300 && uses.length <= 4096) { "Há uma ficha com campos muito extensos." }
        val photoUrl = get("photoUrl", "mPhotoUrl")
        require(photoUrl.length <= 2048 && (photoUrl.isBlank() || PhotoTools.validUrl(photoUrl))) { "Há uma URL de foto inválida." }
        val rawPhoto = get("photo", "mPhotoFile")
        val imageData = if (rawPhoto.startsWith("data:image/") && rawPhoto.contains(";base64,")) rawPhoto.substringAfter(";base64,") else rawPhoto
        val photo = if (imageData.isBlank()) "" else {
            require(imageData.length <= 400_000) { "Uma foto do backup é muito grande." }
            PhotoTools.encode(android.util.Base64.decode(imageData, android.util.Base64.DEFAULT))
        }
        val cat = get("category", "mCat", "categoria")
        val species = get("species", "mSpecies", "especies")
        val alert = get("alert", "mAlert", "alerta")
        require(cat.length <= 100 && species.length <= 200 && alert.length <= 4096) { "Há uma ficha com campos muito extensos." }
        return JSONObject().apply {
            put("name", name); put("active", active); put("category", cat)
            put("species", species); put("uses", uses); put("alert", alert)
            put("photo", photo); put("photoUrl", photoUrl)
            put("favorite", item.optBoolean("favorite", item.optBoolean("favorito")))
        }
    }

    companion object {
        private const val PHOTO = 101
        private const val IMPORT = 102
        private const val EXPORT = 103
        private const val BACKUP_LIMIT = 20 * 1024 * 1024
    }
}
