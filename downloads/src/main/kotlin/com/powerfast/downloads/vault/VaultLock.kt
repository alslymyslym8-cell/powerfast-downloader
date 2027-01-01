package com.powerfast.downloads.vault

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Where [VaultLock] keeps its values (SharedPreferences in the app, a map in tests). */
interface VaultStore {
    fun get(key: String): String?
    /** Saved to disk before it returns: a wrong try must still count after the app is killed. Null removes the key. */
    fun put(values: Map<String, String?>)
}

/**
 * The password of the private folder: PBKDF2-HMAC-SHA256 with a random salt, never the password itself. After
 * [FREE_TRIES] wrong tries each further one costs a wait, from 30 seconds up to an hour.
 */
class VaultLock(private val store: VaultStore, private val now: () -> Long = System::currentTimeMillis, private val rounds: Int = ROUNDS) {
    sealed interface Result {
        data object Ok : Result
        data object Wrong : Result
        data class Wait(val seconds: Long) : Result
    }

    val isSet: Boolean get() = store.get(HASH) != null

    /** Seconds until the next try is allowed; 0 = now. A clock set back cannot make the wait longer than an hour. */
    fun waitSeconds(): Long {
        val left = (store.get(UNTIL)?.toLongOrNull() ?: return 0) - now()
        return if (left <= 0) 0 else (minOf(left, MAX_WAIT_MS) + 999) / 1000
    }

    fun create(password: String) {
        check(!isSet) { "a password is already set" }
        write(password)
    }

    @Synchronized
    fun check(password: String): Result {
        waitSeconds().let { if (it > 0) return Result.Wait(it) }
        val salt = store.get(SALT)?.let(::bytes) ?: return Result.Wrong
        val want = store.get(HASH)?.let(::bytes) ?: return Result.Wrong
        if (MessageDigest.isEqual(hash(password, salt, store.get(ITER)?.toIntOrNull() ?: rounds), want)) {
            store.put(mapOf(FAILS to null, UNTIL to null))
            return Result.Ok
        }
        val fails = (store.get(FAILS)?.toIntOrNull() ?: 0) + 1
        val wait = waitAfter(fails)
        store.put(mapOf(FAILS to "$fails", UNTIL to if (wait > 0) "${now() + wait}" else null))
        return if (wait > 0) Result.Wait(wait / 1000) else Result.Wrong
    }

    fun change(old: String, new: String): Result = check(old).also { if (it == Result.Ok) write(new) }

    /** Forgets the password. The caller deletes the files first. */
    fun clear() = store.put(listOf(SALT, HASH, ITER, FAILS, UNTIL).associateWith { null })

    private fun write(password: String) {
        require(valid(password)) { "the password is too short" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        store.put(mapOf(SALT to hex(salt), HASH to hex(hash(password, salt, rounds)), ITER to "$rounds", FAILS to null, UNTIL to null))
    }

    private fun hash(password: String, salt: ByteArray, rounds: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, rounds, 256)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(java.util.Locale.ROOT, it) }
    private fun bytes(s: String) = ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }

    companion object {
        const val MIN_LENGTH = 4
        const val FREE_TRIES = 5
        private const val ROUNDS = 150_000
        private const val MAX_WAIT_MS = 3_600_000L
        private const val SALT = "salt"
        private const val HASH = "hash"
        private const val ITER = "rounds"
        private const val FAILS = "fails"
        private const val UNTIL = "until"

        fun valid(password: String): Boolean = password.length >= MIN_LENGTH

        /** Wait after the [fails]-th wrong try in a row. */
        fun waitAfter(fails: Int): Long =
            if (fails < FREE_TRIES) 0 else minOf(30_000L shl (fails - FREE_TRIES).coerceAtMost(7), MAX_WAIT_MS)
    }
}
