package br.com.guiavetpro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONObject
import java.util.UUID

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "guiavet.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE records (id TEXT PRIMARY KEY, kind TEXT NOT NULL, payload TEXT NOT NULL, changed INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX records_kind ON records(kind, changed)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun list(kind: String): List<JSONObject> {
        val result = mutableListOf<JSONObject>()
        readableDatabase.query("records", arrayOf("payload"), "kind=?", arrayOf(kind),
            null, null, "changed DESC").use { cursor ->
            while (cursor.moveToNext()) result.add(JSONObject(cursor.getString(0)))
        }
        return result
    }

    private fun write(db: SQLiteDatabase, kind: String, record: JSONObject) {
        val id = record.optString("id").ifBlank { UUID.randomUUID().toString() }
        record.put("id", id)
        val values = ContentValues().apply {
            put("id", id)
            put("kind", kind)
            put("payload", record.toString())
            put("changed", System.currentTimeMillis())
        }
        check(db.insertWithOnConflict("records", null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
    }

    fun save(kind: String, record: JSONObject) = write(writableDatabase, kind, record)

    fun importMedicines(records: List<JSONObject>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            records.forEach {
                // Importa como uma nova ficha sem sobrescrever dados existentes.
                it.put("id", UUID.randomUUID().toString())
                write(db, MEDICINE, it)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    /** Atomic import; never replaces a user's current record. */
    fun restoreFullBackup(records: BackupRecords): Int {
        val db = writableDatabase
        var added = 0
        db.beginTransaction()
        try {
            listOf(MEDICINE to records.medicines, QUOTE to records.quotes).forEach { (kind, rows) ->
                rows.forEach { record ->
                    val values = ContentValues().apply {
                        put("id", record.getString("id"))
                        put("kind", kind)
                        put("payload", record.toString())
                        put("changed", System.currentTimeMillis())
                    }
                    if (db.insertWithOnConflict("records", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) added++
                }
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        return added
    }

    fun delete(kind: String, id: String) {
        writableDatabase.delete("records", "kind=? AND id=?", arrayOf(kind, id))
    }

    companion object {
        const val MEDICINE = "medicine"
        const val QUOTE = "quote"
    }
}
