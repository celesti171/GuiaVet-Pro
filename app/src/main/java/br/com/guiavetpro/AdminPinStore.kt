package br.com.guiavetpro

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Local PIN protection, not remote identity or database encryption. */
object PinCrypto {
    const val ITERATIONS = 160_000
    fun valid(pin: String): Boolean = pin.matches(Regex("[0-9]{6,12}"))

    fun derive(pin: String, salt: ByteArray, algorithm: String): ByteArray {
        val chars = pin.toCharArray()
        val spec = PBEKeySpec(chars, salt, ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    fun same(a: ByteArray, b: ByteArray): Boolean = MessageDigest.isEqual(a, b)
}

class AdminPinStore(context: Context) {
    private val prefs = context.getSharedPreferences("admin_pin", Context.MODE_PRIVATE)

    fun configured(): Boolean = prefs.contains("hash")
    fun secondsRemaining(): Long =
        ((prefs.getLong("blockedUntil", 0) - System.currentTimeMillis() + 999) / 1000).coerceAtLeast(0)

    enum class Check { VALID, INVALID, LOCKED }

    private fun encode(value: ByteArray) = Base64.encodeToString(value, Base64.NO_WRAP)
    private fun decode(value: String) = Base64.decode(value, Base64.NO_WRAP)

    private fun save(pin: String) {
        require(PinCrypto.valid(pin)) { "Use de 6 a 12 números." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val algorithm = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            "PBKDF2WithHmacSHA256"
        } catch (_: Exception) { "PBKDF2WithHmacSHA1" }
        val hash = PinCrypto.derive(pin, salt, algorithm)
        check(prefs.edit().putString("salt", encode(salt)).putString("hash", encode(hash))
            .putString("algorithm", algorithm).remove("failures").remove("blockedUntil").commit()) {
            "Não foi possível gravar o PIN."
        }
    }

    fun create(pin: String) {
        check(!configured()) { "O painel já possui um PIN." }
        save(pin)
    }

    fun verify(pin: String): Check {
        if (secondsRemaining() > 0) return Check.LOCKED
        val valid = try {
            val actual = decode(prefs.getString("hash", "") ?: "")
            val salt = decode(prefs.getString("salt", "") ?: "")
            val algorithm = prefs.getString("algorithm", "PBKDF2WithHmacSHA1")!!
            configured() && PinCrypto.valid(pin) && PinCrypto.same(actual, PinCrypto.derive(pin, salt, algorithm))
        } catch (_: Exception) { false }
        if (valid) {
            prefs.edit().remove("failures").remove("blockedUntil").commit()
            return Check.VALID
        }
        val failures = prefs.getInt("failures", 0) + 1
        if (failures >= 5) {
            prefs.edit().putInt("failures", 0)
                .putLong("blockedUntil", System.currentTimeMillis() + 30_000L).commit()
            return Check.LOCKED
        }
        prefs.edit().putInt("failures", failures).commit()
        return Check.INVALID
    }

    fun change(current: String, replacement: String): Check {
        require(PinCrypto.valid(replacement)) { "Use de 6 a 12 números." }
        val result = verify(current)
        if (result == Check.VALID) save(replacement)
        return result
    }
}
