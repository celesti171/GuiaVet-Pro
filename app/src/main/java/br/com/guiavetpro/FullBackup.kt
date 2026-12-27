package br.com.guiavetpro

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class BackupRecords(val medicines: List<JSONObject>, val quotes: List<JSONObject>) {
    val count get() = medicines.size + quotes.size
}

object FullBackup {
    const val MAX_BYTES = 20 * 1024 * 1024
    const val MAX_RECORDS = 2000

    fun encode(medicines: List<JSONObject>, quotes: List<JSONObject>): ByteArray {
        require(medicines.size <= MAX_RECORDS && quotes.size <= MAX_RECORDS) {
            "O backup suporta até 2.000 registros de cada tipo."
        }
        val data = JSONObject().put("format", "guiavet-pro-full").put("version", 2)
            .put("medicamentos", JSONArray(medicines))
            .put("orcamentos", JSONArray(quotes))
            .toString(2).toByteArray(Charsets.UTF_8)
        require(data.size <= MAX_BYTES) { "O backup excede 20 MB." }
        return data
    }

    fun decode(data: ByteArray): BackupRecords {
        require(data.size <= MAX_BYTES) { "O arquivo excede 20 MB." }
        val root = JSONObject(data.toString(Charsets.UTF_8).removePrefix("\uFEFF"))
        require(root.optString("format") == "guiavet-pro-full" && root.optInt("version") == 2) {
            "Selecione um backup completo do GuiaVet Pro. Use a tela Medicamentos para backups antigos."
        }
        val medicines = root.getJSONArray("medicamentos")
        val quotes = root.getJSONArray("orcamentos")
        require(medicines.length() <= MAX_RECORDS && quotes.length() <= MAX_RECORDS) {
            "Há registros demais no arquivo."
        }
        val result = BackupRecords(
            (0 until medicines.length()).map { validateMedicine(medicines.getJSONObject(it)) },
            (0 until quotes.length()).map { validateQuote(quotes.getJSONObject(it)) }
        )
        val ids = (result.medicines + result.quotes).map { it.getString("id") }
        require(ids.toSet().size == ids.size) { "Existem IDs repetidos no backup." }
        return result
    }

    private fun id(item: JSONObject): String {
        val value = item.getString("id")
        require(UUID.fromString(value).toString() == value) { "O backup contém um ID inválido." }
        return value
    }

    private fun bounded(item: JSONObject, key: String, limit: Int, required: Boolean = false): String {
        val value = item.optString(key).trim()
        require(value.length <= limit && (!required || value.isNotBlank())) { "Campo inválido: $key." }
        return value
    }

    private fun validateMedicine(item: JSONObject): JSONObject = JSONObject().apply {
        put("id", id(item))
        put("name", bounded(item, "name", 200, true))
        put("active", bounded(item, "active", 300, true))
        put("category", bounded(item, "category", 100))
        put("species", bounded(item, "species", 200))
        put("uses", bounded(item, "uses", 4096, true))
        put("alert", bounded(item, "alert", 4096))
        val url = bounded(item, "photoUrl", 2048)
        require(url.isBlank() || PhotoTools.validUrl(url)) { "URL de foto inválida." }
        put("photoUrl", url)
        val photo = bounded(item, "photo", 400_000)
        if (photo.isNotBlank()) PhotoTools.bitmap(photo).recycle()
        put("photo", photo)
        put("favorite", item.optBoolean("favorite"))
    }

    private fun validateQuote(item: JSONObject): JSONObject = JSONObject().apply {
        put("id", id(item))
        put("name", bounded(item, "name", 200, true))
        val mode = QuoteMode.valueOf(item.getString("mode"))
        put("mode", mode.name)
        val values = listOf("width", "length", "price", "waste", "extra").associateWith {
            QuoteCalculator.decimal(item.getString(it))
        }
        QuoteCalculator.calculate(mode, values.getValue("width"), values.getValue("length"),
            values.getValue("price"), values.getValue("waste"), values.getValue("extra"))
        values.forEach { (key, value) -> put(key, value.toPlainString()) }
    }
}
