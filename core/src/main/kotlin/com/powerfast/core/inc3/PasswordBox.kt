package com.powerfast.core.inc3

import com.powerfast.core.util.Json
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-encrypted export (CR-1): the only way secrets (proxy passwords, cookies) may leave the device.
 * PBKDF2-HMAC-SHA256 → AES-256-GCM. The envelope is JSON so an import can recognise it. A wrong password or a
 * changed file fails the GCM tag check: nothing is returned.
 */
object PasswordBox {
    const val MARKER = "powerfast_encrypted"
    const val ITERATIONS = 210_000
    const val MIN_PASSWORD = 8
    private const val KDF = "PBKDF2WithHmacSHA256"

    class WrongPasswordException : GeneralSecurityException("wrong password or damaged file")

    fun isEnvelope(text: String): Boolean = text.trimStart().startsWith("{") && text.contains("\"$MARKER\"")

    fun encrypt(plain: String, password: CharArray, iterations: Int = ITERATIONS, random: SecureRandom = SecureRandom()): String {
        require(password.size >= MIN_PASSWORD) { "password must have at least $MIN_PASSWORD characters" }
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(password, salt, iterations), GCMParameterSpec(128, iv))
        cipher.updateAAD(MARKER.toByteArray(Charsets.UTF_8))
        val data = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val b64 = Base64.getEncoder()
        return Json.stringify(
            linkedMapOf(
                MARKER to 1, "kdf" to "PBKDF2-HMAC-SHA256", "iterations" to iterations, "cipher" to "AES-256-GCM",
                "salt" to b64.encodeToString(salt), "iv" to b64.encodeToString(iv), "data" to b64.encodeToString(data),
            ),
        )
    }

    @Throws(WrongPasswordException::class, IllegalArgumentException::class)
    fun decrypt(envelope: String, password: CharArray): String {
        val o = try {
            Json.parseObject(envelope)
        } catch (e: Exception) {
            throw IllegalArgumentException("not an encrypted PowerFast export")
        }
        if ((o[MARKER] as? Number)?.toInt() != 1) throw IllegalArgumentException("not an encrypted PowerFast export")
        val iterations = (o["iterations"] as? Number)?.toInt() ?: throw IllegalArgumentException("iterations missing")
        require(iterations in 1_000..5_000_000) { "iterations out of range" }
        val d = Base64.getDecoder()
        val salt: ByteArray
        val iv: ByteArray
        val data: ByteArray
        try {
            salt = d.decode(o["salt"] as? String ?: "")
            iv = d.decode(o["iv"] as? String ?: "")
            data = d.decode(o["data"] as? String ?: "")
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("damaged export file")
        }
        if (salt.size < 8 || iv.size != 12 || data.size < 16) throw IllegalArgumentException("damaged export file")
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(password, salt, iterations), GCMParameterSpec(128, iv))
            cipher.updateAAD(MARKER.toByteArray(Charsets.UTF_8))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            throw WrongPasswordException()
        }
    }

    private fun key(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, iterations, 256)
        try {
            return SecretKeySpec(SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
