package icq.crypto

import kotlin.random.Random

/**
 * Per-connection crypto session for Loopback demos.
 *
 * NOT production-safe and NOT E2EE:
 * - No key agreement between real peers
 * - iOS still uses XOR in PlatformCrypto
 * - Password-based key is only for in-process Loopback
 *
 * Improvements vs old global object:
 * - Instance per connection (no process-wide singleton key)
 * - Salt is random per session (UIN is NOT used as key material)
 * - Blank password is rejected (no "anon" fallback)
 * - Key zeroed on [close]
 */
class CryptoSession private constructor(
    private var key: ByteArray?,
    val salt: ByteArray,
) {
    val isReady: Boolean get() = key != null

    fun seal(plaintext: String): ByteArray {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.encrypt(k, plaintext.encodeToByteArray())
    }

    fun unseal(blob: ByteArray): String {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.decrypt(k, blob).decodeToString()
    }

    fun close() {
        key?.fill(0)
        key = null
        salt.fill(0)
    }

    companion object {
        private const val SALT_LEN = 16

        /**
         * Open a new session from password + fresh random salt.
         * @throws IllegalArgumentException if password is blank
         */
        fun open(password: String): CryptoSession {
            require(password.isNotBlank()) {
                "Blank password is not allowed for crypto session (no anon fallback)"
            }
            val salt = ByteArray(SALT_LEN) { Random.nextInt(256).toByte() }
            val key = PlatformCrypto.deriveKey(password, salt)
            return CryptoSession(key, salt)
        }

        /**
         * Re-open with an existing salt (same process Loopback client+server share one session).
         */
        fun openWithSalt(password: String, salt: ByteArray): CryptoSession {
            require(password.isNotBlank())
            require(salt.size == SALT_LEN)
            val key = PlatformCrypto.deriveKey(password, salt)
            return CryptoSession(key, salt.copyOf())
        }
    }
}

/**
 * @deprecated Global singleton removed. Use [CryptoSession] instances.
 * Kept as a no-op façade so old call sites like NetworkSession.signOut compile;
 * real close happens in protocol.logout().
 */
@Deprecated("Use per-connection CryptoSession instances", level = DeprecationLevel.WARNING)
object GlobalCryptoSessionLegacy {
    fun close() {
        // no global key anymore
    }
}
