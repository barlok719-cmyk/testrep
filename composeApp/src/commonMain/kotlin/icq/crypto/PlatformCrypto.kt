package icq.crypto

/**
 * Platform crypto primitives.
 *
 * IMPORTANT — Architecture 0.2.0 / Stage 6:
 * This layer is **provisional / incomplete**. Do NOT present the app as having
 * production E2EE until a reviewed key-agreement design is in place.
 *
 * - Android: AES-GCM via JCE (demo transport only)
 * - iOS: temporary XOR stand-in — NOT secure encryption (see PlatformCrypto.ios.kt)
 *
 * Roadmap: CryptoKit on iOS, proper KEX, authenticated participants.
 */
expect object PlatformCrypto {
    fun deriveKey(password: String, salt: ByteArray): ByteArray
    fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray
    fun decrypt(key: ByteArray, blob: ByteArray): ByteArray
}
