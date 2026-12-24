package icq.crypto

/**
 * Platform crypto primitives.
 *
 * IMPORTANT — Architecture 0.2.0:
 * This layer is **provisional / incomplete**. Do NOT present the app as having
 * production E2EE until a reviewed key-agreement design is in place.
 *
 * - Android: AES-GCM via JCE (acceptable for transport demo)
 * - iOS: temporary XOR stand-in — NOT secure encryption
 * - Key derivation currently uses UIN-based salt in [CryptoSession] — predictable
 *
 * Roadmap: per-session keys, proper KEX, no global singleton, no XOR.
 */
expect object PlatformCrypto {
    fun deriveKey(password: String, salt: ByteArray): ByteArray
    fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray
    fun decrypt(key: ByteArray, blob: ByteArray): ByteArray
}

/**
 * Global provisional crypto session for Loopback demos only.
 *
 * NOT production-safe:
 * - single global key
 * - salt derived from UIN + fixed string
 * - blank password → "anon"
 *
 * Will be replaced by per-connection session objects (Stage 6+).
 */
object CryptoSession {
    private var key: ByteArray? = null

    /** True only when a demo session key is present — not a claim of E2EE. */
    val isReady: Boolean get() = key != null

    fun open(uin: String, password: String) {
        val salt = (uin.ifBlank { "guest" } + "|zombiq-v1-provisional").encodeToByteArray()
        key = PlatformCrypto.deriveKey(password.ifBlank { "anon" }, salt)
    }

    fun close() {
        key = null
    }

    fun seal(plaintext: String): ByteArray {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.encrypt(k, plaintext.encodeToByteArray())
    }

    fun open(blob: ByteArray): String {
        val k = key ?: error("CryptoSession closed")
        return PlatformCrypto.decrypt(k, blob).decodeToString()
    }
}
