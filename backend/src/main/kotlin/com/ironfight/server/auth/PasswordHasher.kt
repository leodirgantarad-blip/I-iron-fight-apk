package com.ironfight.server.auth

import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Hash password Argon2id (Bouncy Castle).
 * Format tersimpan: argon2id:<t>:<m_kb>:<p>:<salt_b64>:<hash_b64>
 */
class PasswordHasher(
    private val iterations: Int,
    private val memoryKb: Int = DEFAULT_MEMORY_KB,
    private val parallelism: Int = 1
) {
    private val random = SecureRandom()

    /** Hash dummy untuk menyamakan waktu respon saat username tidak ditemukan. */
    val dummyHash: String by lazy { hash("dummy-password-timing-guard") }

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val out = derive(password.toByteArray(Charsets.UTF_8), salt, iterations, memoryKb, parallelism, HASH_BYTES)
        val enc = Base64.getEncoder()
        return listOf(
            ALGO, iterations.toString(), memoryKb.toString(), parallelism.toString(),
            enc.encodeToString(salt), enc.encodeToString(out)
        ).joinToString(":")
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 6 || parts[0] != ALGO) return false
        val t = parts[1].toIntOrNull() ?: return false
        val m = parts[2].toIntOrNull() ?: return false
        val p = parts[3].toIntOrNull() ?: return false
        val dec = Base64.getDecoder()
        val salt = runCatching { dec.decode(parts[4]) }.getOrNull() ?: return false
        val expected = runCatching { dec.decode(parts[5]) }.getOrNull() ?: return false
        val actual = derive(password.toByteArray(Charsets.UTF_8), salt, t, m, p, expected.size)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun derive(password: ByteArray, salt: ByteArray, t: Int, m: Int, p: Int, length: Int): ByteArray {
        val params = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withIterations(t)
            .withMemoryAsKB(m)
            .withParallelism(p)
            .withSalt(salt)
            .build()
        val generator = Argon2BytesGenerator()
        generator.init(params)
        val out = ByteArray(length)
        generator.generateBytes(password, out)
        return out
    }

    companion object {
        private const val ALGO = "argon2id"
        private const val DEFAULT_MEMORY_KB = 19456
        private const val SALT_BYTES = 16
        private const val HASH_BYTES = 32
    }
}
