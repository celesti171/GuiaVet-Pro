package br.com.guiavetpro

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

object PhotoTools {
    private const val MAX_IMAGE = 8 * 1024 * 1024

    fun readLimited(input: InputStream, limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val n = input.read(buffer)
            if (n == -1) break
            require(out.size() + n <= limit) { "Arquivo maior que o limite permitido." }
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }

    fun decodeSmall(bytes: ByteArray): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Imagem inválida." }
        var sample = 1
        while (bounds.outWidth / sample > 768 || bounds.outHeight / sample > 768) sample *= 2
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
            inSampleSize = sample
        }) ?: throw IllegalArgumentException("Não foi possível abrir a imagem.")
    }

    fun encode(bytes: ByteArray): String {
        val bitmap = decodeSmall(bytes)
        try {
            var quality = 82
            var data: ByteArray
            do {
                data = ByteArrayOutputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it)
                    it.toByteArray()
                }
                quality -= 15
            } while (data.size > 220_000 && quality >= 7)
            require(data.size <= 220_000) { "Imagem muito detalhada. Escolha uma menor." }
            return Base64.encodeToString(data, Base64.NO_WRAP)
        } finally { bitmap.recycle() }
    }

    fun fromFile(input: InputStream): String = encode(readLimited(input, MAX_IMAGE))

    fun bitmap(encoded: String): Bitmap = decodeSmall(Base64.decode(encoded, Base64.DEFAULT))

    fun validUrl(value: String): Boolean = try {
        val u = URL(value)
        u.protocol.equals("https", ignoreCase = true) && u.host.isNotBlank() && u.userInfo == null
    } catch (_: Exception) { false }

    fun loadUrl(value: String): Bitmap {
        require(validUrl(value)) { "Use uma imagem HTTPS válida." }
        val connection = URL(value).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 7000
            connection.readTimeout = 7000
            connection.instanceFollowRedirects = false
            require(connection.responseCode == 200) { "Imagem indisponível." }
            return connection.inputStream.use { decodeSmall(readLimited(it, MAX_IMAGE)) }
        } finally { connection.disconnect() }
    }
}
