package io.github.leoglez10.sencillo.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val PIN_LENGTH = 4

// ponytail: no limit on attempts. The PIN prevents accidents, it is not a lock against its owner.
fun hashPin(pin: String): String {
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
    return "${salt.toHexString()}:${derive(pin, salt).toHexString()}"
}

fun checkPin(pin: String, stored: String): Boolean = runCatching {
    val (salt, hash) = stored.split(':').map { it.hexToByteArray() }
    MessageDigest.isEqual(hash, derive(pin, salt))
}.getOrDefault(false)

private fun derive(pin: String, salt: ByteArray): ByteArray =
    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        .generateSecret(PBEKeySpec(pin.toCharArray(), salt, 10_000, 256))
        .encoded
