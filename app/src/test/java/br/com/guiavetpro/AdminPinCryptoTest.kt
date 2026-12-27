package br.com.guiavetpro

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminPinCryptoTest {
    @Test fun validatesLengthAndDigits() {
        assertTrue(PinCrypto.valid("123456"))
        assertTrue(PinCrypto.valid("123456789012"))
        assertFalse(PinCrypto.valid("12345"))
        assertFalse(PinCrypto.valid("12345a"))
        assertFalse(PinCrypto.valid("1234567890123"))
    }

    @Test fun saltAndPinChangeTheHash() {
        val salt = ByteArray(16) { it.toByte() }
        val otherSalt = ByteArray(16) { (it + 1).toByte() }
        val algorithm = "PBKDF2WithHmacSHA256"
        val original = PinCrypto.derive("173059", salt, algorithm)
        assertTrue(PinCrypto.same(original, PinCrypto.derive("173059", salt, algorithm)))
        assertFalse(PinCrypto.same(original, PinCrypto.derive("173060", salt, algorithm)))
        assertFalse(PinCrypto.same(original, PinCrypto.derive("173059", otherSalt, algorithm)))
    }
}
